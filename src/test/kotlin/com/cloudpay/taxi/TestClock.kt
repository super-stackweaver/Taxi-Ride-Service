package com.cloudpay.taxi

import java.time.Clock
import java.time.Instant
import java.time.ZoneId
import java.time.ZoneOffset

class TestClock(
    private var currentInstant: Instant = Instant.parse("2026-01-01T10:00:00Z"),
    private val zone: ZoneId = ZoneOffset.UTC
) : Clock() {
    override fun getZone(): ZoneId = zone

    override fun withZone(zone: ZoneId): Clock = TestClock(currentInstant, zone)

    override fun instant(): Instant = currentInstant

    fun tickTo(nextInstant: Instant) {
        require(!nextInstant.isBefore(currentInstant)) {
            "test clock cannot move backwards"
        }
        currentInstant = nextInstant
    }
}
