package com.deadlinehub.app.data.db.entity

import java.time.Instant

/**
 * Projection row representing the ordering and freshness timestamp of a source group.
 */
data class SourceOrderRow(val sourceType: String, val lastContentUpdateAt: Instant)
