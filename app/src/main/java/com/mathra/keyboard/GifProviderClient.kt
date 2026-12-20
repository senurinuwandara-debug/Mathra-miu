package com.mathra.keyboard

import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

sealed class GifFetchResult {
    data class Success(val items: List<GifItem>) : GifFetchResult()
    data class Disabled(val message: String) : GifFetchResult()
    data class ApiKeyMissing(val message: String) : GifFetchResult()
    data class Error(val message: String) : GifFetchResult()
}

/**
 * Optional online GIF client backed by Tenor API v2 via HttpURLConnection.
 * Reads TENOR_API_KEY strictly from BuildConfig (never hardcoded, never prompted in UI).
 * Explicitly reports Disabled / ApiKeyMissing / Error states — NEVER fabricates live results.
 */
object GifProviderClient {

    val categories: List<String> = listOf(
        "Trending", "Teddy", "Cute", "Love", "Happy", "Reaction", "Sinhala", "Gaming"
    )

    private const val PLACEHOLDER_KEY = "MY_TENOR_API_KEY"

    fun isApiKeyConfigured(): Boolean {
        val key = BuildConfig.TENOR_API_KEY
        return key.isNotBlank() && key != PLACEHOLDER_KEY && !key.startsWith("YOUR_")
    }

    suspend fun fetchGifs(
        query: String,
        category: String,
        onlineEnabled: Boolean,
        limit: Int = 18
    ): GifFetchResult {
        if (!onlineEnabled) {
            return GifFetchResult.Disabled(
                "Online GIF search is turned off to protect privacy. Enable it in Smart Hub or toggle below."
            )
        }
        if (!isApiKeyConfigured()) {
            return GifFetchResult.ApiKeyMissing(
                "Live GIF search requires a Tenor API key configured as TENOR_API_KEY in AI Studio Secrets. Offline mode never shows fake internet results."
            )
        }

        return withContext(Dispatchers.IO) {
            runCatching {
                val apiKey = BuildConfig.TENOR_API_KEY
                val effectiveQuery = query.trim().ifEmpty {
                    if (category == "Trending") "" else category
                }
                val endpoint = if (effectiveQuery.isEmpty()) {
                    "https://tenor.googleapis.com/v2/featured?key=${enc(apiKey)}&limit=$limit&media_filter=gif,tinygif"
                } else {
                    "https://tenor.googleapis.com/v2/search?q=${enc(effectiveQuery)}&key=${enc(apiKey)}&limit=$limit&media_filter=gif,tinygif"
                }

                val conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 6000
                    readTimeout = 6000
                }
                try {
                    val code = conn.responseCode
                    if (code !in 200..299) {
                        return@withContext GifFetchResult.Error("GIF provider returned HTTP $code.")
                    }
                    val body = conn.inputStream.bufferedReader().use { it.readText() }
                    val items = parseTenorResponse(body, category)
                    GifFetchResult.Success(items)
                } finally {
                    conn.disconnect()
                }
            }.getOrElse { ex ->
                GifFetchResult.Error(ex.message ?: "Unable to reach Tenor GIF API.")
            }
        }
    }

    private fun parseTenorResponse(json: String, category: String): List<GifItem> {
        val root = JSONObject(json)
        val results = root.optJSONArray("results") ?: return emptyList()
        return buildList {
            for (i in 0 until results.length()) {
                val obj = results.optJSONObject(i) ?: continue
                val id = obj.optString("id")
                val title = obj.optString("content_description").ifBlank { "GIF" }
                val formats = obj.optJSONObject("media_formats") ?: continue
                val gifUrl = formats.optJSONObject("gif")?.optString("url").orEmpty()
                val tinyUrl = formats.optJSONObject("tinygif")?.optString("url").orEmpty()
                val finalUrl = gifUrl.ifBlank { tinyUrl }
                val preview = tinyUrl.ifBlank { finalUrl }
                if (id.isNotEmpty() && finalUrl.startsWith("https://") && preview.startsWith("https://")) {
                    add(
                        GifItem(
                            id = id,
                            title = title,
                            category = category,
                            url = finalUrl,
                            previewUrl = preview
                        )
                    )
                }
            }
        }
    }

    private fun enc(value: String): String = URLEncoder.encode(value, "UTF-8")
}
