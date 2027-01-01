package com.mykaraoke.app

data class LyricLine(val timeMs: Long, val text: String)

object LrcParser {
    private val timestamp = Regex("\\[(\\d{1,2}):(\\d{2})(?:\\.(\\d{1,3}))?]")

    fun parse(content: String): List<LyricLine> {
        val result = mutableListOf<LyricLine>()
        content.lineSequence().forEach { raw ->
            val matches = timestamp.findAll(raw).toList()
            if (matches.isEmpty()) return@forEach
            val lyric = raw.substring(matches.last().range.last + 1).trim()
            if (lyric.isEmpty()) return@forEach

            matches.forEach { match ->
                val minutes = match.groupValues[1].toLongOrNull() ?: 0L
                val seconds = match.groupValues[2].toLongOrNull() ?: 0L
                val fraction = match.groupValues[3]
                val millis = when (fraction.length) {
                    1 -> (fraction.toLongOrNull() ?: 0L) * 100L
                    2 -> (fraction.toLongOrNull() ?: 0L) * 10L
                    3 -> fraction.toLongOrNull() ?: 0L
                    else -> 0L
                }
                result += LyricLine(
                    (minutes * 60_000L) + (seconds * 1_000L) + millis,
                    lyric
                )
            }
        }
        return result.sortedBy { it.timeMs }
    }

    fun formatLine(timeMs: Long, text: String): String {
        val safeTime = timeMs.coerceAtLeast(0L)
        val minutes = safeTime / 60_000L
        val seconds = (safeTime % 60_000L) / 1_000L
        val hundredths = (safeTime % 1_000L) / 10L
        return "[%02d:%02d.%02d]%s".format(
            minutes, seconds, hundredths, text
        )
    }
}
