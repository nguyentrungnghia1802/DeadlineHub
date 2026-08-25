package com.deadlinehub.app.data.source.gmail

import com.deadlinehub.app.core.model.SourceError
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URI
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

class HttpGmailApiClient(
    private val baseUri: URI = URI.create("https://gmail.googleapis.com/gmail/v1/users/me/")
) : GmailApiClient {
    init {
        require(baseUri.scheme.equals("https", ignoreCase = true)) {
            "Gmail API base URI must use HTTPS"
        }
    }

    override suspend fun listMessageIds(
        accessToken: String,
        query: String,
        pageToken: String?
    ): GmailApiResult<GmailListPage> = getJson(
        accessToken,
        buildUri(
            path = "messages",
            parameters =
                buildMap {
                    put("q", query)
                    put("maxResults", "100")
                    pageToken?.let { put("pageToken", it) }
                }
        )
    ).map { json ->
        val messages =
            json.optJSONArray("messages")?.let { array ->
                (0 until array.length()).mapNotNull { index ->
                    array.optJSONObject(index)?.optString("id")?.takeIf { it.isNotBlank() }
                }
            } ?: emptyList()
        GmailListPage(
            messageIds = messages,
            nextPageToken = json.optString("nextPageToken").takeIf { it.isNotBlank() }
        )
    }

    override suspend fun getMessage(
        accessToken: String,
        messageId: String
    ): GmailApiResult<GmailMessagePayload> = getJson(
        accessToken,
        buildUri(
            path = "messages/${encodePathSegment(messageId)}",
            parameters = mapOf("format" to "full")
        )
    ).map { json -> GmailMessagePayload.fromJson(json.toString()) }

    private suspend fun getJson(accessToken: String, uri: URI): GmailApiResult<JSONObject> =
        withContext(Dispatchers.IO) {
            runCatching {
                val connection = (uri.toURL().openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 15_000
                    readTimeout = 30_000
                    setRequestProperty("Authorization", "Bearer $accessToken")
                    setRequestProperty("Accept", "application/json")
                }
                try {
                    val status = connection.responseCode
                    val response =
                        (if (status in 200..299) connection.inputStream else connection.errorStream)
                            ?.bufferedReader()
                            ?.use { reader -> reader.readText() }
                            .orEmpty()
                    when {
                        status in 200..299 -> GmailApiResult.Success(JSONObject(response))

                        status == 401 || status == 403 ->
                            GmailApiResult.Failure(SourceError.AuthenticationRequired())

                        status == 429 ->
                            GmailApiResult.Failure(
                                SourceError.RateLimited(),
                                connection.getHeaderField("Retry-After")?.toLongOrNull()
                            )

                        status >= 500 ->
                            GmailApiResult.Failure(
                                SourceError.NetworkUnavailable(
                                    "Gmail service returned HTTP $status"
                                )
                            )

                        else ->
                            GmailApiResult.Failure(
                                SourceError.Unknown("Gmail API returned HTTP $status")
                            )
                    }
                } finally {
                    connection.disconnect()
                }
            }.getOrElse { throwable ->
                when (throwable) {
                    is IOException ->
                        GmailApiResult.Failure(SourceError.NetworkUnavailable(cause = throwable))

                    else -> GmailApiResult.Failure(SourceError.ParseFailure(cause = throwable))
                }
            }
        }

    private fun buildUri(path: String, parameters: Map<String, String>): URI {
        val query =
            parameters.entries.joinToString("&") { (key, value) ->
                "${encodeQueryComponent(key)}=${encodeQueryComponent(value)}"
            }
        return baseUri.resolve("$path?$query")
    }

    private fun encodeQueryComponent(value: String): String =
        URLEncoder.encode(value, StandardCharsets.UTF_8.name())

    private fun encodePathSegment(value: String): String =
        value.replace("%", "%25").replace("/", "%2F")
}

private inline fun <T, R> GmailApiResult<T>.map(transform: (T) -> R): GmailApiResult<R> =
    when (this) {
        is GmailApiResult.Success -> runCatching { GmailApiResult.Success(transform(value)) }
            .getOrElse { GmailApiResult.Failure(SourceError.ParseFailure(cause = it)) }

        is GmailApiResult.Failure -> this
    }
