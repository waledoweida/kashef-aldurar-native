package com.kashef.aldurar.core

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/**
 * Remote lock client. The panel writes one small JSON document:
 * {"closed":true,"image":"https://...","message":"...","updatedAt":0}
 * While the URL below is empty the lock stays disabled and the app works offline.
 */
object RemoteConfig {
    const val CONFIG_URL = ""

    var closed by mutableStateOf(false)
        private set
    var imageUrl by mutableStateOf("")
        private set
    var message by mutableStateOf("")
        private set
    var lastChecked by mutableStateOf(0L)
        private set

    private const val PREFS = "kashef_remote"

    fun loadCache(context: Context) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        closed = prefs.getBoolean("closed", false)
        imageUrl = prefs.getString("image", "") ?: ""
        message = prefs.getString("message", "") ?: ""
    }

    /** Returns true when the lock state changed. Network failures keep the cached state. */
    fun refresh(context: Context): Boolean {
        if (CONFIG_URL.isBlank()) return false
        val before = closed
        val body = runCatching { fetch(CONFIG_URL) }.getOrNull() ?: return false
        val json = runCatching { JSONObject(body) }.getOrNull() ?: return false
        closed = json.optBoolean("closed", false)
        imageUrl = json.optString("image", "")
        message = json.optString("message", "")
        lastChecked = System.currentTimeMillis()
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putBoolean("closed", closed)
            .putString("image", imageUrl)
            .putString("message", message)
            .apply()
        return before != closed
    }

    private fun fetch(url: String): String {
        val connection = URL(url).openConnection() as HttpURLConnection
        connection.connectTimeout = 8000
        connection.readTimeout = 8000
        connection.requestMethod = "GET"
        return try {
            connection.inputStream.bufferedReader().use { it.readText() }
        } finally {
            connection.disconnect()
        }
    }
}
