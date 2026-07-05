package com.cloudpay.taxi

import java.time.Instant

sealed class RideDomainException(message: String) : RuntimeException(message)

class RideNotFoundException(rideId: RideId, at: Instant? = null) : RideDomainException(
    if (at == null) {
        "Ride $rideId was not found"
    } else {
        "Ride $rideId did not exist at $at"
    }
)

class DuplicateRideException(rideId: RideId) : RideDomainException(
    "Ride $rideId already exists"
)

class IllegalRideTransitionException(
    rideId: RideId,
    currentStatus: RideStatus,
    attemptedOperation: String
) : RideDomainException(
    "Cannot $attemptedOperation ride $rideId while it is $currentStatus"
)

class VersionConflictException(
    rideId: RideId,
    expectedVersion: Int,
    actualVersion: Int
) : RideDomainException(
    "Version conflict for ride $rideId: expected version $expectedVersion but actual version was $actualVersion"
)
