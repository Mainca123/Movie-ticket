package com.example.myapplication.data.remote

import android.text.Html
import android.util.Log
import com.example.myapplication.BuildConfig
import com.example.myapplication.data.model.YouTubeVideo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

class YouTubeApiService {

    private val sanitizedApiKey: String
        get() = BuildConfig.YOUTUBE_API_KEY.replace("\"", "").trim()

    fun isApiKeyValid(): Boolean = sanitizedApiKey.isNotEmpty() && sanitizedApiKey != "null"

    suspend fun searchVideos(query: String, maxResults: Int = 8): List<YouTubeVideo> =
        withContext(Dispatchers.IO) {
            if (!isApiKeyValid()) {
                throw IllegalStateException("Chưa cấu hình YOUTUBE_API_KEY trong file local.properties.")
            }

            val encodedQuery = URLEncoder.encode(query.trim(), "UTF-8")
            val apiUrl =
                "https://www.googleapis.com/youtube/v3/search" +
                    "?part=snippet&type=video&maxResults=$maxResults&q=$encodedQuery&key=$sanitizedApiKey"

            val conn = (URL(apiUrl).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 15000
                readTimeout = 15000
            }

            try {
                val responseCode = conn.responseCode
                if (responseCode == HttpURLConnection.HTTP_OK) {
                    val responseString = conn.inputStream.bufferedReader().use { it.readText() }
                    parseSearchResults(responseString)
                } else {
                    val errorBody = conn.errorStream?.bufferedReader()?.use { it.readText() }.orEmpty()
                    Log.e("YouTubeAPI", "HTTP Error $responseCode: $errorBody")
                    val message = when (responseCode) {
                        400 -> "Yêu cầu YouTube API không hợp lệ (HTTP 400). Kiểm tra lại API Key."
                        403 -> "API Key bị từ chối hoặc hết hạn mức (HTTP 403). Hãy kiểm tra đã bật YouTube Data API v3 chưa."
                        else -> "Lỗi gọi YouTube API (HTTP $responseCode)."
                    }
                    throw Exception(message)
                }
            } finally {
                conn.disconnect()
            }
        }

    private fun parseSearchResults(jsonString: String): List<YouTubeVideo> {
        val result = mutableListOf<YouTubeVideo>()
        val root = JSONObject(jsonString)
        val items = root.optJSONArray("items") ?: return result

        for (i in 0 until items.length()) {
            val item = items.optJSONObject(i) ?: continue
            val idObj = item.optJSONObject("id") ?: continue
            val videoId = idObj.optString("videoId", "")
            if (videoId.isEmpty()) continue

            val snippet = item.optJSONObject("snippet") ?: continue
            val rawTitle = snippet.optString("title", "Không có tiêu đề")
            val rawChannel = snippet.optString("channelTitle", "")
            val thumbnails = snippet.optJSONObject("thumbnails")
            val thumbUrl = thumbnails?.optJSONObject("medium")?.optString("url")
                ?: thumbnails?.optJSONObject("default")?.optString("url")
                ?: "https://img.youtube.com/vi/$videoId/hqdefault.jpg"

            result.add(
                YouTubeVideo(
                    videoId = videoId,
                    title = decodeHtml(rawTitle),
                    channelTitle = decodeHtml(rawChannel),
                    thumbnailUrl = thumbUrl
                )
            )
        }
        return result
    }

    private fun decodeHtml(text: String): String {
        return Html.fromHtml(text, Html.FROM_HTML_MODE_LEGACY).toString()
    }
}
