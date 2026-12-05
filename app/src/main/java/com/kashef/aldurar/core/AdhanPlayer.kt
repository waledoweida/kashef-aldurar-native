package com.kashef.aldurar.core

import android.content.Context
import android.media.MediaPlayer
import android.util.Base64
import java.io.File

/**
 * Plays the bundled adhan. The audio ships as base64 text parts in assets so the
 * repository stays text-only; it is decoded once into the app's files directory.
 */
object AdhanPlayer {
    private var player: MediaPlayer? = null

    fun play(context: Context) {
        stop()
        val file = runCatching { audioFile(context) }.getOrNull() ?: return
        val mp = MediaPlayer()
        runCatching {
            mp.setDataSource(file.absolutePath)
            mp.setOnCompletionListener { stop() }
            mp.prepare()
            mp.start()
        }.onFailure { mp.release() }
        player = mp
    }

    fun stop() {
        player?.let { mp ->
            runCatching { if (mp.isPlaying) mp.stop() }
            runCatching { mp.release() }
        }
        player = null
    }

    fun isPlaying(): Boolean = player?.isPlaying == true

    private fun audioFile(context: Context): File {
        val out = File(context.filesDir, "adhan.mp3")
        if (out.exists() && out.length() > 10_000L) return out
        val names = context.assets.list("adhan")?.toList()?.sorted() ?: emptyList()
        val sb = StringBuilder()
        for (name in names) {
            context.assets.open("adhan/$name").bufferedReader(Charsets.UTF_8).use { sb.append(it.readText()) }
        }
        val raw = sb.toString()
        val marker = raw.indexOf("base64,")
        val payload = if (marker >= 0) raw.substring(marker + 7) else raw
        val bytes = Base64.decode(payload, Base64.DEFAULT)
        out.writeBytes(bytes)
        return out
    }
}
