package com.cloudpay.taxi

import java.util.concurrent.ConcurrentHashMap

class InMemoryRideEventStore : EventStore {
    private val streams = ConcurrentHashMap<RideId, MutableList<RideEvent>>()

    @Synchronized
    override fun append(rideId: RideId, expectedVersion: Int, event: RideEvent) {
        require(event.rideId == rideId) {
            "Cannot append event for ride ${event.rideId} to stream $rideId"
        }

        val stream = streams.getOrPut(rideId) { mutableListOf() }
        if (stream.size != expectedVersion) {
            throw VersionConflictException("Version conflict for ride $rideId")
        }

        stream.add(event)
    }

    @Synchronized
    override fun load(rideId: RideId): List<RideEvent> = streams[rideId]?.toList().orEmpty()
}
