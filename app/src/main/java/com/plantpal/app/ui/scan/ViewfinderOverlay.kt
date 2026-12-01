package com.plantpal.app.ui.scan

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.RectF
import android.graphics.Shader
import android.util.AttributeSet
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator

/**
 * ViewfinderOverlay: Custom View drawing high-tech corner brackets and an animated
 * laser scanning line over the camera preview.
 */
class ViewfinderOverlay @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val scrimPaint = Paint().apply {
        color = Color.parseColor("#B3000000") // 70% dark scrim
        style = Paint.Style.FILL
    }

    private val eraserPaint = Paint().apply {
        xfermode = PorterDuffXfermode(PorterDuff.Mode.CLEAR)
    }

    private val bracketPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#1FD15F")
        style = Paint.Style.STROKE
        strokeWidth = 8f
        strokeCap = Paint.Cap.ROUND
    }

    private val scanLinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }

    private val frameRect = RectF()
    private var scanProgress = 0f
    private var scanAnimator: ValueAnimator? = null

    init {
        setLayerType(LAYER_TYPE_HARDWARE, null)
        startScanAnimation()
    }

    private fun startScanAnimation() {
        scanAnimator?.cancel()
        scanAnimator = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 2400
            repeatMode = ValueAnimator.REVERSE
            repeatCount = ValueAnimator.INFINITE
            interpolator = AccelerateDecelerateInterpolator()
            addUpdateListener { animator ->
                scanProgress = animator.animatedValue as Float
                invalidate()
            }
            start()
        }
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        val boxSize = (w.coerceAtMost(h) * 0.76f)
        val left = (w - boxSize) / 2f
        val top = (h - boxSize) / 2.3f
        frameRect.set(left, top, left + boxSize, top + boxSize)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        // 1. Draw dark scrim across screen
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), scrimPaint)

        // 2. Punch clear hole in the viewfinder center
        canvas.drawRoundRect(frameRect, 24f, 24f, eraserPaint)

        // 3. Draw high-tech corner brackets
        val bracketLength = 48f
        val left = frameRect.left
        val top = frameRect.top
        val right = frameRect.right
        val bottom = frameRect.bottom

        // Top-Left bracket
        canvas.drawLine(left, top + bracketLength, left, top, bracketPaint)
        canvas.drawLine(left, top, left + bracketLength, top, bracketPaint)

        // Top-Right bracket
        canvas.drawLine(right - bracketLength, top, right, top, bracketPaint)
        canvas.drawLine(right, top, right, top + bracketLength, bracketPaint)

        // Bottom-Left bracket
        canvas.drawLine(left, bottom - bracketLength, left, bottom, bracketPaint)
        canvas.drawLine(left, bottom, left + bracketLength, bottom, bracketPaint)

        // Bottom-Right bracket
        canvas.drawLine(right - bracketLength, bottom, right, bottom, bracketPaint)
        canvas.drawLine(right, bottom, right, bottom - bracketLength, bracketPaint)

        // 4. Draw laser sweep line
        val scanY = top + (bottom - top) * scanProgress
        scanLinePaint.shader = LinearGradient(
            left, scanY, right, scanY,
            intArrayOf(
                Color.TRANSPARENT,
                Color.parseColor("#801FD15F"),
                Color.parseColor("#FF9BFF7A"),
                Color.parseColor("#801FD15F"),
                Color.TRANSPARENT
            ),
            floatArrayOf(0f, 0.2f, 0.5f, 0.8f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(left + 4f, scanY - 3f, right - 4f, scanY + 3f, scanLinePaint)
    }

    override fun onDetachedFromWindow() {
        scanAnimator?.cancel()
        super.onDetachedFromWindow()
    }
}
