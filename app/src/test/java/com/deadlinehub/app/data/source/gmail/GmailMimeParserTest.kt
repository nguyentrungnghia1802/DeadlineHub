package com.deadlinehub.app.data.source.gmail

import java.net.URI
import java.time.Instant
import java.util.Base64
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class GmailMimeParserTest {
    @Test
    fun `http Gmail endpoint is rejected`() {
        assertThrows(IllegalArgumentException::class.java) {
            HttpGmailApiClient(URI.create("http://example.test/gmail/"))
        }
    }

    @Test
    fun `plain text headers and timestamp are parsed`() {
        val message =
            GmailMessagePayload(
                id = "plain-1",
                threadId = "thread-1",
                internalDateMillis = null,
                payload =
                    part(
                        mimeType = "text/plain",
                        body = "Please submit the report by Friday 13:00.",
                        headers =
                            listOf(
                                GmailHeader("From", "Ada <ada@example.com>"),
                                GmailHeader("Subject", "Report deadline"),
                                GmailHeader("Date", "Tue, 25 Aug 2026 10:00:00 +0000")
                            )
                    )
            )

        val parsed = GmailMimeParser.parse(message)

        assertEquals("Ada <ada@example.com>", parsed.sender)
        assertEquals("Report deadline", parsed.subject)
        assertEquals("Please submit the report by Friday 13:00.", parsed.body)
        assertEquals(Instant.parse("2026-08-25T10:00:00Z"), parsed.sentAt)
    }

    @Test
    fun `multipart prefers plain text and does not inspect attachments`() {
        val message =
            GmailMessagePayload(
                id = "multipart-1",
                threadId = null,
                internalDateMillis = 1_756_000_000_000,
                payload =
                    GmailMimePart(
                        mimeType = "multipart/alternative",
                        parts =
                            listOf(
                                part("text/html", "<p>HTML deadline</p>"),
                                part("text/plain", "Plain deadline by tomorrow."),
                                part("application/pdf", "not downloaded", filename = "brief.pdf")
                            )
                    )
            )

        assertEquals("Plain deadline by tomorrow.", GmailMimeParser.parse(message).body)
    }

    @Test
    fun `html fallback strips markup scripts and decodes entities`() {
        val html = "<html><script>alert(1)</script><p>Submit &amp; review</p><p>by 17:00</p></html>"
        val message = GmailMessagePayload(
            id = "html-1",
            threadId = null,
            internalDateMillis = null,
            payload = part("text/html", html)
        )

        val body = GmailMimeParser.parse(message).body

        assertEquals("Submit & review\nby 17:00", body)
        assertTrue("script content must be removed" !in body)
    }

    @Test
    fun `malformed body is safe and normalized message preserves external id`() {
        val message = GmailMessagePayload(
            id = "malformed-1",
            threadId = null,
            internalDateMillis = 1_756_000_000_000,
            payload = GmailMimePart(mimeType = "text/plain", bodyData = "%%%")
        )

        val normalized =
            GmailMimeParser.parse(message).toNormalized(Instant.parse("2026-08-26T00:00:00Z"))

        assertEquals("malformed-1", normalized.externalMessageId)
        assertEquals("", normalized.rawText)
    }

    private fun part(
        mimeType: String,
        body: String? = null,
        filename: String? = null,
        headers: List<GmailHeader> = emptyList()
    ): GmailMimePart {
        val encodedBody =
            body?.let {
                Base64.getUrlEncoder().withoutPadding().encodeToString(it.toByteArray())
            }
        return GmailMimePart(
            mimeType = mimeType,
            filename = filename,
            headers = headers,
            bodyData = encodedBody
        )
    }
}
