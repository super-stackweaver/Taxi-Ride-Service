package com.cloudpay.taxi

sealed class RideDomainException(message: String) : RuntimeException(message)

class RideNotFoundException(rideId: RideId) : RideDomainException("Ride $rideId was not found")
class IllegalRideTransitionException(message: String) : RideDomainException(message)

class VersionConflictException(message: String) : RideDomainException(message)
