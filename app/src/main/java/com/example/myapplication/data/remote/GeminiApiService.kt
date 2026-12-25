package com.example.myapplication.data.remote

import android.util.Log
import com.example.myapplication.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

class GeminiApiService {

    private val sanitizedApiKey: String
        get() = BuildConfig.GEMINI_API_KEY.replace("\"", "").trim()

    fun isApiKeyValid(): Boolean = sanitizedApiKey.isNotEmpty() && sanitizedApiKey != "null"

    suspend fun generateContent(prompt: String): String = withContext(Dispatchers.IO) {
        val apiUrl = "https://generativelanguage.googleapis.com/v1beta/models/gemini-flash-latest:generateContent?key=$sanitizedApiKey"
        val url = URL(apiUrl)
        val conn = url.openConnection() as HttpURLConnection
        conn.requestMethod = "POST"
        conn.setRequestProperty("Content-Type", "application/json")
        conn.doOutput = true

        val jsonBody = JSONObject().apply {
            val contents = JSONArray().apply {
                val contentObj = JSONObject().apply {
                    val parts = JSONArray().apply {
                        put(JSONObject().apply { put("text", prompt) })
                    }
                    put("parts", parts)
                }
                put(contentObj)
            }
            put("contents", contents)
        }

        OutputStreamWriter(conn.outputStream).use { writer ->
            writer.write(jsonBody.toString())
            writer.flush()
        }

        val responseCode = conn.responseCode
        if (responseCode == HttpURLConnection.HTTP_OK) {
            val responseString = conn.inputStream.bufferedReader().use { it.readText() }
            val jsonResponse = JSONObject(responseString)

            val candidates = jsonResponse.getJSONArray("candidates")
            if (candidates.length() > 0) {
                val content = candidates.getJSONObject(0).getJSONObject("content")
                val parts = content.getJSONArray("parts")
                if (parts.length() > 0) {
                    return@withContext parts.getJSONObject(0).getString("text")
                }
            }
            "Xin lỗi, tôi không tìm thấy câu trả lời phù hợp."
        } else {
            val errorBody = conn.errorStream?.bufferedReader()?.use { it.readText() }
            Log.e("GeminiAPI", "HTTP Error $responseCode: $errorBody")
            throw Exception("HTTP Error $responseCode")
        }
    }
}
