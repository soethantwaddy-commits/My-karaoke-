package com.mykaraoke.app

import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class HomeScreen(private val activity: MainActivity) {
    fun showHome(onSongSelected: (Int) -> Unit): View {
        val root = ThemeHelper.root(activity)
        root.setPadding(dp(22), dp(30), dp(22), dp(18))
        root.addView(ThemeHelper.text(activity, "MyKaraoke", 30f, ThemeHelper.Mint, true),
            ThemeHelper.params(-1, dp(52)))
        root.addView(ThemeHelper.text(activity, "Your music. Your voice. Your moment.", 14f, ThemeHelper.Gray),
            ThemeHelper.params(-1, dp(32)))
        root.addView(ThemeHelper.text(activity, "YOUR SONGS", 12f, ThemeHelper.Gray, true).apply {
            setPadding(0, dp(26), 0, dp(14))
        })
        val scroll = ScrollView(activity).apply { overScrollMode = View.OVER_SCROLL_NEVER }
        val list = LinearLayout(activity).apply { orientation = LinearLayout.VERTICAL }
        SongLibrary.songs.forEachIndexed { index, song ->
            val card = LinearLayout(activity).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(dp(16), dp(12), dp(16), dp(12))
                background = GradientDrawable().apply {
                    cornerRadius = dp(16).toFloat()
                    setColor(ThemeHelper.Panel)
                }
                isClickable = true
                isFocusable = true
                setOnClickListener { onSongSelected(index) }
            }
            card.addView(TextView(activity).apply {
                text = "🎵"; textSize = 26f; gravity = Gravity.CENTER
            }, LinearLayout.LayoutParams(dp(54), dp(54)))
            val info = LinearLayout(activity).apply { orientation = LinearLayout.VERTICAL }
            info.addView(ThemeHelper.text(activity, song.title, 17f, ThemeHelper.White, true))
            info.addView(ThemeHelper.text(activity, song.artist, 13f, ThemeHelper.Gray))
            card.addView(info, ThemeHelper.params(0, -2, 1f))
            card.addView(ThemeHelper.text(activity, "›", 28f, ThemeHelper.Gray))
            val lp = ThemeHelper.params(-1, dp(82)).apply { bottomMargin = dp(12) }
            list.addView(card, lp)
        }
        scroll.addView(list)
        root.addView(scroll, ThemeHelper.params(-1, 0, 1f))
        root.addView(ThemeHelper.text(activity, "MYKARAOKE  •  OFFLINE MUSIC", 11f, ThemeHelper.Gray).apply {
            gravity = Gravity.CENTER
        }, ThemeHelper.params(-1, dp(30)))
        return root
    }

    private fun dp(value: Int) = ThemeHelper.dp(activity, value.toFloat())
}
