package com.iosuilauncher.notification

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.View
import android.view.animation.DecelerateInterpolator
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class NotificationPanelView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val gestureDetector = GestureDetector(context, object : GestureDetector.SimpleOnGestureListener() {
        override fun onFling(e1: MotionEvent?, e2: MotionEvent?, vX: Float, vY: Float): Boolean {
            if (isOpen && vY > 800) { closePanel(); return true }
            return false
        }
        override fun onDown(e: MotionEvent?): Boolean = true
    })

    private val recyclerView = RecyclerView(context).apply {
        layoutManager = LinearLayoutManager(context)
        setBackgroundColor(0)
    }

    private var animationProgress = 0f
    private var isOpen = false
    private var dragStartY = 0f
    private var isDragging = false
    private val rect = RectF()
    private val cornerRadius = dp(24f)

    init {
        setWillNotDraw(false)
        addView(recyclerView, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT))
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        rect.set(0f, 0f, w.toFloat(), h * 0.92f)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (animationProgress <= 0f) return
        paint.color = 0x1A1A1A.toInt()
        paint.alpha = (200 * animationProgress).toInt()
        val r = RectF(rect.left, rect.top, rect.right, rect.bottom * animationProgress)
        canvas.drawRoundRect(r, cornerRadius * animationProgress, cornerRadius * animationProgress, paint)
    }

    override fun onTouchEvent(e: MotionEvent): Boolean {
        gestureDetector.onTouchEvent(e)
        when (e.action) {
            MotionEvent.ACTION_DOWN -> { dragStartY = e.rawY; isDragging = true }
            MotionEvent.ACTION_MOVE -> if (isDragging && isOpen) {
                val delta = e.rawY - dragStartY
                if (delta > 0) { animationProgress = (1f - delta / height).coerceIn(0f, 1f); invalidate() }
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> if (isDragging) {
                isDragging = false
                if (animationProgress < 0.5f) closePanel() else snapOpen()
            }
        }
        return true
    }

    fun animateOpen() {
        isOpen = true; visibility = View.VISIBLE
        ValueAnimator.ofFloat(animationProgress, 1f).apply { duration = 400; interpolator = DecelerateInterpolator(1.5f)
            addUpdateListener { animationProgress = it.animatedValue as Float; invalidate() }.start() }
    }
    fun animateClose(onComplete: (() -> Unit)? = null) {
        isOpen = false
        ValueAnimator.ofFloat(animationProgress, 0f).apply { duration = 300; interpolator = DecelerateInterpolator(1.5f)
            addUpdateListener { animationProgress = it.animatedValue as Float; invalidate() }
            addListener(object : android.animation.AnimatorListenerAdapter() {
                override fun onAnimationEnd(a: android.animation.Animator?) { visibility = View.GONE; onComplete?.invoke() }
            }).start() }
    }
    fun snapOpen() { ValueAnimator.ofFloat(animationProgress, 1f).apply { duration = 200; interpolator = DecelerateInterpolator(1.5f)
        addUpdateListener { animationProgress = it.animatedValue as Float; invalidate() }.start() } }
    fun closePanel() = animateClose()

    private fun dp(v: Float) = v * resources.displayMetrics.density
}