package com.mykaraoke.app

/**
 * Metadata and asset paths for songs bundled with the app.
 *
 * Place each MP3/LRC pair in app/src/main/assets/songs/ using the
 * exact filenames listed below.
 */
data class SongItem(
    val title: String,
    val artist: String,
    val mp3Asset: String,
    val lrcAsset: String
)

object SongLibrary {
    val songs: List<SongItem> = listOf(
        SongItem(
            title = "သီချင်း ၁",
            artist = "Artist A",
            mp3Asset = "songs/song_01.mp3",
            lrcAsset = "songs/song_01.lrc"
        ),
        SongItem(
            title = "သီချင်း ၂",
            artist = "Artist B",
            mp3Asset = "songs/song_02.mp3",
            lrcAsset = "songs/song_02.lrc"
        ),
        SongItem(
            title = "သီချင်း ၃",
            artist = "Artist C",
            mp3Asset = "songs/song_03.mp3",
            lrcAsset = "songs/song_03.lrc"
        )
    )
}
