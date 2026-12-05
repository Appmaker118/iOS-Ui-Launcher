package com.iosuilauncher.ui.launcher

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.DecelerateInterpolator
import android.view.animation.OvershootInterpolator
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.iosuilauncher.data.model.AppInfo
import com.iosuilauncher.data.model.FolderInfo

class FolderView @JvmOverloads constructor(context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0) : FrameLayout(context, attrs, defStyleAttr) {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val folderContainer = FrameLayout(context)
    private val appsGrid = RecyclerView(context)
    private val titleView = TextView(context)
    private val closeBtn = ImageView(context)

    private var animationProgress = 0f
    private var isOpen = false
    private var startX = 0f; private var startY = 0f
    private var startW = 0f; private var startH = 0f
    private var targetX = 0f; private var targetY = 0f
    private var targetW = 0f; private var targetH = 0f
    private val itemSize = dp(64f)
    private val itemSpacing = dp(12f)
    private val cornerRadius = dp(24f)
    private val padding = dp(20f)

    private var onAppClick: ((AppInfo) -> Unit)? = null
    private var onAppLongClick: ((AppInfo, View) -> Unit)? = null
    private var onClose: (() -> Unit)? = null

    init {
        setWillNotDraw(false)
        val overlay = View(context).apply { setOnClickListener { closeFolder() } }
        addView(overlay, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT))

        folderContainer.apply { setBackgroundResource(R.drawable.bg_folder) }
        addView(folderContainer, LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT))

        titleView.apply { textSize = dp(15f); textColor = 0xFFFFFFFF; textAlignment = View.TEXT_ALIGNMENT_CENTER; maxLines = 1; ellipsize = android.text.TextUtils.TruncateAt.END
            layoutParams = FrameLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT).apply { gravity = android.view.Gravity.TOP or android.view.Gravity.CENTER_HORIZONTAL; topMargin = padding.toInt() } }
        folderContainer.addView(titleView)

        closeBtn.apply { setImageResource(R.drawable.ic_close); layoutParams = FrameLayout.LayoutParams(dp(32).toInt(), dp(32).toInt()).apply { gravity = android.view.Gravity.TOP or android.view.Gravity.END; topMargin = (padding - 4).toInt(); rightMargin = (padding - 4).toInt() }; setOnClickListener { closeFolder() }; alpha = 0f }
        folderContainer.addView(closeBtn)

        appsGrid.apply { layoutManager = GridLayoutManager(context, 3); adapter = FolderGridAdapter(); setBackgroundColor(0); layoutParams = FrameLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT).apply { gravity = android.view.Gravity.TOP; topMargin = (padding + dp(30)).toInt() } }
        folderContainer.addView(appsGrid)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (!isOpen && animationProgress <= 0f) return
        val w = startW + (targetW - startW) * animationProgress
        val h = startH + (targetH - startH) * animationProgress
        val x = startX + (targetX - startX) * animationProgress
        val y = startY + (targetY - startY) * animationProgress
        val r = RectF(x, y, x + w, y + h)
        paint.color = 0x1A1A1A.toInt(); paint.alpha = (240 * animationProgress).toInt()
        canvas.drawRoundRect(r, cornerRadius * animationProgress, cornerRadius * animationProgress, paint)
        paint.style = Paint.Style.STROKE; paint.strokeWidth = dp(0.5f); paint.color = 0x33FFFFFF.toInt(); paint.alpha = (255 * animationProgress).toInt()
        canvas.drawRoundRect(r, cornerRadius * animationProgress, cornerRadius * animationProgress, paint)
        paint.style = Paint.Style.FILL
    }

    fun showFolder(folder: FolderInfo, apps: List<AppInfo>, anchor: View) {
        if (isOpen) return
        isOpen = true
        val loc = IntArray(2); anchor.getLocationOnScreen(loc)
        startX = loc[0].toFloat(); startY = loc[1].toFloat(); startW = anchor.width.toFloat(); startH = anchor.height.toFloat()
        targetW = (itemSize * 3 + itemSpacing * 2 + padding * 2).coerceAtMost(width * 0.9f)
        targetH = (titleView.textSize + padding * 2 + dp(30) + itemSize * 3 + itemSpacing * 2 + padding).coerceAtMost(height * 0.85f)
        targetX = (width - targetW) / 2; targetY = (height - targetH) / 2
        visibility = View.VISIBLE; folderContainer.visibility = View.VISIBLE
        titleView.text = folder.name
        (appsGrid.adapter as FolderGridAdapter).submitApps(apps)
        ValueAnimator.ofFloat(animationProgress, 1f).apply { duration = 400; interpolator = OvershootInterpolator(1.3f); addUpdateListener { animationProgress = it.animatedValue as Float; updateLayout(); invalidate() }.start() }
        closeBtn.animate().alpha(1f).setDuration(200).setStartDelay(200).start()
    }
    fun hideFolder() { if (!isOpen) return; isOpen = false
        ValueAnimator.ofFloat(animationProgress, 0f).apply { duration = 300; interpolator = DecelerateInterpolator(1.5f); addUpdateListener { animationProgress = it.animatedValue as Float; updateLayout(); invalidate() }; addListener(object : android.animation.AnimatorListenerAdapter() { override fun onAnimationEnd(a: android.animation.Animator?) { visibility = View.GONE; folderContainer.visibility = View.GONE; onClose?.invoke() } }).start() }
        closeBtn.animate().alpha(0f).setDuration(150).start()
    }
    private fun updateLayout() { val w = startW + (targetW - startW) * animationProgress; val h = startH + (targetH - startH) * animationProgress; val x = startX + (targetX - startX) * animationProgress; val y = startY + (targetY - startY) * animationProgress; val p = folderContainer.layoutParams as FrameLayout.LayoutParams; p.width = w.toInt(); p.height = h.toInt(); p.leftMargin = x.toInt(); p.topMargin = y.toInt(); p.gravity = android.view.Gravity.TOP or android.view.Gravity.START; folderContainer.requestLayout() }
    fun setOnAppClickListener(l: (AppInfo) -> Unit) { onAppClick = l }
    fun setOnAppLongClickListener(l: (AppInfo, View) -> Unit) { onAppLongClick = l }
    fun setOnCloseListener(l: () -> Unit) { onClose = l }

    inner class FolderGridAdapter : RecyclerView.Adapter<FolderGridAdapter.VH>() {
        private var apps = emptyList<AppInfo>()
        fun submitApps(a: List<AppInfo>) { apps = a; notifyDataSetChanged() }
        override fun onCreateViewHolder(p: ViewGroup, vt: Int) = VH(LayoutInflater.from(p.context).inflate(R.layout.item_folder_app, p, false))
        override fun onBindViewHolder(h: VH, pos: Int) { h.bind(apps[pos]) }
        override fun getItemCount() = apps.size
        inner class VH(itemView: View) : RecyclerView.ViewHolder(itemView) {
            private val icon = itemView.findViewById<ImageView>(R.id.folder_app_icon)
            private val label = itemView.findViewById<TextView>(R.id.folder_app_label)
            fun bind(app: AppInfo) { label.text = app.label; icon.setImageResource(R.drawable.ic_app_placeholder); itemView.setOnClickListener { onAppClick?.invoke(app) }; itemView.setOnLongClickListener { onAppLongClick?.invoke(app, itemView); true } }
        }
    }
    private fun dp(v: Float) = v * resources.displayMetrics.density
}