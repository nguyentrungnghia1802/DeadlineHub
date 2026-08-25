package com.deadlinehub.app.core.time

import java.time.Duration
import java.time.Instant
import java.time.ZoneId

/**
 * Controllable fake clock implementation for unit and integration testing.
 */
class FakeAppClock(
    initialTime: Instant = Instant.parse("2026-08-25T00:00:00Z"),
    private val zoneId: ZoneId = ZoneId.of("UTC")
) : AppClock {
    private var currentTime: Instant = initialTime

    override fun now(): Instant = currentTime

    override fun zoneId(): ZoneId = zoneId

    fun setTime(instant: Instant) {
        currentTime = instant
    }

    fun advanceBy(duration: Duration) {
        currentTime = currentTime.plus(duration)
    }

    fun advanceByMillis(millis: Long) {
        currentTime = currentTime.plusMillis(millis)
    }

    fun advanceBySeconds(seconds: Long) {
        currentTime = currentTime.plusSeconds(seconds)
    }

    fun advanceByHours(hours: Long) {
        currentTime = currentTime.plus(Duration.ofHours(hours))
    }
}
