package com.example.darp.features.onboarding.presentation.view

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PathMeasure
import android.provider.Settings
import android.util.AttributeSet
import android.view.View
import android.view.animation.PathInterpolator
import androidx.core.content.ContextCompat
import com.example.darp.R

/**
 * Slide 1 route flourish from the prototype: the path draws in over 560ms
 * (ease-draw), a lime runner dot travels along it, then a ping rings at the
 * end point. Mirrored in LTR, like the prototype's flipped SVG.
 */
class OnboardingRouteView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    private val routePath = Path().apply {
        moveTo(42f, 50f)
        cubicTo(88f, 50f, 104f, 18f, 156f, 22f)
        rCubicTo(52f, 4f, 66f, 28f, 112f, 24f)
        rCubicTo(36f, -3f, 52f, -16f, 76f, 8f)
    }
    private val measure = PathMeasure(routePath, false)
    private val partialPath = Path()
    private val pos = FloatArray(2)

    private val ink = ContextCompat.getColor(context, R.color.darb_ink)
    private val lime = ContextCompat.getColor(context, R.color.darb_lime)

    private val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ink
        style = Paint.Style.STROKE
        strokeWidth = 3f
        strokeCap = Paint.Cap.ROUND
    }
    private val dotFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = lime
        style = Paint.Style.FILL
    }
    private val startStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ink
        style = Paint.Style.STROKE
        strokeWidth = 2f
    }
    private val runnerStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ink
        style = Paint.Style.STROKE
        strokeWidth = 2.5f
    }
    private val pingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ink
        style = Paint.Style.STROKE
        strokeWidth = 2f
    }

    private var progress = 0f
    private var pingProgress = 0f
    private var drawAnimator: ValueAnimator? = null
    private var pingAnimator: ValueAnimator? = null

    fun startAnimation() {
        cancelAnimators()
        if (!animationsEnabled()) {
            progress = 1f
            pingProgress = 0f
            invalidate()
            return
        }
        progress = 0f
        pingProgress = 0f
        val draw = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 560
            startDelay = 180
            interpolator = PathInterpolator(0.55f, 0f, 0.25f, 1f)
            addUpdateListener {
                progress = it.animatedValue as Float
                invalidate()
            }
            addListener(object : android.animation.AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: android.animation.Animator) {
                    if (progress >= 1f) startPing()
                }
            })
        }
        drawAnimator = draw
        draw.start()
    }

    fun reset() {
        cancelAnimators()
        progress = 0f
        pingProgress = 0f
        invalidate()
    }

    private fun startPing() {
        pingAnimator = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 520
            interpolator = PathInterpolator(0.2f, 0.8f, 0.2f, 1f)
            addUpdateListener {
                pingProgress = it.animatedValue as Float
                invalidate()
            }
            start()
        }
    }

    private fun cancelAnimators() {
        drawAnimator?.cancel()
        pingAnimator?.cancel()
        drawAnimator = null
        pingAnimator = null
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
        if (progress <= 0f) return
        val sx = width / 350f
        val sy = height / 64f
        canvas.save()
        if (layoutDirection == LAYOUT_DIRECTION_LTR) {
            canvas.translate(width.toFloat(), 0f)
            canvas.scale(-sx, sy)
        } else {
            canvas.scale(sx, sy)
        }
        partialPath.reset()
        measure.getSegment(0f, measure.length * progress, partialPath, true)
        canvas.drawPath(partialPath, linePaint)
        if (progress > 0.02f) {
            canvas.drawCircle(42f, 50f, 3.5f, dotFillPaint)
            canvas.drawCircle(42f, 50f, 3.5f, startStrokePaint)
        }
        measure.getPosTan(measure.length * progress, pos, null)
        canvas.drawCircle(pos[0], pos[1], 5.5f, dotFillPaint)
        canvas.drawCircle(pos[0], pos[1], 5.5f, runnerStrokePaint)
        if (progress >= 1f && pingProgress > 0f) {
            pingPaint.alpha = ((1f - pingProgress) * 0.85f * 255).toInt().coerceIn(0, 255)
            val radius = 5.5f * (0.6f + 2.2f * pingProgress)
            canvas.drawCircle(344f, 54f, radius, pingPaint)
        }
        canvas.restore()
    }
}
