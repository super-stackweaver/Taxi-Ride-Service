package com.cloudpay.taxi

import java.time.Clock
import java.time.Instant
import java.util.UUID

class RideService(
    private val eventStore: EventStore,
    private val clock: Clock = Clock.systemUTC(),
    private val rideIdGenerator: () -> RideId = { RideId(UUID.randomUUID().toString()) }
) {
    fun createRide(
        passengerId: PassengerId,
        pickup: Location,
        destination: Location
    ): RideId {
        val rideId = rideIdGenerator()
        val event = RideAggregate.create(
            rideId = rideId,
            passengerId = passengerId,
            pickup = pickup,
            destination = destination,
            occurredAt = now()
        )
        eventStore.append(rideId = rideId, expectedVersion = 0, event = event)
        return rideId
    }

    fun acceptRide(rideId: RideId, driverId: DriverId) {
        decideAndAppend(rideId) { ride -> ride.accept(driverId, now()) }
    }

    fun markDriverArrived(rideId: RideId) {
        decideAndAppend(rideId) { ride -> ride.markDriverArrived(now()) }
    }

    fun startDriving(rideId: RideId) {
        decideAndAppend(rideId) { ride -> ride.startDriving(now()) }
    }

    fun finishRide(rideId: RideId) {
        decideAndAppend(rideId) { ride -> ride.finish(now()) }
    }

    fun cancelRide(rideId: RideId, reason: String) {
        decideAndAppend(rideId) { ride -> ride.cancel(reason, now()) }
    }

    fun getStatus(rideId: RideId, at: Instant? = null): RideStatus {
        val events = eventsAt(rideId, at)
        return RideAggregate.rehydrate(rideId, events).status
    }

    fun getEvents(rideId: RideId): List<RideEvent> = eventStore.load(rideId)

    private fun decideAndAppend(rideId: RideId, decide: (RideAggregate) -> RideEvent) {
        val events = eventStore.load(rideId)
        val ride = RideAggregate.rehydrate(rideId, events)
        val event = decide(ride)
        eventStore.append(
            rideId = rideId,
            expectedVersion = ride.version,
            event = event
        )
    }

    private fun eventsAt(rideId: RideId, at: Instant?): List<RideEvent> {
        val events = eventStore.load(rideId)
        val filtered = if (at == null) events else events.filter { it.occurredAt <= at }

        if (filtered.isEmpty()) {
            throw RideNotFoundException(rideId, at)
        }

        return filtered
    }

    private fun now(): Instant = Instant.now(clock)
}
