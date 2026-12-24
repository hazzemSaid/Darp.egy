package com.example.darp.features.onboarding.presentation.view

import android.animation.ValueAnimator
import android.content.Context
import android.provider.Settings
import android.view.View
import android.view.animation.PathInterpolator
import android.widget.FrameLayout
import android.widget.ImageView

/**
 * Shared onboarding animation helpers: system-animation check, staggered
 * rise entrances, hero zoom/fade, first-reveal fade-in, and the page-dot
 * stretch. Domain-bound animations stay with their owners (route drawing
 * in [OnboardingMapHero], logo pulse/rings in [OnboardingLogoView],
 * decorative path in [OnboardingRouteView]).
 */
internal object OnboardingAnimations {

    /** True unless the user disabled system animations. */
    fun areEnabled(context: Context): Boolean = try {
        Settings.Global.getFloat(
            context.contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1f
        ) > 0f
    } catch (e: Exception) {
        true
    }

    /** Fade + rise into place (copy entrance), or snap to rest when disabled. */
    fun rise(
        view: View,
        delayMs: Long,
        offsetDp: Float,
        durationMs: Long,
        land: Boolean,
        animated: Boolean
    ) {
        view.animate().cancel()
        if (!animated) {
            view.alpha = 1f
            view.translationY = 0f
            return
        }
        val offsetPx = offsetDp * view.resources.displayMetrics.density
        view.alpha = 0f
        view.translationY = offsetPx
        view.animate()
            .alpha(1f)
            .translationY(0f)
            .setStartDelay(delayMs)
            .setDuration(durationMs)
            .setInterpolator(
                if (land) PathInterpolator(0.16f, 1f, 0.3f, 1f)
                else PathInterpolator(0.2f, 0.8f, 0.2f, 1f)
            )
            .start()
    }

    /** Hero illustration entrance: fade in while settling from a slight zoom. */
    fun heroIn(imageView: ImageView, animated: Boolean) {
        imageView.animate().cancel()
        if (!animated) {
            imageView.alpha = 1f
            imageView.scaleX = 1f
            imageView.scaleY = 1f
            return
        }
        imageView.alpha = 0.3f
        imageView.scaleX = 1.07f
        imageView.scaleY = 1.07f
        imageView.animate()
            .alpha(1f)
            .scaleX(1f)
            .scaleY(1f)
            .setDuration(1100)
            .setInterpolator(PathInterpolator(0.16f, 1f, 0.3f, 1f))
            .start()
    }

    /** Smooth first reveal (used for the map fading in over the illustration). */
    fun fadeIn(view: View, durationMs: Long = 450) {
        view.alpha = 0f
        view.animate().alpha(1f).setDuration(durationMs).start()
    }

    /** Animates dot widths from their current sizes to [endWidths]. */
    fun animateDots(dots: List<View>, endWidths: List<Int>): ValueAnimator {
        val starts = dots.map { (it.layoutParams as FrameLayout.LayoutParams).width }
        return ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 320
            interpolator = PathInterpolator(0.2f, 0.8f, 0.2f, 1f)
            addUpdateListener {
                val fraction = it.animatedValue as Float
                dots.forEachIndexed { i, dot ->
                    val params = dot.layoutParams as FrameLayout.LayoutParams
                    params.width = (starts[i] + (endWidths[i] - starts[i]) * fraction).toInt()
                    dot.layoutParams = params
                }
            }
            start()
        }
    }
}
