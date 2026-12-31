package com.mykaraoke.app.ig

import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.view.animation.OvershootInterpolator
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import com.mykaraoke.app.MainActivity

/**
 * Instagram-inspired KTV screen.
 *
 * This file is self-contained because the ig helper files are not yet present
 * in the repository. The card callback captures its own view before the
 * click listener runs, avoiding the invalid LikeAnimation.bounce(it) call.
 */
fun MainActivity.showInstagramKtv() {
    val screen = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setBackgroundColor(Color.rgb(10, 15, 19))
    }

    // Story row
    val stories = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        setPadding(8, 12, 8, 12)
    }

    listOf("သီချင်း ၁", "သီချင်း ၂", "သီချင်း ၃").forEachIndexed { index, name ->
        val story = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(6, 0, 6, 0)
            setOnClickListener {
                // Connect song selection/playback here.
            }
        }

        val avatar = TextView(this).apply {
            text = "♫"
            textSize = 24f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(Color.rgb(22, 31, 36))
                setStroke(3, Color.rgb(0, 230, 190))
            }
        }
        story.addView(avatar, LinearLayout.LayoutParams(64, 64))

        story.addView(TextView(this).apply {
            text = name
            textSize = 10f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            maxLines = 1
        })

        stories.addView(story, LinearLayout.LayoutParams(80, -2))
    }

    screen.addView(
        stories,
        LinearLayout.LayoutParams(-1, -2)
    )

    // Two-column song grid
    val grid = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(8, 4, 8, 8)
    }

    val scroll = ScrollView(this).apply {
        isFillViewport = true
        addView(
            grid,
            ScrollView.LayoutParams(
                ScrollView.LayoutParams.MATCH_PARENT,
                ScrollView.LayoutParams.WRAP_CONTENT
            )
        )
    }

    screen.addView(
        scroll,
        LinearLayout.LayoutParams(-1, 0, 1f)
    )

    val songs = listOf(
        "သီချင်း ၁" to "အဆိုတော် A",
        "သီချင်း ၂" to "အဆိုတော် B",
        "သီချင်း ၃" to "အဆိုတော် C",
        "သီချင်း ၄" to "အဆိုတော် D"
    )

    var currentRow: LinearLayout? = null

    songs.forEachIndexed { index, song ->
        if (index % 2 == 0) {
            currentRow = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                weightSum = 2f
            }
            grid.addView(
                currentRow,
                LinearLayout.LayoutParams(-1, -2).apply {
                    topMargin = 6
                }
            )
        }

        lateinit var card: LinearLayout

        card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(8, 10, 8, 10)
            background = GradientDrawable().apply {
                setColor(Color.rgb(22, 31, 36))
                cornerRadius = 16f
                setStroke(1, Color.rgb(0, 230, 190))
            }
            setOnClickListener {
                card.animate()
                    .scaleX(1.08f)
                    .scaleY(1.08f)
                    .setDuration(150)
                    .setInterpolator(OvershootInterpolator())
                    .withEndAction {
                        card.animate()
                            .scaleX(1f)
                            .scaleY(1f)
                            .setDuration(150)
                            .start()
                    }
                    .start()
            }

            addView(TextView(this@showInstagramKtv).apply {
                text = "♫"
                textSize = 30f
                gravity = Gravity.CENTER
                setTextColor(Color.rgb(0, 230, 190))
            }, LinearLayout.LayoutParams(48, 48))

            addView(TextView(this@showInstagramKtv).apply {
                text = song.first
                textSize = 13f
                setTextColor(Color.WHITE)
                gravity = Gravity.CENTER
            })

            addView(TextView(this@showInstagramKtv).apply {
                text = song.second
                textSize = 11f
                setTextColor(Color.rgb(170, 180, 185))
                gravity = Gravity.CENTER
            })
        }

        currentRow?.addView(
            card,
            LinearLayout.LayoutParams(0, 110, 1f).apply {
                marginEnd = if (index % 2 == 0) 6 else 0
            }
        )
    }

    // Persistent bottom navigation
    val bottomBar = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        weightSum = 4f
        setBackgroundColor(Color.rgb(22, 31, 36))
        setPadding(4, 4, 4, 4)
    }

    val navItems = listOf(
        "⌂\nHome" to { showInstagramKtv() },
        "⌕\nSearch" to { /* Search screen will be connected later. */ },
        "☷\nQueue" to { /* Queue screen will be connected later. */ },
        "●\nProfile" to { /* Profile screen will be connected later. */ }
    )

    navItems.forEach { (label, action) ->
        val button = Button(this).apply {
            text = label
            textSize = 10f
            isAllCaps = false
            setTextColor(Color.WHITE)
            setOnClickListener { action() }
        }
        bottomBar.addView(
            button,
            LinearLayout.LayoutParams(0, 54, 1f)
        )
    }

    screen.addView(
        bottomBar,
        LinearLayout.LayoutParams(-1, -2)
    )

    setContentView(screen)
}
