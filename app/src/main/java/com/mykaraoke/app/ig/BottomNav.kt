package com.mykaraoke.app.ig

import android.graphics.Color
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import com.mykaraoke.app.MainActivity

object BottomNav {
    fun build(
        act: MainActivity,
        onHome: () -> Unit,
        onSearch: () -> Unit,
        onQueue: () -> Unit,
        onProfile: () -> Unit
    ): LinearLayout {
        val bar = LinearLayout(act).apply {
            orientation = LinearLayout.HORIZONTAL
            weightSum = 4f
            setBackgroundColor(Color.rgb(22, 31, 36))
            setPadding(4, 4, 4, 4)
        }
        listOf(
            Triple("🏠", "Home", onHome),
            Triple("🔍", "Search", onSearch),
            Triple("📋", "Queue", onQueue),
            Triple("👤", "Profile", onProfile)
        ).forEach { (icon, label, action) ->
            val b = Button(act).apply {
                text = "$icon\n$label"
                textSize = 10f
                isAllCaps = false
                setTextColor(Color.WHITE)
                setOnClickListener { action() }
            }
            bar.addView(b, LinearLayout.LayoutParams(0, 54, 1f))
        }
        return bar
    }
}
