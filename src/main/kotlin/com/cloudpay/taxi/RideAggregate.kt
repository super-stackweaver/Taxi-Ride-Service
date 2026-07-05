package com.cloudpay.taxi

import java.time.Instant

class RideAggregate private constructor(
    val rideId: RideId,
    val status: RideStatus,
    val version: Int
) {
    fun accept(driverId: DriverId, occurredAt: Instant): RideAccepted {
        requireStatus(RideStatus.PENDING, "accept")
        return RideAccepted(rideId, driverId, occurredAt)
    }

    fun markDriverArrived(occurredAt: Instant): DriverArrivedAtPickup {
        requireStatus(RideStatus.ACCEPTED, "mark driver as arrived for")
        return DriverArrivedAtPickup(rideId, occurredAt)
    }

    fun startDriving(occurredAt: Instant): PassengerPickedUp {
        requireStatus(RideStatus.WAITING, "start driving")
        return PassengerPickedUp(rideId, occurredAt)
    }

    fun finish(occurredAt: Instant): RideFinished {
        requireStatus(RideStatus.DRIVING, "finish")
        return RideFinished(rideId, occurredAt)
    }

    fun cancel(reason: String, occurredAt: Instant): RideCanceled {
        if (status !in CANCELABLE_STATUSES) {
            throw IllegalRideTransitionException(rideId, status, "cancel")
        }
        return RideCanceled(rideId, status, reason, occurredAt)
    }

    private fun requireStatus(requiredStatus: RideStatus, attemptedOperation: String) {
        if (status != requiredStatus) {
            throw IllegalRideTransitionException(rideId, status, attemptedOperation)
        }
    }

    companion object {
        private val CANCELABLE_STATUSES = setOf(
            RideStatus.PENDING,
            RideStatus.ACCEPTED,
            RideStatus.WAITING
        )

        fun create(
            rideId: RideId,
            passengerId: PassengerId,
            pickup: Location,
            destination: Location,
            occurredAt: Instant
        ): RideCreated = RideCreated(
            rideId = rideId,
            passengerId = passengerId,
            pickup = pickup,
            destination = destination,
            occurredAt = occurredAt
        )

        fun rehydrate(rideId: RideId, events: List<RideEvent>): RideAggregate {
            if (events.isEmpty()) {
                throw RideNotFoundException(rideId)
            }

            return events.fold(null as RideAggregate?) { aggregate, event ->
                val current = aggregate ?: empty(rideId)
                current.apply(event)
            } ?: throw RideNotFoundException(rideId)
        }

        private fun empty(rideId: RideId): RideAggregate = RideAggregate(
            rideId = rideId,
            status = RideStatus.PENDING,
            version = 0
        )
    }

    private fun apply(event: RideEvent): RideAggregate {
        require(event.rideId == rideId) {
            "Cannot apply event for ride ${event.rideId} to aggregate $rideId"
        }

        val nextStatus = when (event) {
            is RideCreated -> RideStatus.PENDING
            is RideAccepted -> RideStatus.ACCEPTED
            is DriverArrivedAtPickup -> RideStatus.WAITING
            is PassengerPickedUp -> RideStatus.DRIVING
            is RideFinished -> RideStatus.FINISHED
            is RideCanceled -> RideStatus.CANCELED
        }

        return RideAggregate(
            rideId = rideId,
            status = nextStatus,
            version = version + 1
        )
    }
}
