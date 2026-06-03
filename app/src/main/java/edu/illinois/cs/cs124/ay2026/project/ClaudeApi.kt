package edu.illinois.cs.cs124.ay2026.project

import android.util.Log
import edu.illinois.cs.cs124.ay2026.project.BuildConfig
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject

/** Calls the Claude API to summarize academic abstracts. */
object ClaudeApi {
    private val client = OkHttpClient()
    private const val TAG = "ClaudeApi"
    private const val API_URL = "https://api.anthropic.com/v1/messages"
    private const val MODEL = "claude-haiku-4-5-20251001"

    /**
     * Summarizes [abstractText] using the Claude API.
     * Runs synchronously — call from a background thread.
     * @throws Exception if the key is missing, the network fails, or the API returns an error.
     */
    fun summarize(abstractText: String): String {
        val apiKey = BuildConfig.CLAUDE_API_KEY
        if (apiKey.isBlank()) {
            throw Exception("No Claude API key found. Add claudeApiKey to local.properties.")
        }

        val maskedKey = if (apiKey.length > 4) "****${apiKey.takeLast(4)}" else "****"
        Log.d(TAG, "Using API key: $maskedKey")

        val prompt = "Summarize the following academic abstract in 2-3 clear sentences " +
            "suitable for a general audience:\n\n$abstractText"

        val bodyJson = JSONObject().apply {
            put("model", MODEL)
            put("max_tokens", 256)
            put("messages", JSONArray().apply {
                put(JSONObject().apply {
                    put("role", "user")
                    put("content", prompt)
                })
            })
        }.toString()
        Log.d(TAG, "Request body: $bodyJson")

        val requestBody = bodyJson.toRequestBody("application/json".toMediaType())

        val request = Request.Builder()
            .url(API_URL)
            .post(requestBody)
            .header("x-api-key", apiKey)
            .header("anthropic-version", "2023-06-01")
            .header("content-type", "application/json")
            .build()

        client.newCall(request).execute().use { response ->
            val responseBody = response.body?.string() ?: ""
            if (!response.isSuccessful) {
                Log.e(TAG, "API error ${response.code}: $responseBody")
                throw Exception("Claude API error ${response.code}: $responseBody")
            }
            val json = JSONObject(responseBody)
            return json.getJSONArray("content").getJSONObject(0).getString("text").trim()
        }
    }
}
