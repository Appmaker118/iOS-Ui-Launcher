package com.iosuilauncher.island

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import android.view.animation.OvershootInterpolator
import com.iosuilauncher.animation.SpringAnimator
import com.iosuilauncher.animation.SpringConfig

class DynamicIslandView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val path = android.graphics.Path()
    private val rect = RectF()
    private val cornerRadius = dp(18f)
    private val minWidth = dp(126f)
    private val maxWidth = dp(300f)
    private val height = dp(37f)

    private var currentState = IslandState.HIDDEN
    private var widthProgress = 0f
    private var heightProgress = 0f

    init { setWillNotDraw(false); setLayerType(LAYER_TYPE_HARDWARE, null) }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (currentState == IslandState.HIDDEN && heightProgress <= 0f) return

        val targetWidth = when (currentState) {
            IslandState.HIDDEN -> 0f
            IslandState.COMPACT -> minWidth
            IslandState.EXPANDED -> maxWidth
            IslandState.LARGE -> dp(200f)
        }
        val cw = minWidth + (targetWidth - minWidth) * widthProgress
        val ch = height * heightProgress

        rect.set(width/2f - cw/2, 0f, width/2f + cw/2, ch)
        paint.color = 0xFF000000.toInt()
        path.reset()
        path.addRoundRect(rect, cornerRadius * heightProgress, cornerRadius * heightProgress, android.graphics.Path.Direction.CW)
        canvas.drawPath(path, paint)
    }

    fun updateState(newState: IslandState) {
        currentState = newState
        val targetW = when (newState) {
            IslandState.HIDDEN -> 0f
            IslandState.COMPACT -> 0f
            IslandState.EXPANDED -> 1f
            IslandState.LARGE -> 0.6f
        }
        val targetH = if (newState == IslandState.HIDDEN) 0f else 1f

        SpringAnimator(SpringConfig.BOUNCY, { widthProgress = it; invalidate() }).start(widthProgress, targetW)
        SpringAnimator(SpringConfig.SMOOTH, { heightProgress = it; invalidate() }).start(heightProgress, targetH)
    }

    private fun dp(v: Float) = v * resources.displayMetrics.density

    enum class IslandState { HIDDEN, COMPACT, EXPANDED, LARGE }
}