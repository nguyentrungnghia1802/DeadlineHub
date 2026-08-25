package com.deadlinehub.app.core.time

import java.time.Instant
import java.time.ZoneId

/**
 * Injectable clock abstraction to ensure deterministic time handling across
 * ingestion, retention, and UI formatting.
 */
interface AppClock {
    fun now(): Instant

    fun zoneId(): ZoneId = ZoneId.systemDefault()
}
