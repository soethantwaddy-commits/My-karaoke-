package com.mykaraoke.app

import android.view.Gravity
import android.view.View
import android.widget.LinearLayout

class HomeScreen(private val activity: MainActivity) {
    fun showHome(
        onChooseMp3: () -> Unit,
        onLoadLrc: () -> Unit,
        onCreateLrc: () -> Unit,
        onKtvMode: () -> Unit
    ): View {
        val root = ThemeHelper.root(activity)
        root.gravity = Gravity.CENTER_HORIZONTAL

        val title = ThemeHelper.text(
            activity, "MyKaraoke", 30f, ThemeHelper.Mint, true
        )
        root.addView(title, ThemeHelper.params(
            LinearLayout.LayoutParams.MATCH_PARENT, dp(76)
        ))

        root.addView(
            ThemeHelper.text(
                activity, "Your music. Your voice. Your moment.",
                14f, ThemeHelper.Gray
            ),
            ThemeHelper.params()
        )

        val spacer = View(activity)
        root.addView(spacer, ThemeHelper.params(1, dp(36)))

        addAction(root, "Choose MP3", onChooseMp3)
        addAction(root, "Load LRC", onLoadLrc)
        addAction(root, "Create LRC", onCreateLrc)
        addAction(root, "KTV Mode", onKtvMode)

        val footerSpace = View(activity)
        root.addView(footerSpace, ThemeHelper.params(
            1, 0, 1f
        ))
        root.addView(
            ThemeHelper.text(activity, "MYKARAOKE • OFFLINE MUSIC", 11f,
                ThemeHelper.Gray),
            ThemeHelper.params()
        )
        return root
    }

    private fun addAction(
        root: LinearLayout,
        label: String,
        action: () -> Unit
    ) {
        val button = ThemeHelper.btn(activity, label) { action() }
        root.addView(button, ThemeHelper.params(
            LinearLayout.LayoutParams.MATCH_PARENT, dp(58)
        ).apply {
            bottomMargin = dp(14)
        })
    }

    private fun dp(value: Int): Int =
        ThemeHelper.dp(activity, value.toFloat())
}
