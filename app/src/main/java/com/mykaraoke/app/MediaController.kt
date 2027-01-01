package com.mykaraoke.app

import android.content.Context
import android.media.MediaPlayer
import android.net.Uri
import android.os.Handler
import android.os.Looper

class MediaController(context: Context) {
    private val appContext = context.applicationContext
    private val handler = Handler(Looper.getMainLooper())
    private var player: MediaPlayer? = null
    private var prepared = false

    var onTick: ((positionMs: Int, durationMs: Int) -> Unit)? = null
    var onPrepared: (() -> Unit)? = null
    var onError: ((String) -> Unit)? = null

    private val ticker = object : Runnable {
        override fun run() {
            val current = player
            if (current != null && prepared) {
                val position = runCatching { current.currentPosition }.getOrDefault(0)
                val length = runCatching { current.duration }.getOrDefault(0)
                onTick?.invoke(position, length)
                handler.postDelayed(this, 100L)
            }
        }
    }

    fun load(uri: Uri) {
        release()
        val next = MediaPlayer()
        player = next
        prepared = false
        try {
            next.setDataSource(appContext, uri)
            next.setOnPreparedListener {
                prepared = true
                onPrepared?.invoke()
                emitTick()
            }
            next.setOnCompletionListener { emitTick() }
            next.setOnErrorListener { _, what, extra ->
                prepared = false
                onError?.invoke("MediaPlayer error ($what, $extra)")
                true
            }
            next.prepareAsync()
        } catch (error: Exception) {
            release()
            onError?.invoke(error.message ?: "Unable to load audio")
        }
    }

    fun play() {
        val current = player ?: return
        if (!prepared) return
        runCatching { if (!current.isPlaying) current.start() }
            .onFailure { onError?.invoke(it.message ?: "Playback failed") }
        startTicker()
    }

    fun pause() {
        val current = player ?: return
        if (prepared) runCatching { if (current.isPlaying) current.pause() }
        emitTick()
    }

    fun stop() {
        handler.removeCallbacks(ticker)
        val current = player ?: return
        if (prepared) runCatching { current.stop() }
        prepared = false
    }

    fun isPlaying(): Boolean =
        runCatching { prepared && (player?.isPlaying == true) }.getOrDefault(false)

    fun currentPosition(): Int =
        if (prepared) runCatching { player?.currentPosition ?: 0 }.getOrDefault(0) else 0

    fun duration(): Int =
        if (prepared) runCatching { player?.duration ?: 0 }.getOrDefault(0) else 0

    fun seekTo(ms: Int) {
        if (prepared) runCatching {
            player?.seekTo(ms.coerceIn(0, duration()))
            emitTick()
        }
    }

    fun release() {
        handler.removeCallbacks(ticker)
        player?.let { old ->
            runCatching {
                old.reset()
                old.release()
            }
        }
        player = null
        prepared = false
    }

    private fun startTicker() {
        handler.removeCallbacks(ticker)
        handler.post(ticker)
    }

    private fun emitTick() {
        onTick?.invoke(currentPosition(), duration())
    }
}
