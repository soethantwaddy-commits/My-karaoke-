package com.mykaraoke.app

import android.content.Context
import android.media.MediaPlayer
import android.media.audiofx.Equalizer
import android.os.Handler
import android.os.Looper

class MediaController(context: Context) {
    private val appContext = context.applicationContext
    private val handler = Handler(Looper.getMainLooper())
    private var player: MediaPlayer? = null
    private var prepared = false
    private var equalizer: Equalizer? = null
    private var karaokeEnabled = false

    var onTick: ((Int, Int) -> Unit)? = null
    var onPrepared: (() -> Unit)? = null
    var onError: ((String) -> Unit)? = null

    private val ticker = object : Runnable {
        override fun run() {
            val current = player
            if (current != null && prepared) {
                onTick?.invoke(runCatching { current.currentPosition }.getOrDefault(0),
                    runCatching { current.duration }.getOrDefault(0))
                handler.postDelayed(this, 200L)
            }
        }
    }

    fun loadAsset(assetPath: String) {
        release()
        val next = MediaPlayer()
        player = next
        prepared = false
        try {
            val afd = appContext.assets.openFd(assetPath)
            afd.use { next.setDataSource(it.fileDescriptor, it.startOffset, it.length) }
            next.setOnPreparedListener {
                prepared = true
                attachEqualizer(next.audioSessionId)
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
            onError?.invoke("Cannot load $assetPath. Add the MP3 to app/src/main/assets/$assetPath.")
        }
    }

    private fun attachEqualizer(sessionId: Int) {
        runCatching {
            equalizer?.release()
            equalizer = Equalizer(0, sessionId).apply { enabled = true }
            applyKaraoke()
        }.onFailure { onError?.invoke("Equalizer is not available on this device.") }
    }

    private fun applyKaraoke() {
        val eq = equalizer ?: return
        runCatching {
            val range = eq.bandLevelRange
            val cut = (-500).coerceIn(range[0].toInt(), range[1].toInt()).toShort()
            for (band in 0 until eq.numberOfBands.toInt()) {
                val centerHz = eq.getCenterFreq(band.toShort()) / 1000
                eq.setBandLevel(band.toShort(), if (karaokeEnabled && centerHz in 900..4500) cut else 0)
            }
            eq.enabled = true
        }
    }

    fun setKaraokeMode(enabled: Boolean) {
        karaokeEnabled = enabled
        applyKaraoke()
    }

    fun setSpeed(speed: Float) {
        runCatching { player?.let { it.playbackParams = it.playbackParams.setSpeed(speed) } }
            .onFailure { onError?.invoke("Playback speed is not supported.") }
    }

    fun play() {
        val current = player ?: return
        if (!prepared) return
        runCatching { if (!current.isPlaying) current.start() }
            .onFailure { onError?.invoke(it.message ?: "Playback failed") }
        handler.removeCallbacks(ticker)
        handler.post(ticker)
    }

    fun pause() {
        val current = player ?: return
        if (prepared) runCatching { if (current.isPlaying) current.pause() }
        emitTick()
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
        runCatching { equalizer?.release() }
        equalizer = null
        player?.let { old -> runCatching { old.reset(); old.release() } }
        player = null
        prepared = false
    }

    private fun emitTick() = onTick?.invoke(currentPosition(), duration())
}
