package com.mykaraoke.app

import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.SeekBar
import android.widget.TextView

class PlayerScreen(private val activity: MainActivity) {
    private val lyricViews = mutableListOf<TextView>()
    private var lyrics: List<LyricLine> = emptyList()
    private var activeIndex = -1
    private var seeking = false
    private lateinit var seekBar: SeekBar
    private lateinit var timeLabel: TextView
    private lateinit var playButton: android.widget.Button
    private lateinit var lyricScroll: ScrollView
    private var karaokeMode = false

    fun showPlayer(
        title: String,
        artist: String,
        lines: List<LyricLine>,
        media: MediaController,
        onBack: () -> Unit,
        onPrevious: () -> Unit,
        onNext: () -> Unit
    ): View {
        lyrics = lines
        lyricViews.clear()
        activeIndex = -1
        val root = ThemeHelper.root(activity)

        val heading = ThemeHelper.text(activity, title, 22f, ThemeHelper.Mint, true)
        root.addView(heading, ThemeHelper.params())
        root.addView(
            ThemeHelper.text(activity, artist, 14f, ThemeHelper.Gray),
            ThemeHelper.params()
        )

        lyricScroll = ScrollView(activity).apply {
            isFillViewport = true
            overScrollMode = View.OVER_SCROLL_NEVER
        }
        val lyricColumn = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(0, dp(20), 0, dp(20))
        }
        if (lines.isEmpty()) {
            lyricColumn.addView(
                ThemeHelper.text(activity, "Load an LRC file to see synced lyrics.",
                    16f, ThemeHelper.Gray)
            )
        } else {
            lines.forEach { line ->
                val view = ThemeHelper.text(
                    activity, line.text, 20f, ThemeHelper.Gray, true
                )
                view.setPadding(dp(8), dp(12), dp(8), dp(12))
                lyricViews.add(view)
                lyricColumn.addView(view, ThemeHelper.params())
            }
        }
        lyricScroll.addView(lyricColumn, ScrollView.LayoutParams(
            ScrollView.LayoutParams.MATCH_PARENT,
            ScrollView.LayoutParams.WRAP_CONTENT
        ))
        root.addView(lyricScroll, ThemeHelper.params(
            LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
        ))

        timeLabel = ThemeHelper.text(activity, "00:00 / 00:00", 12f)
        root.addView(timeLabel, ThemeHelper.params())
        seekBar = SeekBar(activity)
        root.addView(seekBar, ThemeHelper.params())
        seekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(bar: SeekBar?, value: Int, fromUser: Boolean) {}
            override fun onStartTrackingTouch(bar: SeekBar?) { seeking = true }
            override fun onStopTrackingTouch(bar: SeekBar?) {
                media.seekTo(bar?.progress ?: 0)
                seeking = false
            }
        })

        val controls = LinearLayout(activity).apply {
            gravity = Gravity.CENTER
            orientation = LinearLayout.HORIZONTAL
        }
        controls.addView(ThemeHelper.negativeBtn(activity, "Prev") { onPrevious() })
        playButton = ThemeHelper.btn(activity, "Play") {
            if (media.isPlaying()) media.pause() else media.play()
            refreshPlay(media)
        }
        controls.addView(playButton)
        controls.addView(ThemeHelper.negativeBtn(activity, "Next") { onNext() })
        root.addView(controls, ThemeHelper.params())

        val bottom = LinearLayout(activity).apply {
            gravity = Gravity.CENTER
            orientation = LinearLayout.HORIZONTAL
        }
        val modeButton = ThemeHelper.negativeBtn(activity, "Original") {
            karaokeMode = !karaokeMode
            it as android.widget.Button
            it.text = if (karaokeMode) "Karaoke" else "Original"
        }
        bottom.addView(modeButton)
        bottom.addView(ThemeHelper.negativeBtn(activity, "Back") { onBack() })
        root.addView(bottom, ThemeHelper.params())
        updatePosition(media.currentPosition(), media.duration())
        return root
    }

    fun updatePosition(positionMs: Int, durationMs: Int) {
        if (!::seekBar.isInitialized) return
        if (!seeking) {
            seekBar.max = durationMs.coerceAtLeast(0)
            seekBar.progress = positionMs.coerceIn(0, seekBar.max.coerceAtLeast(0))
        }
        timeLabel.text = "${formatTime(positionMs)} / ${formatTime(durationMs)}"
        val next = lyrics.indexOfLast { it.timeMs <= positionMs.toLong() }
        if (next != activeIndex) {
            if (activeIndex in lyricViews.indices) {
                lyricViews[activeIndex].setTextColor(ThemeHelper.Gray)
            }
            activeIndex = next
            if (activeIndex in lyricViews.indices) {
                val current = lyricViews[activeIndex]
                current.setTextColor(ThemeHelper.Highlight)
                lyricScroll.post {
                    lyricScroll.smoothScrollTo(0,
                        (current.top - lyricScroll.height / 2).coerceAtLeast(0))
                }
            }
        }
    }

    fun refreshPlay(media: MediaController) {
        if (::playButton.isInitialized) {
            playButton.text = if (media.isPlaying()) "Pause" else "Play"
        }
    }

    private fun formatTime(ms: Int): String =
        "%02d:%02d".format(ms.coerceAtLeast(0) / 60_000,
            (ms.coerceAtLeast(0) / 1_000) % 60)

    private fun dp(value: Int): Int =
        ThemeHelper.dp(activity, value.toFloat())
}
