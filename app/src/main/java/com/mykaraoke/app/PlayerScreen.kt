package com.mykaraoke.app

import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.PopupMenu
import android.widget.SeekBar
import android.widget.TextView

class PlayerScreen(private val activity: MainActivity) {
    private val handler = Handler(Looper.getMainLooper())
    private lateinit var root: FrameLayout
    private lateinit var overlay: LinearLayout
    private lateinit var seek: SeekBar
    private lateinit var elapsed: TextView
    private lateinit var total: TextView
    private lateinit var playButton: TextView
    private lateinit var lockHint: TextView
    private lateinit var modeButton: TextView
    private var seeking = false
    private var locked = false
    private var karaoke = false
    private var speed = 1f
    private var controlsVisible = true
    private var media: MediaController? = null
    private val hideTask = Runnable { setControlsVisible(false) }

    fun showPlayer(song: SongItem, controller: MediaController,
                   onBack: () -> Unit, onPrevious: () -> Unit, onNext: () -> Unit,
                   onMusic: () -> Unit): View {
        media = controller
        root = FrameLayout(activity).apply { setBackgroundColor(Color.BLACK) }
        val center = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            background = GradientDrawable(GradientDrawable.Orientation.TL_BR,
                intArrayOf(Color.rgb(24, 28, 32), Color.BLACK, Color.rgb(10, 15, 18)))
        }
        center.addView(TextView(activity).apply {
            text = "♫"; textSize = 92f; setTextColor(ThemeHelper.Mint); gravity = Gravity.CENTER
        }, LinearLayout.LayoutParams(-1, 0, 1f))
        center.addView(ThemeHelper.text(activity, song.title, 23f, ThemeHelper.White, true).apply {
            gravity = Gravity.CENTER
        })
        center.addView(ThemeHelper.text(activity, song.artist, 15f, ThemeHelper.Gray).apply {
            gravity = Gravity.CENTER
            setPadding(0, dp(8), 0, dp(22))
        })
        val toolbar = LinearLayout(activity).apply {
            orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER
            setPadding(dp(8), dp(8), dp(8), dp(8))
        }
        toolbar.addView(tool("1X") {
            speed = if (speed >= 1.5f) 1f else speed + 0.25f
            controller.setSpeed(speed); it.text = "${speed}X"; reveal()
        })
        toolbar.addView(tool("▣") { toast("Screenshot is unavailable in this audio-only player.") })
        toolbar.addView(tool("♫") { toast("Audio output is managed by Android.") })
        toolbar.addView(tool("↻") {
            activity.requestedOrientation =
                if (activity.requestedOrientation == android.content.pm.ActivityInfo.SCREEN_ORIENTATION_REVERSE_LANDSCAPE)
                    android.content.pm.ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
                else android.content.pm.ActivityInfo.SCREEN_ORIENTATION_REVERSE_LANDSCAPE
            reveal()
        })
        modeButton = tool("Original") {
            karaoke = !karaoke
            controller.setKaraokeMode(karaoke)
            modeButton.text = if (karaoke) "Karaoke" else "Original"
            reveal()
        }
        toolbar.addView(modeButton)
        center.addView(toolbar)
        root.addView(center, FrameLayout.LayoutParams(-1, -1))

