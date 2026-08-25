package com.deadlinehub.app.core.time

import java.time.Instant
import java.time.ZoneId

/**
 * Production implementation of [AppClock] using system clock.
 */
class SystemAppClock(private val zoneId: ZoneId = ZoneId.systemDefault()) : AppClock {
    override fun now(): Instant = Instant.now()

    override fun zoneId(): ZoneId = zoneId
}
