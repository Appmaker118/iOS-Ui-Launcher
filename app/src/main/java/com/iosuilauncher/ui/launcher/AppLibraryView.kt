package com.iosuilauncher.ui.launcher

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.DecelerateInterpolator
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.iosuilauncher.data.model.AppInfo

class AppLibraryView @JvmOverloads constructor(context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0) : FrameLayout(context, attrs, defStyleAttr) {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val recyclerView = RecyclerView(context)
    private val adapter = AppLibraryAdapter()
    private var animationProgress = 0f
    private var isOpen = false

    private var onAppClick: ((AppInfo) -> Unit)? = null
    private var onAppLongClick: ((AppInfo, View) -> Unit)? = null

    init { setWillNotDraw(false); setupRecyclerView() }

    private fun setupRecyclerView() {
        recyclerView.apply { layoutManager = GridLayoutManager(context, 2); adapter = this@AppLibraryView.adapter; setBackgroundColor(0); overScrollMode = View.OVER_SCROLL_NEVER }
        addView(recyclerView, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT))
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (animationProgress <= 0f) return
        paint.color = 0x0D0D0D.toInt(); paint.alpha = (255 * animationProgress).toInt()
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)
    }

    fun animateOpen() { if (isOpen) return; isOpen = true; visibility = View.VISIBLE
        ValueAnimator.ofFloat(animationProgress, 1f).apply { duration = 400; interpolator = DecelerateInterpolator(1.5f); addUpdateListener { animationProgress = it.animatedValue as Float; invalidate() }.start() }
        recyclerView.animate().alpha(1f).setDuration(400).setStartDelay(100).start()
    }
    fun animateClose() { if (!isOpen) return; isOpen = false
        ValueAnimator.ofFloat(animationProgress, 0f).apply { duration = 300; interpolator = DecelerateInterpolator(1.5f); addUpdateListener { animationProgress = it.animatedValue as Float; invalidate() }; addListener(object : android.animation.AnimatorListenerAdapter() { override fun onAnimationEnd(a: android.animation.Animator?) { visibility = View.GONE } }).start() }
        recyclerView.animate().alpha(0f).setDuration(200).start()
    }
    fun filterApps(query: String) { adapter.filter(query) }
    fun setOnAppClickListener(l: (AppInfo) -> Unit) { onAppClick = l }
    fun setOnAppLongClickListener(l: (AppInfo, View) -> Unit) { onAppLongClick = l }

    inner class AppLibraryAdapter : RecyclerView.Adapter<RecyclerView.ViewHolder>() {
        private var allApps = emptyList<AppInfo>()
        private var filtered = emptyList<AppInfo>()
        private var query = ""

        fun submitApps(apps: List<AppInfo>) { allApps = apps; filter(query) }
        fun filter(q: String) { query = q.lowercase().trim(); filtered = if (query.isEmpty()) emptyList() else allApps.filter { it.label.lowercase().contains(query) }; notifyDataSetChanged() }

        override fun getItemViewType(pos: Int) = if (query.isEmpty()) 0 else 1
        override fun onCreateViewHolder(p: ViewGroup, vt: Int) = if (vt == 0) CategoryViewHolder(LayoutInflater.from(p.context).inflate(R.layout.item_app_library_category, p, false)) else AppViewHolder(LayoutInflater.from(p.context).inflate(R.layout.item_alphabetical_app, p, false))
        override fun onBindViewHolder(h: RecyclerView.ViewHolder, pos: Int) { if (h is CategoryViewHolder) h.bind(pos / 3) else if (h is AppViewHolder) h.bind(filtered[pos - 1]) }
        override fun getItemCount() = if (query.isEmpty()) 12 else filtered.size + 1 // simplified

        inner class CategoryViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            private val title = itemView.findViewById<TextView>(R.id.category_title)
            private val container = itemView.findViewById<ViewGroup>(R.id.category_apps_container)
            fun bind(idx: Int) { title.text = arrayOf("Social","Productivity","Entertainment","Games","Music","Video")[idx % 6]; container.removeAllViews(); (0..1).forEach { val v = LayoutInflater.from(context).inflate(R.layout.item_mini_app, container, false); (v.findViewById<TextView>(R.id.mini_app_label)).text = "App ${idx*2+it}"; container.addView(v) } }
        }
        inner class AppViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            private val icon = itemView.findViewById<ImageView>(R.id.app_icon)
            private val label = itemView.findViewById<TextView>(R.id.app_label)
            fun bind(app: AppInfo) { label.text = app.label; icon.setImageResource(R.drawable.ic_app_placeholder); itemView.setOnClickListener { onAppClick?.invoke(app) }; itemView.setOnLongClickListener { onAppLongClick?.invoke(app, itemView); true } }
        }
    }
    private fun dp(v: Float) = v * resources.displayMetrics.density
}