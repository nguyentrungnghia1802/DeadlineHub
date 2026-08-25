package com.deadlinehub.app.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.deadlinehub.app.data.db.converter.InstantConverters
import com.deadlinehub.app.data.db.converter.StringListConverter
import com.deadlinehub.app.data.db.dao.CandidateMessageDao
import com.deadlinehub.app.data.db.dao.GmailSyncStateDao
import com.deadlinehub.app.data.db.dao.SourceStateDao
import com.deadlinehub.app.data.db.entity.CandidateMessageEntity
import com.deadlinehub.app.data.db.entity.GmailSyncStateEntity
import com.deadlinehub.app.data.db.entity.SourceStateEntity

@Database(
    entities = [
        CandidateMessageEntity::class,
        SourceStateEntity::class,
        GmailSyncStateEntity::class
    ],
    version = 1,
    exportSchema = true
)
@TypeConverters(InstantConverters::class, StringListConverter::class)
abstract class DeadlineHubDatabase : RoomDatabase() {
    abstract fun candidateMessageDao(): CandidateMessageDao

    abstract fun sourceStateDao(): SourceStateDao

    abstract fun gmailSyncStateDao(): GmailSyncStateDao

    companion object {
        const val DATABASE_NAME = "deadlinehub.db"
    }
}
