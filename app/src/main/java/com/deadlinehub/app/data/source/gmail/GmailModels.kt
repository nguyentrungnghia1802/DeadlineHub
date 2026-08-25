package com.deadlinehub.app.data.source.gmail

import org.json.JSONObject

data class GmailHeader(val name: String, val value: String)

data class GmailMimePart(
    val mimeType: String,
    val filename: String? = null,
    val headers: List<GmailHeader> = emptyList(),
    val bodyData: String? = null,
    val parts: List<GmailMimePart> = emptyList()
)

data class GmailMessagePayload(
    val id: String,
    val threadId: String?,
    val internalDateMillis: Long?,
    val payload: GmailMimePart
) {
    companion object {
        fun fromJson(json: String): GmailMessagePayload {
            val root = JSONObject(json)
            return GmailMessagePayload(
                id = root.getString("id"),
                threadId = root.optString("threadId").takeIf { it.isNotBlank() },
                internalDateMillis = root.optString("internalDate").toLongOrNull(),
                payload = parsePart(root.optJSONObject("payload") ?: JSONObject())
            )
        }

        private fun parsePart(json: JSONObject): GmailMimePart {
            val headers =
                json.optJSONArray("headers")?.let { array ->
                    (0 until array.length()).mapNotNull { index ->
                        array.optJSONObject(index)?.let { header ->
                            val name = header.optString("name").trim()
                            val value = header.optString("value").trim()
                            if (name.isBlank()) null else GmailHeader(name, value)
                        }
                    }
                } ?: emptyList()
            val nestedParts =
                json.optJSONArray("parts")?.let { array ->
                    (0 until array.length()).mapNotNull { index ->
                        array.optJSONObject(index)?.let(::parsePart)
                    }
                } ?: emptyList()
            val body = json.optJSONObject("body")
            return GmailMimePart(
                mimeType = json.optString("mimeType", "application/octet-stream"),
                filename = json.optString("filename").takeIf { it.isNotBlank() },
                headers = headers,
                bodyData = body?.optString("data")?.takeIf { it.isNotBlank() },
                parts = nestedParts
            )
        }
    }
}

data class GmailListPage(val messageIds: List<String>, val nextPageToken: String?)

sealed interface GmailApiResult<out T> {
    data class Success<T>(val value: T) : GmailApiResult<T>

    data class Failure(
        val error: com.deadlinehub.app.core.model.SourceError,
        val retryAfterSeconds: Long? = null
    ) : GmailApiResult<Nothing>
}

interface GmailApiClient {
    suspend fun listMessageIds(
        accessToken: String,
        query: String,
        pageToken: String? = null
    ): GmailApiResult<GmailListPage>

    suspend fun getMessage(
        accessToken: String,
        messageId: String
    ): GmailApiResult<GmailMessagePayload>
}
