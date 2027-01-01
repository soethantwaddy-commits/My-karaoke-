package com.mykaraoke.app

data class SongItem(val title: String, val artist: String, val mp3Asset: String)

object SongLibrary {
    val songs = listOf(
        SongItem("သီချင်း ၁", "Artist A", "songs/song_01.mp3"),
        SongItem("သီချင်း ၂", "Artist B", "songs/song_02.mp3"),
        SongItem("သီချင်း ၃", "Artist C", "songs/song_03.mp3")
    )
}
