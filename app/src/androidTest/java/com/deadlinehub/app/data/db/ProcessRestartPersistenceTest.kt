package com.deadlinehub.app.data.db

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.deadlinehub.app.core.model.RetentionPolicy
import com.deadlinehub.app.core.model.SourceType
import com.deadlinehub.app.data.db.entity.CandidateMessageEntity
import java.time.Instant
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ProcessRestartPersistenceTest {
    private val databaseName = "process-restart-test.db"

    @After
    fun cleanup() {
        ApplicationProvider.getApplicationContext<Context>().deleteDatabase(databaseName)
    }

    @Test
    fun roomDataAndOrderingSurviveDatabaseReopen() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val capturedAt = Instant.parse("2026-08-26T12:00:00Z")
        val candidate =
            CandidateMessageEntity(
                sourceType = SourceType.SLACK.name,
                sourcePackage = "com.slack",
                externalMessageId = "restart-1",
                notificationKey = null,
                sender = "Synthetic sender",
                conversation = "Project",
                messageTimestamp = capturedAt,
                capturedAt = capturedAt,
                rawText = "Submit before Friday",
                contentHash = "restart-hash",
                deadlineScore = 80,
                detectorVersion = "test",
                matchedSignalIds = listOf("test.signal"),
                strongRuleId = null,
                expiresAt = RetentionPolicy.computeExpiry(capturedAt)
            )
        Room.databaseBuilder(context, DeadlineHubDatabase::class.java, databaseName)
            .build()
            .also { firstDatabase ->
                firstDatabase.candidateMessageDao().insert(candidate)
                firstDatabase.close()
            }

        val reopened =
            Room.databaseBuilder(context, DeadlineHubDatabase::class.java, databaseName)
                .build()
        try {
            val messages =
                reopened.candidateMessageDao().getUnexpiredMessages(capturedAt).first()
            assertEquals(1, messages.size)
            assertEquals(SourceType.SLACK.name, messages.first().sourceType)
            assertEquals("restart-1", messages.first().externalMessageId)
        } finally {
            reopened.close()
        }
    }
}
