package com.cloudpay.taxi

interface EventStore {
    fun append(rideId: RideId, expectedVersion: Int, event: RideEvent)
    fun load(rideId: RideId): List<RideEvent>
}
