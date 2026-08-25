package com.deadlinehub.app.worker

import org.junit.Assert.assertFalse
import org.junit.Test

class DeadlineHubWorkerFactoryTest {
    @Test
    fun `unknown worker is left to WorkManager fallback`() {
        val factory = DeadlineHubWorkerFactory()

        assertFalse(factory.hasFactory("com.deadlinehub.app.worker.NotRegisteredWorker"))
    }
}
