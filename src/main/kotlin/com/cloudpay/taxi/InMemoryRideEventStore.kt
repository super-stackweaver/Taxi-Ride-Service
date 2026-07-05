package com.cloudpay.taxi

class InMemoryRideEventStore : EventStore {
    override fun append(rideId: RideId, expectedVersion: Int, event: RideEvent) {
        TODO("event storage will be driven by tests")
    }

    override fun load(rideId: RideId): List<RideEvent> = emptyList()
}
