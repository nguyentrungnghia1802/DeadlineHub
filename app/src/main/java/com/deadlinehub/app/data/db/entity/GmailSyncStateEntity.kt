package com.deadlinehub.app.data.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.Instant

@Entity(tableName = "gmail_sync_state")
data class GmailSyncStateEntity(
    @PrimaryKey
    val accountId: String,
    val authenticated: Boolean,
    val lastSuccessfulSyncAt: Instant?,
    val queryBoundary: String?
)
