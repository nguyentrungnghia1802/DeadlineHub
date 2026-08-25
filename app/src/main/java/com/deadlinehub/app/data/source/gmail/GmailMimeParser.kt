package com.deadlinehub.app.data.source.gmail

import com.deadlinehub.app.core.model.NormalizedMessage
import com.deadlinehub.app.data.source.notification.NotificationDeduplicator
import java.time.Instant
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.util.Base64
import java.util.Locale

data class ParsedGmailMessage(
    val externalMessageId: String,
    val sender: String?,
    val subject: String?,
    val body: String,
    val sentAt: Instant?
) {
    fun toNormalized(capturedAt: Instant): NormalizedMessage {
        val displayText =
            listOfNotNull(
                subject?.takeIf { it.isNotBlank() },
                body.takeIf { it.isNotBlank() }
            ).joinToString("\n\n")
        val fingerprint =
            NotificationDeduplicator.computeFingerprint(
                sourceTypeName = "GMAIL",
                conversation = subject,
                sender = sender,
                rawText = displayText
            )
        return NormalizedMessage(
            sourceType = com.deadlinehub.app.core.model.SourceType.GMAIL,
            sourcePackage = "com.google.android.gm",
            externalMessageId = externalMessageId,
            sender = sender,
            conversation = subject,
            sentAt = sentAt,
            capturedAt = capturedAt,
            rawText = displayText,
            payloadFingerprint = fingerprint,
            metadata = mapOf("subject" to (subject ?: ""))
        )
    }
}

object GmailMimeParser {
    fun parse(message: GmailMessagePayload): ParsedGmailMessage {
        val headers = message.payload.allHeaders()
        val sender = headers.firstValue("From")?.takeIf { it.isNotBlank() }
        val subject = headers.firstValue("Subject")?.takeIf { it.isNotBlank() }
        val dateHeader = headers.firstValue("Date")
        val body = extractBody(message.payload)
        return ParsedGmailMessage(
            externalMessageId = message.id,
            sender = sender,
            subject = subject,
            body = body,
            sentAt = parseDate(dateHeader) ?: message.internalDateMillis?.let(Instant::ofEpochMilli)
        )
    }

    private fun extractBody(root: GmailMimePart): String {
        val parts = root.flatten()
        val plain =
            parts
                .filter { it.mimeType.equals("text/plain", ignoreCase = true) }
                .mapNotNull { decodePart(it) }
                .firstOrNull { it.isNotBlank() }
        if (plain != null) return normalizeText(plain)

        val html =
            parts
                .filter { it.mimeType.equals("text/html", ignoreCase = true) }
                .mapNotNull { decodePart(it) }
                .firstOrNull { it.isNotBlank() }
        return normalizeText(html?.let(::htmlToText).orEmpty())
    }

    private fun decodePart(part: GmailMimePart): String? {
        val encoded = part.bodyData ?: return null
        val normalized = encoded.replace("-", "+").replace("_", "/")
        val padded = normalized.padEnd((normalized.length + 3) / 4 * 4, '=')
        val bytes = runCatching { Base64.getDecoder().decode(padded) }.getOrNull() ?: return null
        val value = bytes.toString(Charsets.UTF_8)
        val transferEncoding = part.headers.firstValue("Content-Transfer-Encoding")
        return if (transferEncoding.equals("quoted-printable", ignoreCase = true)) {
            decodeQuotedPrintable(value)
        } else {
            value
        }
    }

    private fun decodeQuotedPrintable(value: String): String {
        val normalized = value.replace("=\r\n", "").replace("=\n", "")
        val output = StringBuilder(normalized.length)
        var index = 0
        while (index < normalized.length) {
            if (normalized[index] == '=' && index + 2 < normalized.length) {
                val hex = normalized.substring(index + 1, index + 3)
                val decoded = hex.toIntOrNull(16)
                if (decoded != null) {
                    output.append(decoded.toChar())
                    index += 3
                    continue
                }
            }
            output.append(normalized[index])
            index++
        }
        return output.toString()
    }

    private fun htmlToText(html: String): String = html
        .replace(Regex("(?is)<(script|style)\\b.*?</\\1>"), "")
        .replace(Regex("(?i)<br\\s*/?>"), "\n")
        .replace(Regex("(?i)</(p|div|li|tr)>"), "\n")
        .replace(Regex("(?s)<[^>]+>"), "")
        .replace("&nbsp;", " ", ignoreCase = true)
        .replace("&amp;", "&", ignoreCase = true)
        .replace("&lt;", "<", ignoreCase = true)
        .replace("&gt;", ">", ignoreCase = true)
        .replace(Regex("&#(\\d+);")) { match ->
            match.groupValues[1].toIntOrNull()?.let { it.toChar().toString() } ?: match.value
        }

    private fun normalizeText(text: String): String = text
        .replace("\r\n", "\n")
        .replace('\r', '\n')
        .lines()
        .map(String::trimEnd)
        .joinToString("\n")
        .replace(Regex("\\n{3,}"), "\n\n")
        .trim()

    private fun parseDate(value: String?): Instant? {
        if (value.isNullOrBlank()) return null
        return runCatching {
            ZonedDateTime.parse(value.trim(), DateTimeFormatter.RFC_1123_DATE_TIME).toInstant()
        }.getOrElse { error ->
            if (error is DateTimeParseException) {
                runCatching {
                    ZonedDateTime.parse(
                        value.trim().replace(Regex("\\s+"), " "),
                        DateTimeFormatter.ofPattern("EEE, dd MMM yyyy HH:mm:ss Z", Locale.ENGLISH)
                    ).toInstant()
                }.getOrNull()
            } else {
                null
            }
        }
    }

    private fun GmailMimePart.flatten(): List<GmailMimePart> =
        listOf(this) + parts.flatMap { it.flatten() }

    private fun GmailMimePart.allHeaders(): List<GmailHeader> = flatten().flatMap { it.headers }

    private fun List<GmailHeader>.firstValue(name: String): String? =
        firstOrNull { it.name.equals(name, ignoreCase = true) }?.value
}
