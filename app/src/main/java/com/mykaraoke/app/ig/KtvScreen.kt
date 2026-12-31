package com.mykaraoke.app.ig

import android.graphics.Color
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.ScrollView
import com.mykaraoke.app.MainActivity

fun MainActivity.showInstagramKtv() {
    val r = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setBackgroundColor(Color.rgb(10, 15, 19))
    }

    // Story Row
    r.addView(
        StoryRow.build(this, listOf("သီချင်း ၁", "သီချင်း ၂", "သီချင်း ၃")) {
            // play action
        }
    )

    // Song Grid
    val grid = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
    val scroll = ScrollView(this).apply { addView(grid) }
    r.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))

    var row: LinearLayout? = null
    listOf(
        Pair("သီချင်း ၁", "အဆိုတော် A"),
        Pair("သီချင်း ၂", "အဆိုတော် B"),
        Pair("သီချင်း ၃", "အဆိုတော် C"),
        Pair("သီချင်း ၄", "အဆိုတော် D")
    ).forEachIndexed { i, p ->
        if (i % 2 == 0) {
            row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                weightSum = 2f
            }
            grid.addView(row, LinearLayout.LayoutParams(-1, -2).apply { topMargin = 6 })
        }
        var card: LinearLayout? = null
        card = SongCard.build(this, p.first, p.second) {
            card?.let { LikeAnimation.bounce(it) }
        }
        row?.addView(card, LinearLayout.LayoutParams(0, 110, 1f).apply {
            marginEnd = if (i % 2 == 0) 6 else 0
        })
    }

    // Bottom Nav
    r.addView(
        BottomNav.build(
            act = this,
            onHome = { showInstagramKtv() },
            onSearch = { /* search */ },
            onQueue = { /* queue */ },
            onProfile = { /* profile */ }
        )
    )

    setContentView(r)
}
