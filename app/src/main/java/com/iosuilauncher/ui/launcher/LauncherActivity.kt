package com.iosuilauncher.ui.launcher

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.View
import android.view.animation.DecelerateInterpolator
import android.view.animation.OvershootInterpolator
import android.widget.FrameLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.iosuilauncher.R
import com.iosuilauncher.animation.JiggleManager
import com.iosuilauncher.animation.SpringAnimator
import com.iosuilauncher.animation.SpringConfig
import com.iosuilauncher.animation.SpringProperty
import com.iosuilauncher.data.model.AppInfo
import com.iosuilauncher.data.repository.AppRepository
import com.iosuilauncher.data.repository.FolderRepository
import com.iosuilauncher.island.DynamicIslandView
import com.iosuilauncher.overlay.OverlayService
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class LauncherActivity : AppCompatActivity() {

    @Inject lateinit var appRepository: AppRepository
    @Inject lateinit var folderRepository: FolderRepository

    private lateinit var pagesContainer: RecyclerView
    private lateinit var dockView: DockView
    private lateinit var pageIndicator: PageIndicatorView
    private lateinit var dynamicIslandView: DynamicIslandView
    private lateinit var appLibraryView: AppLibraryView
    private lateinit var searchBar: SearchBarView
    private lateinit var folderView: FolderView
    private lateinit var liquidGlassRenderer: com.iosuilauncher.glass.LiquidGlassRenderer

    private var currentPage = 0
    private var totalPages = 1
    private var isAppLibraryOpen = false
    private var isFolderOpen = false
    private var isEditMode = false
    private val gestureDetector: GestureDetector
    private var dragStartY = 0f
    private var isEdgeSwipe = false
    private val jiggleManager = JiggleManager()

    init {
        gestureDetector = GestureDetector(this, object : GestureDetector.SimpleOnGestureListener() {
            override fun onFling(e1: MotionEvent?, e2: MotionEvent?, vX: Float, vY: Float): Boolean {
                if (Math.abs(vX) > Math.abs(vY) && Math.abs(vX) > 800 && !isEditMode) {
                    if (vX > 0 && currentPage > 0) { goToPage(currentPage - 1); return true }
                    else if (vX < 0 && currentPage < totalPages - 1) { goToPage(currentPage + 1); return true }
                }
                return false
            }
            override fun onSingleTapUp(e: MotionEvent?): Boolean {
                if (isFolderOpen) { closeFolder(); return true }
                if (isAppLibraryOpen && !isPointInLibrary(e)) { closeAppLibrary(); return true }
                if (isEditMode) { exitEditMode() }
                return false
            }
            override fun onLongPress(e: MotionEvent?) {
                if (!isEditMode && !isAppLibraryOpen && !isFolderOpen) { enterEditMode() }
            }
            override fun onDown(e: MotionEvent?): Boolean = true
        })
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_launcher)
        hideSystemUI()

        pagesContainer = findViewById(R.id.pages_container)
        dockView = findViewById(R.id.dock_view)
        pageIndicator = findViewById(R.id.page_indicator)
        dynamicIslandView = findViewById(R.id.dynamic_island)
        appLibraryView = findViewById(R.id.app_library)
        searchBar = findViewById(R.id.search_bar)
        folderView = findViewById(R.id.folder_view)
        liquidGlassRenderer = findViewById(R.id.liquid_glass_renderer)

        liquidGlassRenderer.startRendering()

        setupPages()
        setupDock()
        setupAppLibrary()
        setupSearchBar()
        setupFolderView()
        setupGestures()
        observeData()
        startTimeUpdater()
    }

    private fun setupPages() {
        pagesContainer.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        pagesContainer.adapter = PagesAdapter()
        pagesContainer.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrollStateChanged(rv: RecyclerView, newState: Int) {
                if (newState == RecyclerView.SCROLL_STATE_IDLE) {
                    val lm = rv.layoutManager as LinearLayoutManager
                    val page = lm.findFirstVisibleItemPosition()
                    if (page != currentPage && page >= 0 && page < totalPages) {
                        currentPage = page
                        pageIndicator.setCurrentPage(page)
                    }
                }
            }
        })
    }

    private fun setupDock() {
        dockView.setOnAppClickListener { app -> launchApp(app.packageName) }
        dockView.setOnAppLongClickListener { app, view -> if (!isEditMode) { enterEditMode(); startDragMode(app, view) } else { startDragMode(app, view) } }
    }

    private fun setupAppLibrary() {
        appLibraryView.setOnAppClickListener { app -> launchApp(app.packageName); closeAppLibrary() }
        appLibraryView.setOnAppLongClickListener { app, view -> if (!isEditMode) { enterEditMode(); startDragMode(app, view) } else { startDragMode(app, view) } }
    }

    private fun setupSearchBar() {
        searchBar.setOnSearchListener { appLibraryView.filterApps(it) }
        searchBar.setOnFocusChangeListener { if (it && !isAppLibraryOpen) openAppLibrary() }
    }

    private fun setupFolderView() {
        folderView.setOnAppClickListener { app -> launchApp(app.packageName); closeFolder() }
        folderView.setOnAppLongClickListener { app, view -> if (!isEditMode) { enterEditMode(); startDragMode(app, view) } else { startDragMode(app, view) } }
        folderView.setOnCloseListener { closeFolder() }
    }

    private fun setupGestures() {
        findViewById<View>(android.R.id.content).setOnTouchListener { _, e ->
            gestureDetector.onTouchEvent(e)
            when (e.action) {
                MotionEvent.ACTION_DOWN -> { dragStartY = e.rawY; isEdgeSwipe = e.rawX < width * 0.1f || e.rawX > width * 0.9f }
                MotionEvent.ACTION_MOVE -> if (!isFolderOpen && !isAppLibraryOpen) {
                    val delta = dragStartY - e.rawY
                    if (delta > 100 && e.rawY < height * 0.8f && !isAppLibraryOpen) openAppLibrary()
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> if (isEdgeSwipe && !isAppLibraryOpen && !isFolderOpen) {
                    if (e.rawY < height * 0.15f) {
                        val intent = Intent(this, OverlayService::class.java).apply {
                            action = if (e.rawX < width / 2) OverlayService.ACTION_SHOW_PANEL else OverlayService.ACTION_SHOW_CONTROL_CENTER
                        }
                        startService(intent)
                    }
                }
            }
            true
        }
    }

    private fun observeData() {
        lifecycleScope.launch {
            appRepository.apps.collect { apps ->
                totalPages = calculateTotalPages(apps)
                pageIndicator.setTotalPages(totalPages)
                (pagesContainer.adapter as PagesAdapter).submitApps(apps)
            }
            folderRepository.folders.collect { (pagesContainer.adapter as PagesAdapter).submitFolders(it) }
        }
    }

    private fun calculateTotalPages(apps: List<AppInfo>): Int = (apps.count { it.folderId == null } / 20 + 1).coerceAtLeast(1)

    private fun goToPage(page: Int) {
        currentPage = page.coerceIn(0, totalPages - 1)
        pagesContainer.smoothScrollToPosition(currentPage)
        pageIndicator.setCurrentPage(currentPage)
    }

    private fun openAppLibrary() {
        isAppLibraryOpen = true
        liquidGlassRenderer.setLibraryProgress(1f)
        searchBar.animateOpen()
        appLibraryView.animateOpen()
    }

    private fun closeAppLibrary() {
        isAppLibraryOpen = false
        liquidGlassRenderer.setLibraryProgress(0f)
        searchBar.animateClose()
        appLibraryView.animateClose()
    }

    fun openFolder(folder: com.iosuilauncher.data.model.FolderInfo, apps: List<AppInfo>, anchor: View) {
        isFolderOpen = true
        liquidGlassRenderer.setFolderProgress(1f)
        folderView.showFolder(folder, apps, anchor)
    }

    private fun closeFolder() { isFolderOpen = false; liquidGlassRenderer.setFolderProgress(0f); folderView.hideFolder() }

    private fun enterEditMode() {
        isEditMode = true
        jiggleManager.startJiggleAll(getAllIconViews())
        SpringAnimator(SpringConfig.BOUNCY, { liquidGlassRenderer.setParallaxOffset(it) }).start(0f, 0.05f)
    }

    private fun exitEditMode() {
        isEditMode = false
        jiggleManager.stopJiggleAll()
        SpringAnimator(SpringConfig.SMOOTH, { liquidGlassRenderer.setParallaxOffset(it) }).start(liquidGlassRenderer.parallaxOffset, 0f)
        endDragMode()
    }

    private fun getAllIconViews(): List<View> {
        val views = mutableListOf<View>()
        val adapter = pagesContainer.adapter as PagesAdapter
        for (i in 0 until adapter.itemCount) {
            val vh = pagesContainer.findViewHolderForAdapterPosition(i) as? adapter.PageViewHolder
            vh?.itemView?.findViewById<RecyclerView>(R.id.apps_grid)?.let { grid ->
                for (j in 0 until grid.childCount) {
                    grid.getChildAt(j)?.let { views.add(it) }
                }
            }
        }
        dockView.getDockIconViews()?.forEach { views.add(it) }
        return views
    }

    private var draggedApp: AppInfo? = null
    private var dragView: View? = null
    private var dragStartX = 0f
    private var dragStartY = 0f

    private fun startDragMode(app: AppInfo, anchor: View) {
        if (draggedApp != null) return
        draggedApp = app
        dragStartX = anchor.x + anchor.width / 2f
        dragStartY = anchor.y + anchor.height / 2f

        dragView = layoutInflater.inflate(R.layout.view_drag_ghost, null)
        dragView!!.findViewById<TextView>(R.id.drag_label).text = app.label
        val params = FrameLayout.LayoutParams(FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT)
        params.gravity = android.view.Gravity.TOP or android.view.Gravity.START
        addContentView(dragView!!, params)

        // Spring animation for drag ghost appearance
        dragView!!.alpha = 0f
        dragView!!.scaleX = 0.8f
        dragView!!.scaleY = 0.8f
        SpringAnimator(SpringConfig.BOUNCY, { dragView!!.alpha = it }).start(0f, 1f)
        SpringAnimator(SpringConfig.BOUNCY, { dragView!!.scaleX = it }).start(0.8f, 1.1f)
        SpringAnimator(SpringConfig.BOUNCY, { dragView!!.scaleY = it }).start(0.8f, 1.1f)

        // Haptic feedback
        performHapticFeedback(android.view.HapticFeedbackConstants.LONG_PRESS)
    }

    override fun onTouchEvent(e: MotionEvent): Boolean {
        if (draggedApp != null && dragView != null) {
            when (e.action) {
                MotionEvent.ACTION_MOVE -> {
                    // Spring-follow finger
                    SpringAnimator(SpringConfig.DRAG, { dragView!!.x = it }).start(dragView!!.x, e.rawX - dragView!!.width / 2)
                    SpringAnimator(SpringConfig.DRAG, { dragView!!.y = it }).start(dragView!!.y, e.rawY - dragView!!.height / 2)
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> endDragMode()
            }
            return true
        }
        return super.onTouchEvent(e)
    }

    private fun endDragMode() {
        if (dragView != null) {
            SpringAnimator(SpringConfig.SMOOTH, { dragView!!.alpha = it }).start(dragView!!.alpha, 0f)
            SpringAnimator(SpringConfig.BOUNCY, { dragView!!.scaleX = it }).start(dragView!!.scaleX, 0.8f)
            SpringAnimator(SpringConfig.BOUNCY, { dragView!!.scaleY = it }).start(dragView!!.scaleY, 0.8f).onEnd {
                dragView?.let { removeView(it) }
                dragView = null
                draggedApp = null
            }
        }
    }

    private fun launchApp(packageName: String) {
        lifecycleScope.launch { appRepository.launchApp(packageName) }
    }

    private fun startTimeUpdater() {
        lifecycleScope.launch(Dispatchers.Main) {
            while (true) {
                val time = java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault()).format(java.util.Date())
                val intent = Intent(this@LauncherActivity, OverlayService::class.java).apply {
                    action = OverlayService.ACTION_UPDATE_STATUS_BAR
                    putExtra("time", time); putExtra("battery", 100); putExtra("signal", 4); putExtra("wifi", true); putExtra("bluetooth", true)
                }
                startService(intent)
                kotlinx.coroutines.delay(60000)
            }
        }
    }

    private fun hideSystemUI() {
        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or View.SYSTEM_UI_FLAG_LAYOUT_STABLE or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_FULLSCREEN
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) { super.onWindowFocusChanged(hasFocus); if (hasFocus) hideSystemUI() }

    private fun isPointInLibrary(e: MotionEvent?): Boolean = e?.let { appLibraryView.isPointInView(it.rawX, it.rawY) } ?: false

    inner class PagesAdapter : RecyclerView.Adapter<PagesAdapter.PageViewHolder>() {
        private var apps = emptyList<AppInfo>()
        private var folders = emptyList<com.iosuilauncher.data.model.FolderInfo>()

        fun submitApps(a: List<AppInfo>) { apps = a; notifyDataSetChanged() }
        fun submitFolders(f: List<com.iosuilauncher.data.model.FolderInfo>) { folders = f; notifyDataSetChanged() }

        override fun onCreateViewHolder(p: android.view.ViewGroup, vt: Int) = PageViewHolder(layoutInflater.inflate(R.layout.item_page, p, false))
        override fun onBindViewHolder(h: PageViewHolder, pos: Int) { h.bind(apps, folders, pos) }
        override fun getItemCount(): Int = totalPages

        inner class PageViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            private val grid = itemView.findViewById<RecyclerView>(R.id.apps_grid)
            fun bind(allApps: List<AppInfo>, allFolders: List<com.iosuilauncher.data.model.FolderInfo>, pageIndex: Int) {
                val pageApps = allApps.filter { it.pageIndex == pageIndex && it.folderId == null }
                val pageFolders = allFolders.filter { it.pageIndex == pageIndex }
                grid.layoutManager = GridLayoutManager(context, 4)
                grid.adapter = PageGridAdapter(pageApps, pageFolders)
            }
        }
    }

    inner class PageGridAdapter(private val apps: List<AppInfo>, private val folders: List<com.iosuilauncher.data.model.FolderInfo>) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {
        override fun getItemViewType(pos: Int) = if (pos < apps.size) 0 else 1
        override fun onCreateViewHolder(p: android.view.ViewGroup, vt: Int) = if (vt == 0) AppViewHolder(layoutInflater.inflate(R.layout.item_app_icon, p, false), false) else AppViewHolder(layoutInflater.inflate(R.layout.item_folder, p, false), true)
        override fun onBindViewHolder(h: RecyclerView.ViewHolder, pos: Int) { (h as AppViewHolder).bind(if (pos < apps.size) apps[pos] else folders[pos - apps.size]) }
        override fun getItemCount() = apps.size + folders.size

        inner class AppViewHolder(itemView: View, isFolder: Boolean) : RecyclerView.ViewHolder(itemView) {
            private val icon = itemView.findViewById<android.widget.ImageView>(R.id.app_icon)
            private val label = itemView.findViewById<TextView>(R.id.app_label)
            fun bind(app: AppInfo) {
                label.text = app.label
                icon.setImageResource(if (isFolder) R.drawable.ic_folder else R.drawable.ic_app_placeholder)
                itemView.setOnClickListener { if (isFolder) { openFolder(app as com.iosuilauncher.data.model.FolderInfo, appRepository.getAppsInFolderSync((app as com.iosuilauncher.data.model.FolderInfo).id), itemView) } else launchApp(app.packageName) }
                itemView.setOnLongClickListener { if (!isEditMode) { enterEditMode(); startDragMode(app, itemView) } else { startDragMode(app, itemView) }; true }
            }
        }
    }
}