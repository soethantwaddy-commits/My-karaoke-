# MyKaraoke

An offline Android karaoke player with LRC lyric loading and editing.

## Project

- Package: `com.mykaraoke.app`
- Language: Kotlin
- UI: Native Android Views
- Minimum Android: API 26
- Target Android: API 32
- Compile SDK: 35
- JDK: 17

## Features

- Open audio files using Android's system document picker
- Play, pause, and seek audio
- Load timestamped LRC lyric files
- Display lyrics synchronized to playback
- Create and save UTF-8 LRC files

## Build

Open the project in Android Studio and run the `assembleDebug` Gradle task.

GitHub Actions also builds a debug APK on pushes and manual workflow runs. Download the APK from the workflow run's Artifacts section.
