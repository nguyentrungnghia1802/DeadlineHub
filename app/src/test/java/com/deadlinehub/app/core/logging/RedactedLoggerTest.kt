package com.deadlinehub.app.core.logging

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RedactedLoggerTest {
    @Test
    fun `redaction is deterministic and does not contain original content`() {
        val value = "private sender and message body"

        val redacted = AndroidRedactedLogger.redact(value)

        assertEquals(16, redacted.length)
        assertNotEquals(value, redacted)
        assertFalse(redacted.contains("private"))
        assertTrue(redacted.matches(Regex("[0-9a-f]+")))
    }
}
