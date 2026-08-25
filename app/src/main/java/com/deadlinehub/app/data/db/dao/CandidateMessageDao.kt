package com.deadlinehub.app.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.deadlinehub.app.data.db.entity.CandidateMessageEntity
import com.deadlinehub.app.data.db.entity.SourceOrderRow
import java.time.Instant
import kotlinx.coroutines.flow.Flow

@Dao
interface CandidateMessageDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(message: CandidateMessageEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(messages: List<CandidateMessageEntity>): List<Long>

    @Query("SELECT * FROM candidate_messages WHERE contentHash = :contentHash LIMIT 1")
    suspend fun findByContentHash(contentHash: String): CandidateMessageEntity?

    @Query(
        "SELECT * FROM candidate_messages " +
            "WHERE sourceType = :sourceType AND externalMessageId = :externalMessageId LIMIT 1"
    )
    suspend fun findByExternalMessageId(
        sourceType: String,
        externalMessageId: String
    ): CandidateMessageEntity?

    @Query(
        "SELECT * FROM candidate_messages " +
            "WHERE sourceType = :sourceType AND notificationKey = :notificationKey LIMIT 1"
    )
    suspend fun findByNotificationKey(
        sourceType: String,
        notificationKey: String
    ): CandidateMessageEntity?

    @Query(
        "SELECT * FROM candidate_messages " +
            "WHERE expiresAt > :now " +
            "ORDER BY COALESCE(messageTimestamp, capturedAt) DESC"
    )
    fun getUnexpiredMessages(now: Instant): Flow<List<CandidateMessageEntity>>

    @Query(
        "SELECT * FROM candidate_messages " +
            "WHERE sourceType = :sourceType AND expiresAt > :now " +
            "ORDER BY COALESCE(messageTimestamp, capturedAt) DESC"
    )
    fun getUnexpiredMessagesForSource(
        sourceType: String,
        now: Instant
    ): Flow<List<CandidateMessageEntity>>

    @Query(
        "SELECT sourceType, MAX(COALESCE(messageTimestamp, capturedAt)) AS lastContentUpdateAt " +
            "FROM candidate_messages " +
            "WHERE expiresAt > :now " +
            "GROUP BY sourceType " +
            "ORDER BY lastContentUpdateAt DESC"
    )
    fun getSourceOrder(now: Instant): Flow<List<SourceOrderRow>>

    @Query("DELETE FROM candidate_messages WHERE expiresAt <= :now")
    suspend fun deleteExpired(now: Instant): Int

    @Query("DELETE FROM candidate_messages WHERE id = :id")
    suspend fun deleteById(id: Long): Int

    @Query("SELECT COUNT(*) FROM candidate_messages WHERE expiresAt > :now")
    suspend fun countUnexpired(now: Instant): Int
}
