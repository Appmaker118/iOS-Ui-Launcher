package com.iosuilauncher.ui.launcher

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import android.view.animation.DecelerateInterpolator
import android.view.animation.OvershootInterpolator
import android.widget.FrameLayout
import com.iosuilauncher.animation.SpringAnimator
import com.iosuilauncher.animation.SpringConfig
import com.iosuilauncher.animation.SpringProperty
import com.iosuilauncher.data.model.AppInfo

class DockView @JvmOverloads constructor(context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0) : FrameLayout(context, attrs, defStyleAttr) {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val appsContainer = FrameLayout(context)
    private var dockApps = emptyList<AppInfo>()

    private var backgroundProgress = 1f
    private var pressIndex = -1

    private val maxApps = 4
    private val itemSize = dp(56f)
    private val itemSpacing = dp(8f)
    private val cornerRadius = dp(22f)
    private val paddingH = dp(16f)
    private val paddingV = dp(8f)

    private var onAppClick: ((AppInfo) -> Unit)? = null
    private var onAppLongClick: ((AppInfo, View) -> Unit)? = null

    init { setWillNotDraw(false); addView(appsContainer, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT)) }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = maxApps * itemSize + (maxApps - 1) * itemSpacing + paddingH * 2
        val h = itemSize + paddingV * 2
        val l = (width - w) / 2f; val t = (height - h) / 2f
        val r = RectF(l, t, l + w, t + h)
        paint.color = 0x1A1A1A.toInt(); paint.alpha = (220 * backgroundProgress).toInt()
        canvas.drawRoundRect(r, cornerRadius, cornerRadius, paint)
        paint.color = 0x33FFFFFF.toInt(); paint.alpha = (80 * backgroundProgress).toInt()
        canvas.drawRect(RectF(r.left, r.top, r.right, r.top + dp(2)), paint)
    }

    fun setDockApps(apps: List<AppInfo>) {
        dockApps = apps.take(maxApps)
        layoutApps()
    }

    fun getDockIconViews(): List<View> = appsContainer.children.map { it as View }

    private fun layoutApps() {
        appsContainer.removeAllViews()
        val w = maxApps * itemSize + (maxApps - 1) * itemSpacing + paddingH * 2
        val sx = (width - w) / 2f + paddingH
        val cy = height / 2f
        dockApps.forEachIndexed { i, app ->
            val v = android.widget.ImageView(context).apply {
                layoutParams = LayoutParams(itemSize.toInt(), itemSize.toInt())
                setPadding(dp(8).toInt(), dp(8).toInt(), dp(8).toInt(), dp(8).toInt())
                setImageResource(R.drawable.ic_app_placeholder)
                x = sx + i * (itemSize + itemSpacing); y = cy - itemSize / 2
                setOnClickListener {
                    // Spring press animation
                    SpringAnimator(SpringConfig.BOUNCY, { scaleX = it }).start(scaleX, 0.9f).onEnd {
                        SpringAnimator(SpringConfig.BOUNCY, { scaleX = it }).start(scaleX, 1f)
                    }
                    SpringAnimator(SpringConfig.BOUNCY, { scaleY = it }).start(scaleY, 0.9f).onEnd {
                        SpringAnimator(SpringConfig.BOUNCY, { scaleY = it }).start(scaleY, 1f)
                    }
                    onAppClick?.invoke(app)
                }
                setOnLongClickListener { onAppLongClick?.invoke(app, this); true }
            }
            appsContainer.addView(v)
        }
    }

    fun setOnAppClickListener(l: (AppInfo) -> Unit) { onAppClick = l }
    fun setOnAppLongClickListener(l: (AppInfo, View) -> Unit) { onAppLongClick = l }

    private fun dp(v: Float) = v * resources.displayMetrics.density
}