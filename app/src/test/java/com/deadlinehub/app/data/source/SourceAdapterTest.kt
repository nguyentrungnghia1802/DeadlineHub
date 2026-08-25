package com.deadlinehub.app.data.source

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class SourceAdapterTest {
    @Test
    fun `adapter boundary returns normalized output without framework coupling`() = runTest {
        val adapter =
            SourceAdapter<String, String> { input ->
                listOf(input.trim())
            }

        assertEquals(listOf("synthetic payload"), adapter.ingest(" synthetic payload "))
    }
}
