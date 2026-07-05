package com.cloudpay.taxi

import java.time.Instant
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs
import kotlin.test.assertTrue

class RideServiceTest {
    private val rideId = RideId("ride-123")
    private val passengerId = PassengerId("passenger-456")
    private val driverId = DriverId("driver-789")
    private val pickup = Location("1 Cloudpay Street")
    private val destination = Location("99 Kotlin Avenue")

    fun `creating a ride stores RideCreated event and starts as pending`() {
        val fixture = fixture()

        val createdRideId = fixture.service.createRide(passengerId, pickup, destination)

        assertEquals(rideId, createdRideId)
        assertEquals(RideStatus.PENDING, fixture.service.getStatus(rideId))

        val events = fixture.service.getEvents(rideId)
        assertEquals(1, events.size)
        val created = assertIs<RideCreated>(events.single())
        assertEquals(passengerId, created.passengerId)
        assertEquals(pickup, created.pickup)
        assertEquals(destination, created.destination)
        assertEquals(Instant.parse("2026-01-01T10:00:00Z"), created.occurredAt)
    }

    fun `ride can move through the happy path lifecycle using events as source of truth`() {
        val fixture = fixture()
        fixture.service.createRide(passengerId, pickup, destination)

        fixture.clock.tickTo(Instant.parse("2026-01-01T10:01:00Z"))
        fixture.service.acceptRide(rideId, driverId)

        fixture.clock.tickTo(Instant.parse("2026-01-01T10:05:00Z"))
        fixture.service.markDriverArrived(rideId)

        fixture.clock.tickTo(Instant.parse("2026-01-01T10:07:00Z"))
        fixture.service.startDriving(rideId)

        fixture.clock.tickTo(Instant.parse("2026-01-01T10:25:00Z"))
        fixture.service.finishRide(rideId)

        assertEquals(RideStatus.FINISHED, fixture.service.getStatus(rideId))
        assertEquals(
            listOf(
                RideCreated::class,
                RideAccepted::class,
                DriverArrivedAtPickup::class,
                PassengerPickedUp::class,
                RideFinished::class
            ),
            fixture.service.getEvents(rideId).map { it::class }
        )
    }

    private fun fixture(): Fixture {
        val clock = TestClock()
        val eventStore = InMemoryRideEventStore()
        val service = RideService(
            eventStore = eventStore,
            clock = clock,
            rideIdGenerator = { rideId }
        )
        return Fixture(service, clock)
    }

    private data class Fixture(
        val service: RideService,
        val clock: TestClock
    )
}
