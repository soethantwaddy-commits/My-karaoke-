package com.mykaraoke.app

import android.content.pm.ActivityInfo
import android.os.Bundle
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    private lateinit var media: MediaController
    private var playerScreen: PlayerScreen? = null
    private var currentIndex = -1
    private var isPlayer = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        window.statusBarColor = ThemeHelper.Dark
        window.navigationBarColor = ThemeHelper.Dark
        media = MediaController(this)
        media.onPrepared = {
            media.play()
            playerScreen?.refreshPlay(media)
            playerScreen?.onPlaybackChanged(media.isPlaying())
        }
        media.onTick = { position, duration ->
            playerScreen?.updatePosition(position, duration)
            playerScreen?.refreshPlay(media)
        }
        media.onError = { message -> toast(message) }
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (isPlayer) showHome() else finish()
            }
        })
        showHome()
    }

    private fun showHome() {
        isPlayer = false
        playerScreen = null
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        window.decorView.systemUiVisibility = 0
        setContentView(HomeScreen(this).showHome(::playSong))
    }

    private fun playSong(index: Int) {
        if (index !in SongLibrary.songs.indices) return
        currentIndex = index
        isPlayer = true
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        val song = SongLibrary.songs[index]
        val screen = PlayerScreen(this).also { playerScreen = it }
        setContentView(screen.showPlayer(
            song, media,
            onBack = { showHome() },
            onPrevious = { playSong((currentIndex - 1 + SongLibrary.songs.size) % SongLibrary.songs.size) },
            onNext = { playSong((currentIndex + 1) % SongLibrary.songs.size) },
            onMusic = { showHome() }
        ))
        media.loadAsset(song.mp3Asset)
    }

    private fun toast(message: String) =
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()

    override fun onDestroy() {
        media.release()
        super.onDestroy()
    }
}
