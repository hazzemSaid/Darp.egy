package com.example.darp.features.onboarding.presentation.view

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.provider.Settings
import android.util.AttributeSet
import android.view.View
import android.view.animation.OvershootInterpolator
import android.view.animation.PathInterpolator
import androidx.core.content.ContextCompat
import com.example.darp.R
import kotlin.math.cos
import kotlin.math.sin

/**
 * Closing-slide hero (slide 3): the Darb logo pops in with an overshoot,
 * then gently pulses while lime rings expand outward and three dots orbit
 * it — a small celebration instead of a map on the last screen. Falls back
 * to a static logo when system animations are disabled.
 */
class OnboardingLogoView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    private val logoBitmap = BitmapFactory.decodeResource(context.resources, R.drawable.logo_darb)
    private val lime = ContextCompat.getColor(context, R.color.darb_lime)
    private val ink = ContextCompat.getColor(context, R.color.darb_ink)
    private val density = context.resources.displayMetrics.density

    private val bitmapPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    private val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = lime
        style = Paint.Style.STROKE
        strokeWidth = 3f * density
    }
    private val orbitFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = lime
        style = Paint.Style.FILL
    }
    private val orbitStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ink
        style = Paint.Style.STROKE
        strokeWidth = 1.5f * density
    }

    private var entrance = 0f
    private var pulse = 0f
    private var ringPhase = 0f

    private var entranceAnimator: ValueAnimator? = null
    private var pulseAnimator: ValueAnimator? = null
    private var ringAnimator: ValueAnimator? = null

    fun startAnimation() {
        cancelAnimators()
        if (!animationsEnabled()) {
            entrance = 1f
            pulse = 0f
            ringPhase = 0f
            invalidate()
            return
        }
        entrance = 0f
        entranceAnimator = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 750
            interpolator = OvershootInterpolator(1.4f)
            addUpdateListener {
                entrance = it.animatedValue as Float
                invalidate()
            }
            start()
        }
        pulseAnimator = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 1800
            repeatCount = ValueAnimator.INFINITE
            repeatMode = ValueAnimator.REVERSE
            interpolator = PathInterpolator(0.42f, 0f, 0.58f, 1f)
            addUpdateListener {
                pulse = it.animatedValue as Float
                invalidate()
            }
            start()
        }
        ringAnimator = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 2400
            repeatCount = ValueAnimator.INFINITE
            interpolator = PathInterpolator(0.2f, 0.6f, 0.35f, 1f)
            addUpdateListener {
                ringPhase = it.animatedValue as Float
                invalidate()
            }
            start()
        }
    }

    fun stopAnimation() {
        cancelAnimators()
        invalidate()
    }

    private fun cancelAnimators() {
        entranceAnimator?.cancel()
        pulseAnimator?.cancel()
        ringAnimator?.cancel()
        entranceAnimator = null
        pulseAnimator = null
        ringAnimator = null
    }

    private fun animationsEnabled(): Boolean = try {
        Settings.Global.getFloat(
            context.contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1f
        ) > 0f
    } catch (e: Exception) {
        true
    }

    override fun onDetachedFromWindow() {
        cancelAnimators()
        super.onDetachedFromWindow()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (entrance <= 0f || logoBitmap == null) return

        val cx = width / 2f
        val cy = height / 2f
        val baseSize = minOf(width, height) * 0.66f
        val pulseScale = 1f + 0.035f * pulse
        val logoSize = baseSize * entrance.coerceAtMost(1.15f) * pulseScale
        val logoRadius = logoSize / 2f

        // Expanding rings (two, phase-offset) behind the logo.
        if (animationsEnabled()) {
            for (offset in floatArrayOf(0f, 0.5f)) {
                val phase = (ringPhase + offset) % 1f
                val radius = logoRadius * (1.08f + 0.55f * phase)
                ringPaint.alpha = ((1f - phase) * 0.8f * entrance * 255).toInt().coerceIn(0, 255)
                canvas.drawCircle(cx, cy, radius, ringPaint)
            }

            // Three dots orbiting the logo.
            val orbitRadius = logoRadius * 1.32f
            val dotRadius = 5f * density
            for (i in 0 until 3) {
                val angle = (ringPhase * 360f + i * 120f) * (Math.PI / 180f).toFloat()
                val x = cx + orbitRadius * cos(angle)
                val y = cy + orbitRadius * sin(angle)
                canvas.drawCircle(x, y, dotRadius, orbitFillPaint)
                canvas.drawCircle(x, y, dotRadius, orbitStrokePaint)
            }
        }

        val half = logoSize / 2f
        val dest = RectF(cx - half, cy - half, cx + half, cy + half)
        bitmapPaint.alpha = (entrance.coerceIn(0f, 1f) * 255).toInt()
        canvas.drawBitmap(logoBitmap, null, dest, bitmapPaint)
    }
}
