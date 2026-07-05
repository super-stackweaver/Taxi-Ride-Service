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
        TODO("create ride will be driven by a failing test")
    }

    fun acceptRide(rideId: RideId, driverId: DriverId) { TODO("not implemented yet") }
    fun markDriverArrived(rideId: RideId) { TODO("not implemented yet") }
    fun startDriving(rideId: RideId) { TODO("not implemented yet") }
    fun finishRide(rideId: RideId) { TODO("not implemented yet") }
    fun cancelRide(rideId: RideId, reason: String) { TODO("not implemented yet") }
    fun getStatus(rideId: RideId, at: Instant? = null): RideStatus { TODO("not implemented yet") }
    fun getEvents(rideId: RideId): List<RideEvent> = eventStore.load(rideId)
}
