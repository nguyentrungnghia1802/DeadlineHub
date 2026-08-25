package com.deadlinehub.app.data.source

import com.deadlinehub.app.core.model.NormalizedMessage
import com.deadlinehub.app.core.model.SourceType
import java.time.Instant
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class SourceAdapterTest {
    @Test
    fun `adapter boundary returns normalized message without framework coupling`() = runTest {
        val now = Instant.parse("2026-08-25T10:00:00Z")
        val adapter =
            object : SourceAdapter<String> {
                override val sourceType: SourceType = SourceType.ZALO

                override suspend fun ingest(input: String): List<NormalizedMessage> = listOf(
                    NormalizedMessage(
                        sourceType = sourceType,
                        capturedAt = now,
                        rawText = input.trim(),
                        payloadFingerprint = "fp-${input.trim().hashCode()}"
                    )
                )
            }

        val result = adapter.ingest("  Test deadline message  ")
        assertEquals(1, result.size)
        assertEquals(SourceType.ZALO, result[0].sourceType)
        assertEquals("Test deadline message", result[0].rawText)
        assertEquals(now, result[0].capturedAt)
    }
}
