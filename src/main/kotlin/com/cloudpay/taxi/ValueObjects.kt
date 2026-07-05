package com.cloudpay.taxi

@JvmInline
value class RideId(val value: String) {
    init { require(value.isNotBlank()) { "rideId must not be blank" } }
    override fun toString(): String = value
}

@JvmInline
value class PassengerId(val value: String) {
    init { require(value.isNotBlank()) { "passengerId must not be blank" } }
}

@JvmInline
value class DriverId(val value: String) {
    init { require(value.isNotBlank()) { "driverId must not be blank" } }
}

@JvmInline
value class Location(val value: String) {
    init { require(value.isNotBlank()) { "location must not be blank" } }
}
