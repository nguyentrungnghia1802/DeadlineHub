package com.deadlinehub.app.core.logging

import android.util.Log
import com.deadlinehub.app.BuildConfig
import java.security.MessageDigest

interface RedactedLogger {
    fun debug(eventId: String, details: Map<String, String> = emptyMap())

    fun error(eventId: String, throwable: Throwable? = null)
}

class AndroidRedactedLogger(private val tag: String = "DeadlineHub") : RedactedLogger {
    override fun debug(eventId: String, details: Map<String, String>) {
        if (!BuildConfig.DEBUG) return
        Log.d(tag, format(eventId, details))
    }

    override fun error(eventId: String, throwable: Throwable?) {
        Log.e(tag, format(eventId), throwable?.let { safeError(it) })
    }

    private fun format(eventId: String, details: Map<String, String> = emptyMap()): String {
        val safeDetails =
            details.entries.joinToString(",") { (key, value) ->
                "$key=${redact(value)}"
            }
        return if (safeDetails.isBlank()) eventId else "$eventId $safeDetails"
    }

    private fun safeError(throwable: Throwable): Throwable =
        IllegalStateException(throwable::class.java.simpleName)

    companion object {
        fun redact(value: String): String {
            val digest =
                MessageDigest.getInstance("SHA-256")
                    .digest(value.toByteArray(Charsets.UTF_8))
            return digest.take(8).joinToString("") { "%02x".format(it) }
        }
    }
}
