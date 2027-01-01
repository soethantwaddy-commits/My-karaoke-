package com.mykaraoke.app

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

object ThemeHelper {
    val Dark = Color.rgb(10, 15, 19)
    val Panel = Color.rgb(22, 31, 36)
    val Mint = Color.rgb(0, 230, 190)
    val Gray = Color.rgb(170, 180, 185)
    val Highlight = Color.rgb(255, 220, 80)

    fun dp(context: Context, value: Float): Int =
        (value * context.resources.displayMetrics.density + 0.5f).toInt()

    fun sf(context: Context, sizeSp: Float): Float {
        val dm = context.resources.displayMetrics
        val screenWidthDp = dm.widthPixels / dm.density
        return sizeSp * (screenWidthDp / 360f).coerceIn(0.85f, 1.25f)
    }

    fun root(context: Context): LinearLayout =
        LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(context, 20f), dp(context, 20f),
                dp(context, 20f), dp(context, 16f))
            setBackgroundColor(Dark)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT
            )
        }

    fun text(
        context: Context,
        value: CharSequence,
        sizeSp: Float = 16f,
        color: Int = Gray,
        bold: Boolean = false
    ): TextView = TextView(context).apply {
        text = value
        textSize = sf(context, sizeSp)
        setTextColor(color)
        gravity = Gravity.CENTER
        if (bold) setTypeface(typeface, Typeface.BOLD)
        includeFontPadding = true
    }

    fun btn(
        context: Context,
        label: String,
        onClick: (View) -> Unit
    ): Button = makeButton(context, label, Mint, Dark, onClick)

    fun negativeBtn(
        context: Context,
        label: String,
        onClick: (View) -> Unit
    ): Button = makeButton(context, label, Panel, Gray, onClick, outlined = true)

    private fun makeButton(
        context: Context,
        label: String,
        background: Int,
        foreground: Int,
        onClick: (View) -> Unit,
        outlined: Boolean = false
    ): Button = Button(context).apply {
        text = label
        textSize = sf(context, 14f)
        setTextColor(foreground)
        isAllCaps = false
        gravity = Gravity.CENTER
        background = GradientDrawable().apply {
            cornerRadius = dp(context, 12f).toFloat()
            setColor(background)
            if (outlined) setStroke(dp(context, 1.5f), Gray)
        }
        setPadding(dp(context, 14f), dp(context, 10f),
            dp(context, 14f), dp(context, 10f))
        stateListAnimator = null
        setOnClickListener(onClick)
    }

    fun params(
        width: Int = LinearLayout.LayoutParams.MATCH_PARENT,
        height: Int = LinearLayout.LayoutParams.WRAP_CONTENT,
        weight: Float = 0f
    ): LinearLayout.LayoutParams = LinearLayout.LayoutParams(width, height, weight)
}
