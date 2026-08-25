package com.deadlinehub.app.data.db.dao

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.deadlinehub.app.data.db.DeadlineHubDatabase
import com.deadlinehub.app.data.db.entity.SourceStateEntity
import java.time.Instant
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SourceStateDaoTest {
    private lateinit var database: DeadlineHubDatabase
    private lateinit var dao: SourceStateDao

    @Before
    fun createDb() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database =
            Room.inMemoryDatabaseBuilder(context, DeadlineHubDatabase::class.java)
                .allowMainThreadQueries()
                .build()
        dao = database.sourceStateDao()
    }

    @After
    fun closeDb() {
        database.close()
    }

    @Test
    fun upsertAndRetrieveSourceState() = runTest {
        val now = Instant.parse("2026-08-25T10:00:00Z")
        val state =
            SourceStateEntity(
                sourceType = "ZALO",
                isEnabled = true,
                lastContentUpdateAt = now,
                lastSuccessfulSyncAt = now.minusSeconds(60),
                lastFailedSyncAt = null,
                lastErrorCode = null
            )

        dao.upsert(state)

        val retrieved = dao.getState("ZALO").first()
        assertNotNull(retrieved)
        assertEquals("ZALO", retrieved?.sourceType)
        assertEquals(true, retrieved?.isEnabled)
        assertEquals(now, retrieved?.lastContentUpdateAt)

        val all = dao.getAllStates().first()
        assertEquals(1, all.size)

        dao.delete("ZALO")
        val afterDelete = dao.getState("ZALO").first()
        assertNull(afterDelete)
    }
}
