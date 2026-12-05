package com.iosuilauncher.overlay

import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.util.Log
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.WindowManager
import android.widget.FrameLayout
import com.iosuilauncher.island.DynamicIslandView
import com.iosuilauncher.lockscreen.LockScreenOverlayView
import com.iosuilauncher.notification.NotificationPanelView
import com.iosuilauncher.controlcenter.ControlCenterView
import com.iosuilauncher.statusbar.StatusBarOverlayView
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class OverlayService : Service() {

    private var windowManager: WindowManager? = null
    private val views = mutableListOf<View>()
    private val params = mutableListOf<WindowManager.LayoutParams>()

    @Inject lateinit var dynamicIslandView: DynamicIslandView
    @Inject lateinit var notificationPanelView: NotificationPanelView
    @Inject lateinit var controlCenterView: ControlCenterView
    @Inject lateinit var lockScreenOverlayView: LockScreenOverlayView
    @Inject lateinit var statusBarOverlayView: StatusBarOverlayView

    override fun onCreate() {
        super.onCreate()
        Log.d("OverlayService", "Service created")
        initWindowManager()
        initViews()
        addOverlays()
    }

    private fun initWindowManager() {
        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager
    }

    private fun initViews() {
        val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            WindowManager.LayoutParams.TYPE_PHONE
        }

        // Dynamic Island
        dynamicIslandView.apply {
            params.add(WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                type,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT
            ).apply {
                gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
                y = 12
            })
            views.add(this)
        }

        // Notification Panel
        notificationPanelView.apply {
            params.add(WindowManager.LayoutParams(
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.MATCH_PARENT,
                type,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH,
                PixelFormat.TRANSLUCENT
            ).apply { gravity = Gravity.TOP })
            views.add(this)
        }

        // Control Center
        controlCenterView.apply {
            params.add(WindowManager.LayoutParams(
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.MATCH_PARENT,
                type,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH,
                PixelFormat.TRANSLUCENT
            ).apply { gravity = Gravity.BOTTOM })
            views.add(this)
        }

        // Lock Screen Overlay
        lockScreenOverlayView.apply {
            params.add(WindowManager.LayoutParams(
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.MATCH_PARENT,
                type,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON or WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON,
                PixelFormat.TRANSLUCENT
            ).apply { gravity = Gravity.TOP })
            views.add(this)
        }

        // Status Bar Overlay
        statusBarOverlayView.apply {
            params.add(WindowManager.LayoutParams(
                WindowManager.LayoutParams.MATCH_PARENT,
                48,
                type,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT
            ).apply { gravity = Gravity.TOP })
            views.add(this)
        }

        // Initial visibility
        notificationPanelView.visibility = View.GONE
        controlCenterView.visibility = View.GONE
        lockScreenOverlayView.visibility = View.GONE
    }

    private fun addOverlays() {
        views.forEachIndexed { index, view ->
            try { windowManager?.addView(view, params[index]) } catch (e: Exception) { Log.e("OverlayService", "Failed to add view $index", e) }
        }
    }

    // Public API
    fun showNotificationPanel() { notificationPanelView.apply { visibility = View.VISIBLE; animateOpen() } }
    fun hideNotificationPanel() { notificationPanelView.animateClose { visibility = View.GONE } }
    fun toggleNotificationPanel() { if (notificationPanelView.visibility == View.VISIBLE) hideNotificationPanel() else showNotificationPanel() }

    fun showControlCenter() { controlCenterView.apply { visibility = View.VISIBLE; animateOpen() } }
    fun hideControlCenter() { controlCenterView.animateClose { visibility = View.GONE } }
    fun toggleControlCenter() { if (controlCenterView.visibility == View.VISIBLE) hideControlCenter() else showControlCenter() }

    fun showLockScreen() { lockScreenOverlayView.apply { visibility = View.VISIBLE; animateIn() } }
    fun hideLockScreen() { lockScreenOverlayView.animateOut { visibility = View.GONE } }

    fun updateDynamicIsland(state: DynamicIslandView.IslandState) = dynamicIslandView.updateState(state)
    fun updateStatusBar(time: String, battery: Int, signal: Int, wifi: Boolean, bluetooth: Boolean) = statusBarOverlayView.updateStatus(time, battery, signal, wifi, bluetooth)

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        views.forEach { try { windowManager?.removeView(it) } catch (e: Exception) {} }
        super.onDestroy()
        Log.d("OverlayService", "Service destroyed")
    }

    companion object {
        const val ACTION_SHOW_PANEL = "com.iosuilauncher.ACTION_SHOW_PANEL"
        const val ACTION_HIDE_PANEL = "com.iosuilauncher.ACTION_HIDE_PANEL"
        const val ACTION_TOGGLE_PANEL = "com.iosuilauncher.ACTION_TOGGLE_PANEL"
        const val ACTION_SHOW_CONTROL_CENTER = "com.iosuilauncher.ACTION_SHOW_CONTROL_CENTER"
        const val ACTION_HIDE_CONTROL_CENTER = "com.iosuilauncher.ACTION_HIDE_CONTROL_CENTER"
        const val ACTION_TOGGLE_CONTROL_CENTER = "com.iosuilauncher.ACTION_TOGGLE_CONTROL_CENTER"
        const val ACTION_SHOW_LOCK_SCREEN = "com.iosuilauncher.ACTION_SHOW_LOCK_SCREEN"
        const val ACTION_HIDE_LOCK_SCREEN = "com.iosuilauncher.ACTION_HIDE_LOCK_SCREEN"
        const val ACTION_UPDATE_ISLAND = "com.iosuilauncher.ACTION_UPDATE_ISLAND"
        const val ACTION_UPDATE_STATUS_BAR = "com.iosuilauncher.ACTION_UPDATE_STATUS_BAR"
    }
}