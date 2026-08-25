package com.deadlinehub.app.data.source

import com.deadlinehub.app.core.model.NormalizedMessage
import com.deadlinehub.app.core.model.SourceType

/**
 * Framework-neutral boundary between an external source payload and the
 * normalized domain representation produced by that source.
 */
interface SourceAdapter<in Input> {
    val sourceType: SourceType

    suspend fun ingest(input: Input): List<NormalizedMessage>
}
