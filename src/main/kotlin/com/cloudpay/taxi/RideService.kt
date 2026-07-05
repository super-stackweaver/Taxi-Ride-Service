package com.cloudpay.taxi

import java.time.Clock
import java.time.Instant
import java.util.UUID

class RideService(
    private val eventStore: EventStore,
    private val clock: Clock = Clock.systemUTC(),
    private val rideIdGenerator: () -> RideId = { RideId(UUID.randomUUID().toString()) }
) {
    fun createRide(passengerId: PassengerId, pickup: Location, destination: Location): RideId {
        val rideId = rideIdGenerator()
        val event = RideCreated(
            rideId = rideId,
            passengerId = passengerId,
            pickup = pickup,
            destination = destination,
            occurredAt = Instant.now(clock)
        )
        eventStore.append(rideId, expectedVersion = 0, event)
        return rideId
    }

    fun acceptRide(rideId: RideId, driverId: DriverId) { TODO("not implemented yet") }
    fun markDriverArrived(rideId: RideId) { TODO("not implemented yet") }
    fun startDriving(rideId: RideId) { TODO("not implemented yet") }
    fun finishRide(rideId: RideId) { TODO("not implemented yet") }
    fun cancelRide(rideId: RideId, reason: String) { TODO("not implemented yet") }

    fun getStatus(rideId: RideId, at: Instant? = null): RideStatus {
        val events = eventStore.load(rideId)
        if (events.isEmpty()) throw RideNotFoundException(rideId)
        return when (events.last()) {
            is RideCreated -> RideStatus.PENDING
            is RideAccepted -> RideStatus.ACCEPTED
            is DriverArrivedAtPickup -> RideStatus.WAITING
            is PassengerPickedUp -> RideStatus.DRIVING
            is RideFinished -> RideStatus.FINISHED
            is RideCanceled -> RideStatus.CANCELED
        }
    }

    fun getEvents(rideId: RideId): List<RideEvent> = eventStore.load(rideId)
}
