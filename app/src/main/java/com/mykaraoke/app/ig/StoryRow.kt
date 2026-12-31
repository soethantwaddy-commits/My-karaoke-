package com.mykaraoke.app.ig

import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import com.mykaraoke.app.MainActivity

object StoryRow {
    fun build(act: MainActivity, songs: List<String>, onPick: (Int) -> Unit): LinearLayout {
        val row = LinearLayout(act).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(8, 8, 8, 8)
        }
        songs.forEachIndexed { i, name ->
            val item = LinearLayout(act).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setOnClickListener { onPick(i) }
            }
            val avatar = ImageView(act).apply {
                background = GradientDrawable().apply {
                    shape = GradientDrawable.OVAL
                    setColor(Color.rgb(22, 31, 36))
                    setStroke(3, Color.rgb(0, 230, 190))
                }
            }
            item.addView(avatar, LinearLayout.LayoutParams(64, 64))
            item.addView(TextView(act).apply {
                text = name; textSize = 10f; setTextColor(Color.WHITE)
            })
            row.addView(item, LinearLayout.LayoutParams(80, -2).apply { rightMargin = 8 })
        }
        return row
    }
}
