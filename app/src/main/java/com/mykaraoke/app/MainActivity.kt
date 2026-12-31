package com.mykaraoke.app

import com.mykaraoke.app.ig.showInstagramKtv

import android.graphics.Color
import android.media.MediaPlayer
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.content.pm.ActivityInfo
import android.graphics.LinearGradient
import android.graphics.Shader
import android.view.Gravity
import android.view.View
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private val bg = Color.rgb(8, 15, 32)
    private val panel = Color.rgb(17, 29, 53)
    private val mint = Color.rgb(53, 213, 255)
    private val blue = Color.rgb(57, 139, 255)
    private val violet = Color.rgb(139, 92, 246)
    private val white = Color.rgb(232, 240, 255)
    private val muted = Color.rgb(145, 164, 195)

    private var player: MediaPlayer? = null
    private var songName = "No song selected"
    private var lyrics = mutableListOf<LyricLine>()
    private var editorLines = mutableListOf<LyricLine>()

    private lateinit var root: LinearLayout
    private lateinit var songTitle: TextView
    private lateinit var currentTime: TextView
    private lateinit var durationText: TextView
    private lateinit var seekBar: SeekBar
    private lateinit var playButton: Button
    private lateinit var lyricDisplay: TextView
    private lateinit var lyricInput: EditText
    private lateinit var editorStatus: TextView
    private lateinit var editorList: TextView

    private val handler = Handler(Looper.getMainLooper())
    private var userSeeking = false
    private var editorTicker: Handler? = null
    private var editorUpdate: Runnable? = null

    data class LyricLine(val timeMs: Long, val text: String)

    private val audioPicker =
        registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            uri?.let { openSong(it) }
        }

    private val lrcPicker =
        registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            uri?.let { loadLrc(it) }
        }

    private val savePicker =
        registerForActivityResult(ActivityResultContracts.CreateDocument("text/plain")) { uri ->
            uri?.let { saveLrc(it) }
        }

    private val ticker = object : Runnable {
        override fun run() {
            val p = player
            if (p != null) {
                if (!userSeeking) {
                    seekBar.progress = p.currentPosition
                    currentTime.text = formatTime(p.currentPosition.toLong())
                }
                updateCurrentLyric(p.currentPosition.toLong())
            }
            handler.postDelayed(this, 100)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg
        buildHome()
        handler.post(ticker)
    }

    private fun buildHome() {
        stopEditorTicker()
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(24), dp(20), dp(20))
            setBackgroundColor(bg)
        }

        val scroll = ScrollView(this)
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
        }

        content.addView(label("MyKaraoke", 30, mint, true))
        content.addView(label("OFFLINE KARAOKE PLAYER", 11, muted))
        content.addView(space(28))

        songTitle = label(songName, 18, white, true)
        content.addView(songTitle)
        content.addView(space(18))

        content.addView(button("♫  Open Karaoke Player") { showKaraokePlayer() })
        content.addView(space(10))
        content.addView(button("📱 Instagram Style") { showInstagramKtv() })
        content.addView(space(10))
        content.addView(button("＋  Choose MP3") {
            audioPicker.launch(arrayOf("audio/*"))
        })
        content.addView(space(24))

        val playerCard = card()
        playerCard.addView(label("NOW PLAYING", 11, mint, true))
        playerCard.addView(space(12))

        lyricDisplay = label("♪", 23, white, true).apply {
            gravity = Gravity.CENTER
        }
        playerCard.addView(lyricDisplay)
        playerCard.addView(space(20))

        seekBar = SeekBar(this).apply {
            max = 1
            progressTintList = android.content.res.ColorStateList.valueOf(mint)
            thumbTintList = android.content.res.ColorStateList.valueOf(mint)
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onStartTrackingTouch(s: SeekBar?) {
                    userSeeking = true
                }

                override fun onStopTrackingTouch(s: SeekBar?) {
                    player?.seekTo(s?.progress ?: 0)
                    userSeeking = false
                }

                override fun onProgressChanged(s: SeekBar?, progress: Int, fromUser: Boolean) {}
            })
        }
        playerCard.addView(seekBar)

        val timeRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        currentTime = label("00:00", 12, muted)
        durationText = label("00:00", 12, muted)
        timeRow.addView(currentTime, LinearLayout.LayoutParams(0, -2, 1f))
        timeRow.addView(durationText)
        playerCard.addView(timeRow)
        playerCard.addView(space(16))

        playButton = button("▶  Play") { togglePlayback() }
        playerCard.addView(playButton)
        content.addView(playerCard)
        content.addView(space(20))

        content.addView(button("♫  Load LRC Lyrics") {
            lrcPicker.launch(arrayOf("text/plain", "application/octet-stream"))
        })
        content.addView(space(10))

        content.addView(button("✏️  Create LRC") { showEditor() })
        content.addView(space(10))
        content.addView(button("⏻  Exit App") { confirmExit() })
        content.addView(space(18))
        content.addView(label(
            "Select an audio file and load or create synced lyrics.",
            12, muted
        ))

        scroll.addView(content)
        root.addView(scroll)
        setContentView(root)
    }


    private fun showKaraokePlayer() {
        if (player == null) {
            toast("Choose an MP3 first")
            audioPicker.launch(arrayOf("audio/*"))
            return
        }
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(24), dp(12), dp(24), dp(12))
            setBackgroundColor(bg)
        }
        val top = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL }
        top.addView(button("← Back") {
            requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            buildHome()
        }, LinearLayout.LayoutParams(dp(110), dp(46)))
        top.addView(label("  MYKARAOKE • LIVE LYRICS", 17, mint, true))
        root.addView(top)
        root.addView(label(songName, 13, muted))
        val lyricScroll = ScrollView(this)
        lyricDisplay = TextView(this).apply {
            text = "♪"; textSize = 34f; gravity = Gravity.CENTER
            setTextColor(white); setPadding(dp(20), dp(20), dp(20), dp(20))
        }
        lyricScroll.addView(lyricDisplay)
        root.addView(lyricScroll, LinearLayout.LayoutParams(-1, 0, 1f))
        seekBar = SeekBar(this).apply {
            max = player?.duration?.coerceAtLeast(1) ?: 1
            progressTintList = android.content.res.ColorStateList.valueOf(mint)
            thumbTintList = android.content.res.ColorStateList.valueOf(blue)
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onStartTrackingTouch(s: SeekBar?) { userSeeking = true }
                override fun onStopTrackingTouch(s: SeekBar?) {
                    player?.seekTo(s?.progress ?: 0); userSeeking = false
                }
                override fun onProgressChanged(s: SeekBar?, p: Int, fromUser: Boolean) {}
            })
        }
        root.addView(seekBar)
        val controls = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL }
        currentTime = label("00:00", 12, muted)
        durationText = label(formatTime(player?.duration?.toLong() ?: 0L), 12, muted)
        controls.addView(currentTime)
        controls.addView(button("▶ / Ⅱ") { togglePlayback() },
            LinearLayout.LayoutParams(0, dp(48), 1f))
        controls.addView(durationText)
        root.addView(controls)
        setContentView(root)
        updateCurrentLyric(player?.currentPosition?.toLong() ?: 0L)
    }

    private fun confirmExit() {
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Exit MyKaraoke?")
            .setMessage("Are you sure you want to close the app?")
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Exit") { _, _ -> finish() }
            .show()
    }

    override fun onBackPressed() {
        if (requestedOrientation == ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE) {
            requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            buildHome()
        } else confirmExit()
    }

    private fun openSong(uri: Uri) {
        try {
            player?.release()
            player = null
            val newPlayer = MediaPlayer.create(this, uri)
                ?: throw IllegalStateException("Cannot open audio file")

            player = newPlayer
            val displayName = uri.lastPathSegment
                ?.substringAfterLast('/')
                ?.substringAfterLast(':')
                ?.takeIf { it.isNotBlank() }
                ?: "Selected song"

            songName = displayName
            songTitle.text = songName
            newPlayer.setOnCompletionListener {
                playButton.text = "▶  Play"
                it.seekTo(0)
                seekBar.progress = 0
                currentTime.text = "00:00"
                updateCurrentLyric(0L)
            }

            seekBar.max = newPlayer.duration.coerceAtLeast(1)
            seekBar.progress = 0
            currentTime.text = "00:00"
            durationText.text = formatTime(newPlayer.duration.toLong())
            newPlayer.start()
            playButton.text = "Ⅱ  Pause"
        } catch (e: Exception) {
            toast("Unable to open this audio file")
        }
    }

    private fun togglePlayback() {
        val p = player
        if (p == null) {
            toast("Please choose an audio file first")
            return
        }
        try {
            if (p.isPlaying) {
                p.pause()
                playButton.text = "▶  Play"
            } else {
                p.start()
                playButton.text = "Ⅱ  Pause"
            }
        } catch (e: IllegalStateException) {
            toast("Playback is unavailable")
        }
    }

    private fun showEditor() {
        if (player == null) {
            toast("Choose an audio file before creating LRC")
            audioPicker.launch(arrayOf("audio/*"))
            return
        }

        editorLines = mutableListOf()
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(20), dp(18), dp(16))
            setBackgroundColor(bg)
        }

        root.addView(label("LRC EDITOR", 25, mint, true))
        root.addView(label(songName, 13, muted))
        root.addView(space(18))

        val timeRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val timeLabel = label("00:00.00", 25, white, true)
        timeRow.addView(timeLabel, LinearLayout.LayoutParams(0, -2, 1f))
        timeRow.addView(button("Ⅱ / ▶") { togglePlayback() })
        root.addView(timeRow)

        val localHandler = Handler(Looper.getMainLooper())
        val update = object : Runnable {
            override fun run() {
                val position = player?.currentPosition?.toLong() ?: 0L
                timeLabel.text = formatLrcTime(position)
                localHandler.postDelayed(this, 100)
            }
        }
        editorTicker = localHandler
        editorUpdate = update
        localHandler.post(update)

        root.addView(space(18))
        root.addView(label("LYRIC TEXT", 12, mint, true))

        lyricInput = EditText(this).apply {
            hint = "Type one lyric line here..."
            setHintTextColor(muted)
            setTextColor(white)
            textSize = 17f
            minLines = 2
            maxLines = 4
            gravity = Gravity.TOP
            setPadding(dp(14), dp(12), dp(14), dp(12))
            setBackgroundColor(panel)
        }
        root.addView(lyricInput, LinearLayout.LayoutParams(-1, dp(100)))
        root.addView(space(10))

        root.addView(button("＋  MARK CURRENT TIME") { markLyricTime() })
        root.addView(space(8))
        root.addView(button("↶  Delete Last Line") {
            if (editorLines.isNotEmpty()) {
                editorLines.removeAt(editorLines.lastIndex)
                refreshEditorList()
            }
        })
        root.addView(space(8))
        root.addView(button("Save .LRC File") {
            if (editorLines.isEmpty()) {
                toast("Add at least one lyric line")
            } else {
                val fileName = songName.substringBeforeLast(".")
                    .replace(Regex("[\\\\/:*?\"<>|]"), "_") + ".lrc"
                savePicker.launch(fileName)
            }
        })
        root.addView(space(12))

        editorStatus = label("0 lyric lines", 12, muted)
        root.addView(editorStatus)

        val listScroll = ScrollView(this)
        editorList = label("Your marked lyrics will appear here.", 14, white)
        editorList.setPadding(dp(12), dp(12), dp(12), dp(12))
        listScroll.addView(editorList)
        root.addView(listScroll, LinearLayout.LayoutParams(-1, 0, 1f))

        root.addView(button("←  Back to Player") { buildHome() })
        setContentView(root)
    }

    private fun stopEditorTicker() {
        val callback = editorUpdate
        val callbackHandler = editorTicker
        if (callback != null && callbackHandler != null) {
            callbackHandler.removeCallbacks(callback)
        }
        editorUpdate = null
        editorTicker = null
    }

    private fun markLyricTime() {
        val text = lyricInput.text.toString().trim()
        if (text.isEmpty()) {
            toast("Type a lyric line first")
            return
        }
        val position = player?.currentPosition?.toLong() ?: 0L
        editorLines.add(LyricLine(position, text))
        editorLines.sortBy { it.timeMs }
        lyricInput.text.clear()
        refreshEditorList()
    }

    private fun refreshEditorList() {
        editorStatus.text = "${editorLines.size} lyric lines"
        editorList.text = if (editorLines.isEmpty()) {
            "Your marked lyrics will appear here."
        } else {
            editorLines.joinToString("\n\n") {
                "[${formatLrcTime(it.timeMs)}]  ${it.text}"
            }
        }
    }

    private fun saveLrc(uri: Uri) {
        try {
            val content = editorLines.sortedBy { it.timeMs }.joinToString("\n") {
                "[${formatLrcTime(it.timeMs)}]${it.text}"
            }
            contentResolver.openOutputStream(uri)?.use {
                it.write(content.toByteArray(Charsets.UTF_8))
            } ?: throw IllegalStateException("Cannot write file")
            toast("LRC saved")
        } catch (e: Exception) {
            toast("Unable to save LRC")
        }
    }

    private fun loadLrc(uri: Uri) {
        try {
            val content = contentResolver.openInputStream(uri)
                ?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
                ?: throw IllegalStateException("Cannot read file")
            lyrics = parseLrc(content).toMutableList()
            updateCurrentLyric(player?.currentPosition?.toLong() ?: 0L)
            toast("Loaded ${lyrics.size} lyric lines")
        } catch (e: Exception) {
            toast("Unable to load LRC file")
        }
    }

    private fun parseLrc(content: String): List<LyricLine> {
        val result = mutableListOf<LyricLine>()
        val regex = Regex("""\[(\d{1,2}):(\d{2})(?:[.:](\d{1,3}))?](.*)""")
        content.lines().forEach { line ->
            val match = regex.find(line) ?: return@forEach
            val minutes = match.groupValues[1].toLongOrNull() ?: 0L
            val seconds = match.groupValues[2].toLongOrNull() ?: 0L
            val fraction = match.groupValues[3]
            val millis = when (fraction.length) {
                1 -> (fraction.toLongOrNull() ?: 0L) * 100
                2 -> (fraction.toLongOrNull() ?: 0L) * 10
                3 -> fraction.toLongOrNull() ?: 0L
                else -> 0L
            }
            result.add(LyricLine(
                minutes * 60000 + seconds * 1000 + millis,
                match.groupValues[4].trim()
            ))
        }
        return result.sortedBy { it.timeMs }
    }

    private fun updateCurrentLyric(position: Long) {
        if (!::lyricDisplay.isInitialized || lyrics.isEmpty()) return
        val line = lyrics.lastOrNull { it.timeMs <= position }?.text ?: "♪"
        lyricDisplay.text = line
        lyricDisplay.paint.shader = LinearGradient(0f, 0f,
            lyricDisplay.paint.measureText(line).coerceAtLeast(1f), 0f,
            intArrayOf(blue, mint, violet), null, Shader.TileMode.CLAMP)
    }

    private fun formatTime(ms: Long): String {
        val totalSeconds = ms.coerceAtLeast(0) / 1000
        return String.format(Locale.US, "%02d:%02d", totalSeconds / 60, totalSeconds % 60)
    }

    private fun formatLrcTime(ms: Long): String {
        val safeMs = ms.coerceAtLeast(0)
        val totalSeconds = safeMs / 1000
        val hundredths = (safeMs % 1000) / 10
        return String.format(
            Locale.US, "%02d:%02d.%02d",
            totalSeconds / 60, totalSeconds % 60, hundredths
        )
    }

    private fun card(): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(16), dp(18), dp(16), dp(18))
        setBackgroundColor(panel)
    }

    private fun label(
        value: String,
        size: Int,
        color: Int,
        bold: Boolean = false
    ): TextView = TextView(this).apply {
        text = value
        textSize = size.toFloat()
        setTextColor(color)
        if (bold) setTypeface(typeface, android.graphics.Typeface.BOLD)
    }

    private fun button(textValue: String, action: () -> Unit): Button =
        Button(this).apply {
            text = textValue
            textSize = 14f
            setTextColor(bg)
            setBackgroundColor(blue)
            isAllCaps = false
            setPadding(dp(12), dp(8), dp(12), dp(8))
            setOnClickListener { action() }
            layoutParams = LinearLayout.LayoutParams(-1, dp(50))
        }

    private fun space(height: Int): View = View(this).apply {
        layoutParams = LinearLayout.LayoutParams(1, dp(height))
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    private fun toast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    override fun onDestroy() {
        stopEditorTicker()
        handler.removeCallbacks(ticker)
        player?.release()
        player = null
        super.onDestroy()
    }
}
