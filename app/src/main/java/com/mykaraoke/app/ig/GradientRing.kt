package com.mykaraoke.app.ig

import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.View

object GradientRing {
    fun apply(view: View, active: Boolean) {
        view.background = GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            if (active) {
                colors = intArrayOf(Color.rgb(0, 230, 190), Color.rgb(255, 220, 80))
                gradientType = GradientDrawable.SWEEP_GRADIENT
            } else {
                setColor(Color.rgb(22, 31, 36))
            }
        }
    }
}
