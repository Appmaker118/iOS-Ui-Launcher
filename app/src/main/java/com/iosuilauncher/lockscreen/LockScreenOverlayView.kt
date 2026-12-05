package com.iosuilauncher.lockscreen

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.util.AttributeSet
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.View
import android.view.animation.DecelerateInterpolator
import android.view.animation.OvershootInterpolator

class LockScreenOverlayView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        textAlign = Paint.Align.CENTER
    }
    private val gestureDetector = GestureDetector(context, object : GestureDetector.SimpleOnGestureListener() {
        override fun onFling(e1: MotionEvent?, e2: MotionEvent?, vX: Float, vY: Float): Boolean {
            if (vY < -1200) { unlock(); return true }
            return false
        }
        override fun onDown(e: MotionEvent?): Boolean = true
    })

    private var animationProgress = 0f
    private var isVisible = false
    private var dragStartY = 0f
    private var isDragging = false

    init { setWillNotDraw(false) }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (!isVisible || animationProgress <= 0f) return

        val alpha = animationProgress
        paint.color = 0xFF000000
        paint.alpha = (255 * alpha).toInt()
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)

        // Time
        paint.color = 0xFFFFFFFF
        paint.textSize = dp(88f)
        paint.alpha = (255 * alpha).toInt()
        canvas.drawText("00:00", width / 2f, height * 0.32f, paint)

        // Date
        paint.color = 0xAAFFFFFF
        paint.textSize = dp(16f)
        canvas.drawText("Monday, January 1", width / 2f, height * 0.32f + dp(50f), paint)

        // Swipe indicator
        paint.color = 0x4A4A4A
        paint.alpha = (200 * alpha).toInt()
        val barW = dp(134f); val barH = dp(5f)
        canvas.drawRoundRect(android.graphics.RectF(width/2f - barW/2, height - dp(40f), width/2f + barW/2, height - dp(40f) + barH), dp(2.5f), dp(2.5f), paint)
    }

    override fun onTouchEvent(e: MotionEvent): Boolean {
        gestureDetector.onTouchEvent(e)
        when (e.action) {
            MotionEvent.ACTION_DOWN -> { dragStartY = e.rawY; isDragging = true }
            MotionEvent.ACTION_MOVE -> if (isDragging) {
                val delta = dragStartY - e.rawY
                if (delta > 0) { animationProgress = (1f - delta / (height * 0.5f)).coerceIn(0f, 1f); invalidate() }
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> if (isDragging) {
                isDragging = false
                if (animationProgress < 0.4f) snapBack() else unlock()
            }
        }
        return true
    }

    fun animateIn() {
        isVisible = true; visibility = View.VISIBLE
        ValueAnimator.ofFloat(animationProgress, 1f).apply { duration = 500; interpolator = DecelerateInterpolator(1.5f)
            addUpdateListener { animationProgress = it.animatedValue as Float; invalidate() }.start() }
    }
    fun animateOut(onComplete: (() -> Unit)? = null) {
        ValueAnimator.ofFloat(animationProgress, 0f).apply { duration = 300; interpolator = DecelerateInterpolator(1.5f)
            addUpdateListener { animationProgress = it.animatedValue as Float; invalidate() }
            addListener(object : android.animation.AnimatorListenerAdapter() {
                override fun onAnimationEnd(a: android.animation.Animator?) { isVisible = false; visibility = View.GONE; onComplete?.invoke() }
            }).start() }
    }
    private fun snapBack() { ValueAnimator.ofFloat(animationProgress, 1f).apply { duration = 300; interpolator = DecelerateInterpolator(1.5f)
        addUpdateListener { animationProgress = it.animatedValue as Float; invalidate() }.start() } }
    private fun unlock() { ValueAnimator.ofFloat(animationProgress, 0f).apply { duration = 400; interpolator = DecelerateInterpolator(1.5f)
        addUpdateListener { animationProgress = it.animatedValue as Float; invalidate() }
        addListener(object : android.animation.AnimatorListenerAdapter() {
            override fun onAnimationEnd(a: android.animation.Animator?) { isVisible = false; visibility = View.GONE }
        }).start() } }

    private fun dp(v: Float) = v * resources.displayMetrics.density
}