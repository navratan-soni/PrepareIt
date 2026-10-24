package com.navratan.prepareit.ai

import com.navratan.prepareit.BuildConfig
import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.net.HttpURLConnection
import java.net.URL

/**
 * [LocalInferenceEngine] backed by the Gemini API, which serves Gemma 4 as a hosted model.
 *
 * Unlike the on-device engines this one requires a network connection and a Google AI Studio
 * API key (provided via `GEMINI_API_KEY` in local.properties → BuildConfig). It is an optional,
 * explicitly selected backend; the app's default is the fully offline local model.
 *
 * Implemented with [HttpURLConnection] + org.json to avoid adding a client SDK (and another
 * transitive Kotlin-version constraint).
 */
class GeminiInferenceEngine(
    private val apiKey: String = BuildConfig.GEMINI_API_KEY,
    private val model: String = BuildConfig.GEMINI_MODEL,
) : LocalInferenceEngine {

    private var ready = false

    override val isReady: Boolean
        get() = ready

    override suspend fun initialize(modelPath: String) {
        if (apiKey.isBlank()) {
            error("Gemini API key is not set. Add GEMINI_API_KEY to local.properties to use the Gemini backend.")
        }
        ready = true
    }

    override suspend fun generateText(prompt: String): String = withContext(Dispatchers.IO) {
        require(apiKey.isNotBlank()) { "Gemini API key is not set." }
        val parts = JSONArray().put(JSONObject().put("text", prompt))
        postContents(parts)
    }

    override val supportsMedia: Boolean
        get() = true

    override suspend fun generateFromMedia(
        prompt: String,
        media: List<InferenceMedia>,
    ): String = withContext(Dispatchers.IO) {
        require(apiKey.isNotBlank()) { "Gemini API key is not set." }
        val parts = JSONArray().put(JSONObject().put("text", prompt))
        media.forEach { item ->
            parts.put(
                JSONObject().put(
                    "inline_data",
                    JSONObject()
                        .put("mime_type", item.mimeType)
                        .put("data", Base64.encodeToString(item.bytes, Base64.NO_WRAP)),
                ),
            )
        }
        postContents(parts)
    }

    /** POSTs a single-turn `contents` request carrying [parts] and returns the model's text. */
    private fun postContents(parts: JSONArray): String {
        val endpoint = "https://generativelanguage.googleapis.com/v1beta/models/$model:generateContent"
        val body = JSONObject().put(
            "contents",
            JSONArray().put(JSONObject().put("parts", parts)),
        ).put(
            // Cap output + modest temperature: faster responses, less runaway over-generation.
            // The parser tolerates a truncated final item, so a hard cap is safe.
            "generationConfig",
            JSONObject().put("maxOutputTokens", 1536).put("temperature", 0.4),
        ).toString()

        val connection = (URL(endpoint).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            setRequestProperty("Content-Type", "application/json")
            setRequestProperty("x-goog-api-key", apiKey)
            connectTimeout = 30_000
            readTimeout = 60_000
            doOutput = true
        }

        return try {
            connection.outputStream.use { it.write(body.toByteArray()) }
            val code = connection.responseCode
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
            val response = stream?.bufferedReader()?.use(BufferedReader::readText).orEmpty()
            if (code !in 200..299) {
                error("Gemini request failed ($code): ${response.take(300)}")
            }
            parseText(response)
        } finally {
            connection.disconnect()
        }
    }

    override fun close() {
        ready = false
    }

    private fun parseText(response: String): String {
        val candidates = JSONObject(response).optJSONArray("candidates") ?: return ""
        val first = candidates.optJSONObject(0) ?: return ""
        val parts = first.optJSONObject("content")?.optJSONArray("parts") ?: return ""
        return buildString {
            for (i in 0 until parts.length()) {
                append(parts.optJSONObject(i)?.optString("text").orEmpty())
            }
        }.trim()
    }
}

/** [ModelSource] for remote backends (Gemini): there is no local model file to resolve. */
class RemoteModelSource : ModelSource {
    override suspend fun resolveModelPath(): String = "remote"
}
