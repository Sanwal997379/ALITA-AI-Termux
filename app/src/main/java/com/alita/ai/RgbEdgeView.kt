package com.alita.ai

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.BlurMaskFilter
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.SweepGradient
import android.view.View
import android.view.animation.LinearInterpolator

// Draws a glowing RGB border around the screen edges whose colours keep changing.
// It only runs while the app is open. Background operation needs a foreground service (later phase).
class RgbEdgeView(context: Context) : View(context) {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 12f
        maskFilter = BlurMaskFilter(14f, BlurMaskFilter.Blur.NORMAL)
    }
    private val rect = RectF()
    private var hue = 0f

    private val animator = ValueAnimator.ofFloat(0f, 360f).apply {
        duration = 8000L
        repeatCount = ValueAnimator.INFINITE
        interpolator = LinearInterpolator()
        addUpdateListener {
            hue = it.animatedValue as Float
            invalidate()
        }
    }

    init {
        isClickable = false
        setLayerType(LAYER_TYPE_SOFTWARE, null)
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        if (!animator.isStarted) animator.start()
    }

    override fun onDetachedFromWindow() {
        animator.cancel()
        super.onDetachedFromWindow()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()
        if (w == 0f || h == 0f) return
        rect.set(6f, 6f, w - 6f, h - 6f)
        val colors = IntArray(7) { i ->
            Color.HSVToColor(floatArrayOf((hue + i * 60f) % 360f, 1f, 1f))
        }
        paint.shader = SweepGradient(w / 2f, h / 2f, colors, null)
        canvas.drawRoundRect(rect, 48f, 48f, paint)
    }
}
