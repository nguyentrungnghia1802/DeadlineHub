package com.deadlinehub.app.core.time

import java.time.Duration
import java.time.Instant
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AppClockTest {
    @Test
    fun `SystemAppClock returns current time and system zone`() {
        val clock = SystemAppClock()
        val before = Instant.now()
        val clockTime = clock.now()
        val after = Instant.now()

        assertTrue(!clockTime.isBefore(before))
        assertTrue(!clockTime.isAfter(after))
        assertNotNull(clock.zoneId())
    }

    @Test
    fun `FakeAppClock advances time accurately without sleeping`() {
        val start = Instant.parse("2026-08-25T10:00:00Z")
        val fakeClock = FakeAppClock(initialTime = start, zoneId = ZoneId.of("UTC"))

        assertEquals(start, fakeClock.now())
        assertEquals(ZoneId.of("UTC"), fakeClock.zoneId())

        fakeClock.advanceBySeconds(30)
        assertEquals(start.plusSeconds(30), fakeClock.now())

        fakeClock.advanceByMillis(500)
        assertEquals(start.plusSeconds(30).plusMillis(500), fakeClock.now())

        fakeClock.advanceByHours(72)
        assertEquals(
            start.plusSeconds(30).plusMillis(500).plus(Duration.ofHours(72)),
            fakeClock.now()
        )

        val newTime = Instant.parse("2026-08-30T00:00:00Z")
        fakeClock.setTime(newTime)
        assertEquals(newTime, fakeClock.now())
    }
}
