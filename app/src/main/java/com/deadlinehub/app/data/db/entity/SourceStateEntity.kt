package com.deadlinehub.app.data.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.Instant

@Entity(tableName = "source_states")
data class SourceStateEntity(
    @PrimaryKey
    val sourceType: String,
    val isEnabled: Boolean,
    val lastContentUpdateAt: Instant?,
    val lastSuccessfulSyncAt: Instant?,
    val lastFailedSyncAt: Instant?,
    val lastErrorCode: String?
)
