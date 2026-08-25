package com.deadlinehub.app.data.source

/**
 * Framework-neutral boundary between an external source payload and the
 * normalized domain representation produced by that source.
 *
 * Concrete input/output models are added with the corresponding ordered tasks;
 * this generic foundation keeps Android notification and API payloads out of
 * detector and presentation code from the start.
 */
fun interface SourceAdapter<Input, Output> {
    suspend fun ingest(input: Input): List<Output>
}
