package com.mykaraoke.app.ig

import android.view.View
import android.view.animation.OvershootInterpolator

object LikeAnimation {
    fun bounce(view: View) {
        view.animate()
            .scaleX(1.4f).scaleY(1.4f)
            .setDuration(150)
            .setInterpolator(OvershootInterpolator())
            .withEndAction {
                view.animate().scaleX(1f).scaleY(1f).setDuration(150).start()
            }.start()
    }
}
