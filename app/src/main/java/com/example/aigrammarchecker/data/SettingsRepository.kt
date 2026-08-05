package com.example.aigrammarchecker.data

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import org.json.JSONArray
import org.json.JSONObject

data class CheckRecord(
    val original: String,
    val corrected: String,
    val timestamp: Long
)

class SettingsRepository(context: Context) {

    private val prefs: SharedPreferences = runCatching {
        val masterKey = MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()
        EncryptedSharedPreferences.create(
            context,
            "aigc_secure_prefs",
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    }.getOrElse {

        context.getSharedPreferences("aigc_prefs", Context.MODE_PRIVATE)
    }

    var apiKey: String
        get() = prefs.getString(KEY_API, "").orEmpty()
        set(value) = prefs.edit().putString(KEY_API, value.trim()).apply()

    fun loadHistory(): List<CheckRecord> {
        val raw = prefs.getString(KEY_HISTORY, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            List(arr.length()) { i ->
                val o = arr.getJSONObject(i)
                CheckRecord(o.getString("o"), o.getString("c"), o.getLong("t"))
            }
        }.getOrDefault(emptyList())
    }

    fun addHistory(original: String, corrected: String) {
        val arr = JSONArray()
        arr.put(JSONObject().apply {
            put("o", original.take(500))
            put("c", corrected.take(500))
            put("t", System.currentTimeMillis())
        })
        loadHistory().take(MAX_HISTORY - 1).forEach { r ->
            arr.put(JSONObject().apply {
                put("o", r.original); put("c", r.corrected); put("t", r.timestamp)
            })
        }
        prefs.edit().putString(KEY_HISTORY, arr.toString()).apply()
    }

    fun clearHistory() = prefs.edit().remove(KEY_HISTORY).apply()

    private companion object {
        const val KEY_API = "api_key"
        const val KEY_HISTORY = "history"
        const val MAX_HISTORY = 12
    }
}