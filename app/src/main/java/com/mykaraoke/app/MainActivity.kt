package com.mykaraoke.app

import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    private lateinit var media: MediaController
    private var playerScreen: PlayerScreen? = null
    private var editorScreen: LrcEditor? = null
    private var audioUri: Uri? = null
    private var songTitle = "No song selected"
    private var artist = "Unknown artist"
    private var lyrics: List<LyricLine> = emptyList()
    private var editorText = ""
    private var screen = "home"

    private val mp3Picker = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri ?: return@registerForActivityResult
        contentResolver.takePersistableUriPermission(
            uri, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
        )
        audioUri = uri
        songTitle = uri.lastPathSegment?.substringAfterLast('/')?.substringBeforeLast(':')
            ?.substringAfterLast('/') ?: "Selected song"
        artist = "Local audio"
        media.load(uri)
        Toast.makeText(this, "Loading audio…", Toast.LENGTH_SHORT).show()
    }

    private val lrcPicker = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri ?: return@registerForActivityResult
        runCatching {
            contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                .orEmpty()
        }.onSuccess {
            lyrics = LrcParser.parse(it)
            Toast.makeText(this, "Loaded ${lyrics.size} lyric lines",
                Toast.LENGTH_SHORT).show()
            if (screen == "player") showPlayer()
        }.onFailure {
            toast("Unable to read LRC file")
        }
    }

    private val saveLrcPicker = registerForActivityResult(
        ActivityResultContracts.CreateDocument("text/plain")
    ) { uri ->
        uri ?: return@registerForActivityResult
        runCatching {
            contentResolver.openOutputStream(uri)?.bufferedWriter()?.use {
                it.write(editorText)
            } ?: error("Cannot open destination")
        }.onSuccess { toast("LRC saved") }
            .onFailure { toast("Unable to save LRC") }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = ThemeHelper.Dark
        window.navigationBarColor = ThemeHelper.Dark
        media = MediaController(this)
        media.onPrepared = { showPlayer() }
        media.onError = { toast(it) }
        media.onTick = { position, duration ->
            playerScreen?.updatePosition(position, duration)
            playerScreen?.refreshPlay(media)
            editorScreen?.updateTime(position)
        }
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() = goBack()
        })
        showWelcome()
    }

    private fun showWelcome() = showHome()

    private fun showHome() {
        screen = "home"
        playerScreen = null
        editorScreen = null
        val home = HomeScreen(this)
        setContentView(home.showHome(
            onChooseMp3 = { mp3Picker.launch(arrayOf("audio/*")) },
            onLoadLrc = { lrcPicker.launch(arrayOf("text/*", "application/x-subrip")) },
            onCreateLrc = { showEditor() },
            onKtvMode = {
                if (audioUri == null) toast("Choose an MP3 first") else showPlayer()
            }
        ))
    }

    private fun showPlayer() {
        screen = "player"
        editorScreen = null
        val view = PlayerScreen(this).also { playerScreen = it }
        setContentView(view.showPlayer(
            songTitle, artist, lyrics, media,
            onBack = { showHome() },
            onPrevious = { media.seekTo(0) },
            onNext = { media.seekTo(0) }
        ))
    }

    private fun showEditor() {
        screen = "editor"
        playerScreen = null
        val editor = LrcEditor(this).also { editorScreen = it }
        setContentView(editor.showLrcEditor(
            currentPosition = { media.currentPosition() },
            onSave = {
                editorText = it
                saveLrcPicker.launch(
                    songTitle.substringBeforeLast('.', songTitle) + ".lrc"
                )
            },
            onBack = { showHome() }
        ))
    }

    private fun goBack() {
        when (screen) {
            "player", "editor" -> showHome()
            else -> finish()
        }
    }

    private fun toast(message: String) =
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()

    override fun onDestroy() {
        media.release()
        super.onDestroy()
    }
}
