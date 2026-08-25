package com.deadlinehub.app.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.deadlinehub.app.data.db.entity.GmailSyncStateEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface GmailSyncStateDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(state: GmailSyncStateEntity)

    @Query("SELECT * FROM gmail_sync_state WHERE accountId = :accountId LIMIT 1")
    fun getState(accountId: String): Flow<GmailSyncStateEntity?>

    @Query("DELETE FROM gmail_sync_state WHERE accountId = :accountId")
    suspend fun delete(accountId: String): Int
}
