package com.carlight.launcher.ui

import android.animation.AnimatorInflater
import android.animation.ValueAnimator
import android.view.View
import android.view.animation.AlphaAnimation
import android.view.animation.AnimationSet
import android.view.animation.DecelerateInterpolator
import android.view.animation.TranslateAnimation
import com.carlight.launcher.R
import com.carlight.launcher.prefs.Effects

/** Las entradas son solo visuales. No desplazan las regiones táctiles del mapa. */
internal fun View.enter(ms: Long, dx: Float = 0f, dy: Float = 0f, delay: Long = 0) {
    val d = resources.displayMetrics.density
    startAnimation(AnimationSet(true).apply {
        addAnimation(AlphaAnimation(0.2f, 1f))
        addAnimation(TranslateAnimation(dx * d, 0f, dy * d, 0f))
        duration = ms
        startOffset = delay
        interpolator = DecelerateInterpolator()
    })
}

internal class Motion(private val level: Effects) {
    val enabled get() = level != Effects.MINIMAL && ValueAnimator.areAnimatorsEnabled()
    val full get() = level == Effects.FULL && enabled

    fun press(view: View) {
        if (enabled) view.stateListAnimator = AnimatorInflater.loadStateListAnimator(view.context, R.animator.press_scale)
    }
}

/** Sustituye el texto a mitad de la transición y conserva el último dato recibido. */
internal class FadingText(private val view: android.widget.TextView, private val ms: Long) {
    private var target: CharSequence? = null
    private var animator: ValueAnimator? = null

    fun update(value: CharSequence, animate: Boolean): Boolean {
        if (target == value) return false
        val change = target != null && animate && view.isShown && view.isLaidOut
        target = value
        animator?.cancel()
        if (!change) {
            finish()
            return false
        }
        animator = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = ms
            interpolator = android.view.animation.LinearInterpolator()
            addUpdateListener {
                val t = it.animatedFraction
                if (t >= 0.5f && view.text != value) view.text = value
                view.alpha = kotlin.math.abs(t * 2f - 1f)
            }
            start()
        }
        return true
    }

    fun finish() {
        animator?.cancel()
        animator = null
        view.alpha = 1f
        target?.let { view.text = it }
    }
}
