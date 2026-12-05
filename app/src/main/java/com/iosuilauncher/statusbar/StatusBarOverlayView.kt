package com.iosuilauncher.statusbar

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View

class StatusBarOverlayView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL; textAlign = Paint.Align.LEFT }

    private var time = "00:00"
    private var battery = 100
    private var signal = 4
    private var wifi = true
    private var bluetooth = true

    init { setWillNotDraw(false) }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val cy = height / 2f
        val pad = dp(16f)
        val iconSize = dp(13f)

        // Time
        paint.color = 0xFFFFFFFF
        paint.textSize = dp(15f)
        canvas.drawText(time, pad, cy + dp(5f), paint)

        // Right icons (simplified)
        var x = width - pad
        paint.textAlign = Paint.Align.RIGHT

        // Battery
        val bw = dp(24f); val bh = dp(12f)
        val br = android.graphics.RectF(x - bw, cy - bh/2, x, cy + bh/2)
        paint.style = Paint.Style.STROKE; paint.strokeWidth = dp(1.5f); paint.color = 0xFFFFFFFF
        canvas.drawRoundRect(br, dp(2f), dp(2f), paint)
        paint.style = Paint.Style.FILL
        val fill = (bw - dp(4f)) * battery / 100f
        if (fill > 0) canvas.drawRoundRect(android.graphics.RectF(br.left + dp(2f), br.top + dp(2f), br.left + dp(2f) + fill, br.bottom - dp(2f)), dp(1.5f), dp(1.5f), paint)
        x -= bw + dp(6f)
    }

    fun updateStatus(time: String, battery: Int, signal: Int, wifi: Boolean, bluetooth: Boolean) {
        this.time = time; this.battery = battery.coerceIn(0,100); this.signal = signal.coerceIn(0,4)
        this.wifi = wifi; this.bluetooth = bluetooth; invalidate()
    }

    private fun dp(v: Float) = v * resources.displayMetrics.density
}