        overlay = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14), dp(8), dp(14), dp(12))
            setBackgroundColor(0x99000000.toInt())
        }
        val top = LinearLayout(activity).apply {
            orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL
        }
        top.addView(tool("←") { onBack() })
        top.addView(ThemeHelper.text(activity, song.title, 16f, ThemeHelper.White, true).apply {
            maxLines = 1
            ellipsize = android.text.TextUtils.TruncateAt.END
            setPadding(dp(8), 0, dp(4), 0)
        }, LinearLayout.LayoutParams(0, dp(46), 1f))
        top.addView(tool("Cast") { toast("Casting is not configured for this audio player.") })
        top.addView(tool("♫") { onMusic() })
        top.addView(tool("EQ") {
            karaoke = !karaoke
            controller.setKaraokeMode(karaoke)
            modeButton.text = if (karaoke) "Karaoke" else "Original"
            reveal()
        })
        top.addView(tool("HW+") { toast("Hardware decoder controls are not available for audio playback.") })
        top.addView(tool("⋮") { showMore(it, controller) })
        overlay.addView(top)
        overlay.addView(View(activity), LinearLayout.LayoutParams(-1, 0, 1f))

        val times = LinearLayout(activity).apply {
            orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL
        }
        elapsed = ThemeHelper.text(activity, "00:00", 12f, ThemeHelper.White)
        total = ThemeHelper.text(activity, "00:00", 12f, ThemeHelper.White)
        times.addView(elapsed)
        seek = SeekBar(activity)
        times.addView(seek, LinearLayout.LayoutParams(0, dp(36), 1f))
        times.addView(total)
        seek.progressTintList = android.content.res.ColorStateList.valueOf(ThemeHelper.Mint)
        seek.thumbTintList = android.content.res.ColorStateList.valueOf(ThemeHelper.Mint)
        seek.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(bar: SeekBar?, progress: Int, fromUser: Boolean) {
                if (fromUser) elapsed.text = format(progress)
            }
            override fun onStartTrackingTouch(bar: SeekBar?) { seeking = true; reveal() }
            override fun onStopTrackingTouch(bar: SeekBar?) {
                controller.seekTo(bar?.progress ?: 0); seeking = false; reveal()
            }
        })
        overlay.addView(times)

        val controls = LinearLayout(activity).apply {
            orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER
            setPadding(0, dp(8), 0, 0)
        }
        controls.addView(tool("🔒") { locked = !locked; if (locked) setControlsVisible(false) else reveal() })
        controls.addView(tool("⏮") { onPrevious(); reveal() })
        playButton = tool("▶") {
            if (controller.isPlaying()) controller.pause() else controller.play()
            refreshPlay(controller)
            onPlaybackChanged(controller.isPlaying())
            reveal()
        }.apply { textSize = 27f }
        controls.addView(playButton)
        controls.addView(tool("⏭") { onNext(); reveal() })
        controls.addView(tool("⛶") { toggleFullscreen(); reveal() })
        overlay.addView(controls)
        root.addView(overlay, FrameLayout.LayoutParams(-1, -2, Gravity.TOP or Gravity.BOTTOM))

        lockHint = ThemeHelper.text(activity, "🔒  Touch to unlock", 14f, ThemeHelper.White, true).apply {
            gravity = Gravity.CENTER; visibility = View.GONE
            setOnClickListener { locked = false; reveal() }
        }
        root.addView(lockHint, FrameLayout.LayoutParams(-1, dp(54), Gravity.BOTTOM))
        root.setOnClickListener {
            if (locked) { locked = false; reveal() }
            else if (!controlsVisible) reveal() else scheduleHide()
        }
        reveal()
        return root
    }

    fun updatePosition(position: Int, duration: Int) {
        if (!::seek.isInitialized) return
        if (!seeking) {
            seek.max = duration.coerceAtLeast(0)
            seek.progress = position.coerceIn(0, seek.max)
        }
        elapsed.text = format(position)
        total.text = format(duration)
    }

    fun refreshPlay(controller: MediaController) {
        if (::playButton.isInitialized) playButton.text = if (controller.isPlaying()) "Ⅱ" else "▶"
    }

    fun onPlaybackChanged(playing: Boolean) {
        if (playing) scheduleHide() else reveal()
    }

    private fun tool(label: String, action: (TextView) -> Unit): TextView =
        TextView(activity).apply {
            text = label; textSize = 14f; setTextColor(ThemeHelper.White)
            gravity = Gravity.CENTER
            setPadding(dp(9), dp(10), dp(9), dp(10))
            setOnClickListener { action(this) }
        }

    private fun showMore(anchor: View, controller: MediaController) {
        PopupMenu(activity, anchor).apply {
            menu.add("Playback speed").setOnMenuItemClickListener {
                speed = if (speed >= 1.5f) 1f else speed + 0.25f
                controller.setSpeed(speed); reveal(); true
            }
            menu.add(if (karaoke) "Switch to Original" else "Switch to Karaoke").setOnMenuItemClickListener {
                karaoke = !karaoke; controller.setKaraokeMode(karaoke)
                modeButton.text = if (karaoke) "Karaoke" else "Original"
                reveal(); true
            }
            menu.add("Close player").setOnMenuItemClickListener {
                activity.onBackPressedDispatcher.onBackPressed(); true
            }
            show()
        }
    }

    private fun toggleFullscreen() {
        val decor = activity.window.decorView
        val flags = View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or View.SYSTEM_UI_FLAG_FULLSCREEN or
            View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or
            View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
        decor.systemUiVisibility = if (decor.systemUiVisibility and View.SYSTEM_UI_FLAG_FULLSCREEN != 0) 0 else flags
    }

    private fun setControlsVisible(visible: Boolean) {
        controlsVisible = visible
        if (::overlay.isInitialized) overlay.visibility = if (visible && !locked) View.VISIBLE else View.GONE
        if (::lockHint.isInitialized) lockHint.visibility = if (locked) View.VISIBLE else View.GONE
    }

    private fun reveal() {
        if (locked) return
        setControlsVisible(true)
        scheduleHide()
    }

    private fun scheduleHide() {
        handler.removeCallbacks(hideTask)
        if (!locked && media?.isPlaying() == true) handler.postDelayed(hideTask, 3000L)
    }

    private fun format(ms: Int): String =
        "%02d:%02d".format(ms.coerceAtLeast(0) / 60000, (ms.coerceAtLeast(0) / 1000) % 60)

    private fun toast(message: String) =
        android.widget.Toast.makeText(activity, message, android.widget.Toast.LENGTH_SHORT).show()

    private fun dp(value: Int) = ThemeHelper.dp(activity, value.toFloat())
}
