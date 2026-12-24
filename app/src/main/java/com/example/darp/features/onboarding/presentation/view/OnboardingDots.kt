package com.example.darp.features.onboarding.presentation.view

import android.animation.ValueAnimator
import android.view.View
import android.view.animation.PathInterpolator
import android.widget.FrameLayout
import com.example.darp.R

/** Onboarding page dots (onboarding_dots.xml): active dot stretches to a pill. */
internal class OnboardingDots(
    root: View,
    private val totalSlides: Int,
    private val animationsEnabled: () -> Boolean,
    onDotSelected: (Int) -> Unit
) {

    private val context = root.context
    private val dots: List<View> = listOf(
        root.findViewById(R.id.dot1),
        root.findViewById(R.id.dot2),
        root.findViewById(R.id.dot3)
    )
    val touches: List<View> = listOf(
        root.findViewById(R.id.dotTouch1),
        root.findViewById(R.id.dotTouch2),
        root.findViewById(R.id.dotTouch3)
    )

    private var dotAnimator: ValueAnimator? = null

    init {
        touches.forEachIndexed { i, touch ->
            touch.setOnClickListener { onDotSelected(i) }
        }
    }

    fun paint(active: Int, animate: Boolean) {
        dotAnimator?.cancel()
        val activePx = context.resources.getDimensionPixelSize(R.dimen.darb_onboarding_dot_active_width)
        val inactivePx = context.resources.getDimensionPixelSize(R.dimen.darb_onboarding_dot_size)
        dots.forEachIndexed { i, dot ->
            val isActive = i == active
            dot.background = dot.context.getDrawable(
                if (isActive) R.drawable.bg_dot_active else R.drawable.bg_dot_inactive
            )
            touches[i].contentDescription =
                context.getString(R.string.onboarding_screen_of, i + 1, totalSlides)
            touches[i].isSelected = isActive
        }
        if (!animate || !animationsEnabled()) {
            dots.forEachIndexed { i, dot ->
                val params = dot.layoutParams as FrameLayout.LayoutParams
                params.width = if (i == active) activePx else inactivePx
                dot.layoutParams = params
            }
            return
        }
        val starts = dots.map { (it.layoutParams as FrameLayout.LayoutParams).width }
        val ends = dots.indices.map { if (it == active) activePx else inactivePx }
        dotAnimator = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 320
            interpolator = PathInterpolator(0.2f, 0.8f, 0.2f, 1f)
            addUpdateListener {
                val fraction = it.animatedValue as Float
                dots.forEachIndexed { i, dot ->
                    val params = dot.layoutParams as FrameLayout.LayoutParams
                    params.width = (starts[i] + (ends[i] - starts[i]) * fraction).toInt()
                    dot.layoutParams = params
                }
            }
            start()
        }
    }

    fun cancel() {
        dotAnimator?.cancel()
        dotAnimator = null
    }
}
