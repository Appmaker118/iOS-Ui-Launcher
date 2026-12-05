package com.iosuilauncher.ui.launcher

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View
import android.view.animation.DecelerateInterpolator

class PageIndicatorView @JvmOverloads constructor(context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0) : View(context, attrs, defStyleAttr) {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private var totalPages = 1
    private var currentPage = 0
    private var animatedPage = 0f
    private val dotSize = dp(7f)
    private val dotSpacing = dp(12f)
    private val activeDotWidth = dp(20f)

    init { setWillNotDraw(false) }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (totalPages <= 1) return
        val tw = totalPages * dotSpacing - (dotSpacing - dotSize)
        val sx = (width - tw) / 2f
        val cy = height / 2f
        for (i in 0 until totalPages) {
            val p = 1f - Math.abs(animatedPage - i)
            val active = p > 0.5f
            val dx = sx + i * dotSpacing
            if (active) {
                val w = dotSize + (activeDotWidth - dotSize) * p
                paint.color = 0xFFFFFFFF; paint.alpha = (255 * p).toInt()
                canvas.drawRoundRect(android.graphics.RectF(dx - w/2, cy - dotSize/2, dx + w/2, cy + dotSize/2), dotSize/2, dotSize/2, paint)
            } else {
                paint.color = 0x66FFFFFF.toInt()
                canvas.drawCircle(dx, cy, dotSize/2, paint)
            }
        }
    }

    fun setTotalPages(p: Int) { totalPages = p.coerceAtLeast(1); if (currentPage >= totalPages) currentPage = totalPages - 1; animatedPage = currentPage.toFloat(); requestLayout(); invalidate() }
    fun setCurrentPage(p: Int) { val tp = p.coerceIn(0, totalPages - 1); if (tp == currentPage) return; currentPage = tp; ValueAnimator.ofFloat(animatedPage, tp.toFloat()).apply { duration = 300; interpolator = DecelerateInterpolator(1.5f); addUpdateListener { animatedPage = it.animatedValue as Float; invalidate() }.start() } }

    override fun onMeasure(w: Int, h: Int) { setMeasuredDimension(if (totalPages <= 1) 0 else (totalPages * dotSpacing - (dotSpacing - dotSize)).toInt() + dp(24), (dotSize + dp(8)).toInt()) }
    private fun dp(v: Float) = v * resources.displayMetrics.density
}