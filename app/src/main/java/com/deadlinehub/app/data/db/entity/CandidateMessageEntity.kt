package com.deadlinehub.app.data.db.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import java.time.Instant

@Entity(
    tableName = "candidate_messages",
    indices = [
        Index(value = ["expiresAt"]),
        Index(value = ["sourceType", "capturedAt"]),
        Index(value = ["contentHash"]),
        Index(value = ["externalMessageId"]),
        Index(value = ["sourceType", "notificationKey"])
    ]
)
data class CandidateMessageEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val sourceType: String,
    val sourcePackage: String?,
    val externalMessageId: String?,
    val notificationKey: String?,
    val sender: String?,
    val conversation: String?,
    val messageTimestamp: Instant?,
    val capturedAt: Instant,
    val rawText: String,
    val contentHash: String,
    val deadlineScore: Int,
    val detectorVersion: String,
    val matchedSignalIds: List<String>,
    val strongRuleId: String?,
    val expiresAt: Instant
)
