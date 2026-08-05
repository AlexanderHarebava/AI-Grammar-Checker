package com.example.aigrammarchecker.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

class GeminiClient(
    private val apiKey: String,
    private val model: String = DEFAULT_MODEL
) {

    suspend fun correct(text: String): String = withContext(Dispatchers.IO) {
        val url = URL("$BASE_URL/$model:generateContent?key=$apiKey")
        val conn = url.openConnection() as HttpURLConnection
        try {
            conn.requestMethod = "POST"
            conn.setRequestProperty("Content-Type", "application/json")
            conn.doOutput = true
            conn.connectTimeout = 15_000
            conn.readTimeout = 30_000

            conn.outputStream.use { it.write(buildRequest(text).toString().toByteArray()) }

            val code = conn.responseCode
            val body = (if (code in 200..299) conn.inputStream else conn.errorStream)
                .bufferedReader().use { it.readText() }

            if (code !in 200..299) throw RuntimeException(extractError(body))
            parseAnswer(body)
        } finally {
            conn.disconnect()
        }
    }

    private fun buildRequest(text: String) = JSONObject().apply {
        put("systemInstruction", JSONObject().apply {
            put("parts", JSONArray().put(JSONObject().put("text", SYSTEM_PROMPT)))
        })
        put("contents", JSONArray().put(JSONObject().apply {
            put("role", "user")
            put("parts", JSONArray().put(JSONObject().put("text", text)))
        }))
        put("generationConfig", JSONObject().apply {
            put("temperature", 0.2)
        })
    }

    private fun parseAnswer(body: String): String {
        val root = JSONObject(body)
        val parts = root.getJSONArray("candidates")
            .getJSONObject(0).getJSONObject("content").getJSONArray("parts")
        val sb = StringBuilder()
        for (i in 0 until parts.length()) {
            val p = parts.getJSONObject(i)
            if (p.has("text")) sb.append(p.getString("text"))
        }
        return sb.toString().trim()
    }

    private fun extractError(body: String): String = runCatching {
        JSONObject(body).getJSONObject("error").getString("message")
    }.getOrDefault("HTTP error")

    companion object {

        const val DEFAULT_MODEL = "gemini-3.6-flash"
        private const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models"
        private const val SYSTEM_PROMPT = """Ты — профессиональный корректор. Исправь орфографию, грамматику и пунктуацию в тексте пользователя.
Правила:
1. Сохраняй смысл, стиль, тон и обращение («ты»/«вы»).
2. Сохраняй форматирование: переносы строк, списки, эмодзи.
3. Не добавляй пояснений, комментариев и разметки.
4. Верни только исправленный текст.
5. Отвечай на языке пользователя, который прислал текст
"""

    }
}