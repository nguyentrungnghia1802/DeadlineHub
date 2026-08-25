package com.deadlinehub.app.domain.detector

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DetectorConfigTest {
    @Test
    fun `detector configuration has valid version and positive threshold`() {
        assertEquals("rules-1.0.0", DetectorConfig.DETECTOR_VERSION)
        assertTrue(DetectorConfig.ACCEPTANCE_THRESHOLD > 0)
    }

    @Test
    fun `all signal IDs have non-zero defined weights`() {
        assertTrue(DetectorConfig.SIGNAL_WEIGHTS.isNotEmpty())
        for ((signalId, weight) in DetectorConfig.SIGNAL_WEIGHTS) {
            assertTrue("Signal ID $signalId must not be blank", signalId.isNotBlank())
            assertTrue("Signal weight for $signalId must be non-zero", weight != 0)
        }
    }

    @Test
    fun `getWeight returns fallback 0 for unknown signal`() {
        assertEquals(0, DetectorConfig.getWeight("NON_EXISTENT_SIGNAL"))
    }
}
