package com.deadlinehub.app

import androidx.room.Database
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.RoomDatabase
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ApplicationGraphTest {
    @Test
    fun applicationProvidesRoomAndWorkManagerDependencies() {
        val application = ApplicationProvider.getApplicationContext<DeadlineHubApplication>()
        val database =
            application.container.databaseFactory
                .create(BootstrapTestDatabase::class.java, "bootstrap-test.db")
                .build()

        try {
            assertNotNull(application.container.clock)
            assertNotNull(application.container.clock.now())
            assertNotNull(application.container.workerFactory)
            assertTrue(database.openHelper.writableDatabase.isOpen)
        } finally {
            database.close()
            application.deleteDatabase("bootstrap-test.db")
        }
    }
}

@Entity
internal data class BootstrapTestEntity(@PrimaryKey val id: Int)

@Database(
    entities = [BootstrapTestEntity::class],
    version = 1,
    exportSchema = false
)
internal abstract class BootstrapTestDatabase : RoomDatabase()
