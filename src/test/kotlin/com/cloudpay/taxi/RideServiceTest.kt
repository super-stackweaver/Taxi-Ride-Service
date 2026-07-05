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

    fun `invalid lifecycle transition fails with meaningful error and does not append event`() {
        val fixture = fixture()
        fixture.service.createRide(passengerId, pickup, destination)

        val error = assertFailsWith<IllegalRideTransitionException> {
            fixture.service.startDriving(rideId)
        }

        assertTrue(error.message!!.contains("Cannot start driving ride ride-123 while it is PENDING"))
        assertEquals(RideStatus.PENDING, fixture.service.getStatus(rideId))
        assertEquals(1, fixture.service.getEvents(rideId).size)
    }

    fun `ride can be canceled before driving but not once passenger is in the car`() {
        val canceledBeforeDriving = fixture()
        canceledBeforeDriving.service.createRide(passengerId, pickup, destination)
        canceledBeforeDriving.service.acceptRide(rideId, driverId)
        canceledBeforeDriving.service.markDriverArrived(rideId)

        canceledBeforeDriving.service.cancelRide(rideId, "Passenger no longer needs the ride")

        assertEquals(RideStatus.CANCELED, canceledBeforeDriving.service.getStatus(rideId))
        val cancelEvent = assertIs<RideCanceled>(canceledBeforeDriving.service.getEvents(rideId).last())
        assertEquals(RideStatus.WAITING, cancelEvent.canceledFrom)

        val alreadyDriving = fixture()
        alreadyDriving.service.createRide(passengerId, pickup, destination)
        alreadyDriving.service.acceptRide(rideId, driverId)
        alreadyDriving.service.markDriverArrived(rideId)
        alreadyDriving.service.startDriving(rideId)

        val error = assertFailsWith<IllegalRideTransitionException> {
            alreadyDriving.service.cancelRide(rideId, "Too late")
        }

        assertTrue(error.message!!.contains("Cannot cancel ride ride-123 while it is DRIVING"))
        assertEquals(RideStatus.DRIVING, alreadyDriving.service.getStatus(rideId))
        assertEquals(4, alreadyDriving.service.getEvents(rideId).size)
    }

    fun `status can be reconstructed at a point in time by replaying events up to that timestamp`() {
        val fixture = fixture()

        fixture.clock.tickTo(Instant.parse("2026-01-01T10:00:00Z"))
        fixture.service.createRide(passengerId, pickup, destination)

        fixture.clock.tickTo(Instant.parse("2026-01-01T10:01:00Z"))
        fixture.service.acceptRide(rideId, driverId)

        fixture.clock.tickTo(Instant.parse("2026-01-01T10:05:00Z"))
        fixture.service.markDriverArrived(rideId)

        fixture.clock.tickTo(Instant.parse("2026-01-01T10:07:00Z"))
        fixture.service.startDriving(rideId)

        assertEquals(RideStatus.PENDING, fixture.service.getStatus(rideId, Instant.parse("2026-01-01T10:00:30Z")))
        assertEquals(RideStatus.ACCEPTED, fixture.service.getStatus(rideId, Instant.parse("2026-01-01T10:03:00Z")))
        assertEquals(RideStatus.WAITING, fixture.service.getStatus(rideId, Instant.parse("2026-01-01T10:06:00Z")))
        assertEquals(RideStatus.DRIVING, fixture.service.getStatus(rideId, Instant.parse("2026-01-01T10:08:00Z")))
    }

    fun `unknown ride and timestamp before creation return explicit not found errors`() {
        val fixture = fixture()
        val unknownRideId = RideId("missing-ride")

        val missing = assertFailsWith<RideNotFoundException> {
            fixture.service.getStatus(unknownRideId)
        }
        assertTrue(missing.message!!.contains("Ride missing-ride was not found"))

        fixture.service.createRide(passengerId, pickup, destination)

        val beforeCreation = assertFailsWith<RideNotFoundException> {
            fixture.service.getStatus(rideId, Instant.parse("2026-01-01T09:59:59Z"))
        }
        assertTrue(beforeCreation.message!!.contains("Ride ride-123 did not exist at 2026-01-01T09:59:59Z"))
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
