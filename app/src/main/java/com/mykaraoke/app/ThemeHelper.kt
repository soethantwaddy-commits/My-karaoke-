package com.mykaraoke.app

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

object ThemeHelper {
    val Dark = Color.rgb(18, 18, 18)
    val Panel = Color.rgb(30, 30, 30)
    val Mint = Color.rgb(0, 230, 190)
    val Gray = Color.rgb(170, 180, 185)
    val White = Color.rgb(245, 245, 245)

    fun dp(context: Context, value: Float): Int =
        (value * context.resources.displayMetrics.density + 0.5f).toInt()

    fun root(context: Context): LinearLayout = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(context, 20f), dp(context, 20f), dp(context, 20f), dp(context, 16f))
        setBackgroundColor(Dark)
        layoutParams = LinearLayout.LayoutParams(-1, -1)
    }

    fun text(context: Context, value: CharSequence, size: Float = 16f,
             color: Int = Gray, bold: Boolean = false): TextView =
        TextView(context).apply {
            text = value
            textSize = size
            setTextColor(color)
            gravity = android.view.Gravity.CENTER_VERTICAL
            typeface = if (bold) Typeface.create("sans-serif", Typeface.BOLD)
                       else Typeface.create("sans-serif", Typeface.NORMAL)
            includeFontPadding = true
        }

    fun button(context: Context, label: String, filled: Boolean = false,
               onClick: () -> Unit): Button = Button(context).apply {
        text = label
        textSize = 13f
        isAllCaps = false
        setTextColor(if (filled) Color.BLACK else Gray)
        background = GradientDrawable().apply {
            cornerRadius = dp(context, 16f).toFloat()
            setColor(if (filled) Mint else Panel)
            if (!filled) setStroke(dp(context, 1f), Gray)
        }
        stateListAnimator = null
        setPadding(dp(context, 10f), dp(context, 6f), dp(context, 10f), dp(context, 6f))
        setOnClickListener { onClick() }
    }

    fun params(width: Int = -1, height: Int = -2, weight: Float = 0f) =
        LinearLayout.LayoutParams(width, height, weight)
}
