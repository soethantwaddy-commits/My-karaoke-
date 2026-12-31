package com.mykaraoke.app.ig

import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import com.mykaraoke.app.MainActivity

object SongCard {
    fun build(act: MainActivity, title: String, artist: String, onClick: () -> Unit): LinearLayout {
        return LinearLayout(act).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(8, 10, 8, 10)
            background = GradientDrawable().apply {
                setColor(Color.rgb(22, 31, 36))
                cornerRadius = 16f
                setStroke(1, Color.rgb(0, 230, 190))
            }
            setOnClickListener { onClick() }

            addView(ImageView(act).apply {
                setImageResource(com.mykaraoke.app.R.drawable.ic_karaoke)
            }, LinearLayout.LayoutParams(48, 48))

            addView(TextView(act).apply {
                text = title; textSize = 13f; setTextColor(Color.WHITE)
            })
            addView(TextView(act).apply {
                text = artist; textSize = 11f; setTextColor(Color.rgb(170, 180, 185))
            })
        }
    }
}
