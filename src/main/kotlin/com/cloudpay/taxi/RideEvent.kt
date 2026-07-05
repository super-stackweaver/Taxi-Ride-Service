package com.cloudpay.taxi

import java.time.Instant

sealed interface RideEvent {
    val rideId: RideId
    val occurredAt: Instant
}

data class RideCreated(
    override val rideId: RideId,
    val passengerId: PassengerId,
    val pickup: Location,
    val destination: Location,
    override val occurredAt: Instant
) : RideEvent

data class RideAccepted(
    override val rideId: RideId,
    val driverId: DriverId,
    override val occurredAt: Instant
) : RideEvent

data class DriverArrivedAtPickup(
    override val rideId: RideId,
    override val occurredAt: Instant
) : RideEvent

data class PassengerPickedUp(
    override val rideId: RideId,
    override val occurredAt: Instant
) : RideEvent

data class RideFinished(
    override val rideId: RideId,
    override val occurredAt: Instant
) : RideEvent

data class RideCanceled(
    override val rideId: RideId,
    val canceledFrom: RideStatus,
    val reason: String,
    override val occurredAt: Instant
) : RideEvent {
    init {
        require(reason.isNotBlank()) { "cancellation reason must not be blank" }
    }
}
