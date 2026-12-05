package com.iosuilauncher.animation

import android.view.View
import android.view.animation.Animation
import android.view.animation.RotateAnimation
import android.view.animation.ScaleAnimation
import android.view.animation.TranslateAnimation
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Manages iOS-style icon jiggle/wiggle animation when in edit/rearrange mode
 * Each icon gets a unique phase offset for organic, non-synchronized movement
 */
class JiggleManager {
    private val scope = CoroutineScope(Dispatchers.Main)
    private var job: Job? = null
    private var isJiggling = false
    private val views = mutableMapOf<View, JiggleState>()

    data class JiggleState(
        val rotationAnim: Animation,
        val scaleAnim: Animation,
        val translateAnim: Animation,
        val phaseOffset: Float
    )

    /**
     * Start jiggle animation on a view
     */
    fun startJiggle(view: View) {
        if (views.containsKey(view)) return

        val phaseOffset = (Math.random() * 2 * Math.PI).toFloat()

        // Rotation animation (subtle wobble)
        val rotationAnim = RotateAnimation(
            -1.5f, 1.5f,
            Animation.RELATIVE_TO_SELF, 0.5f,
            Animation.RELATIVE_TO_SELF, 0.5f
        ).apply {
            duration = 1000
            repeatCount = Animation.INFINITE
            repeatMode = Animation.REVERSE
            startOffset = (phaseOffset * 1000 / (2 * Math.PI)).toLong()
        }

        // Scale animation (breathing)
        val scaleAnim = ScaleAnimation(
            1f, 1.03f, 1f, 1.03f,
            Animation.RELATIVE_TO_SELF, 0.5f,
            Animation.RELATIVE_TO_SELF, 0.5f
        ).apply {
            duration = 1200
            repeatCount = Animation.INFINITE
            repeatMode = Animation.REVERSE
            startOffset = (phaseOffset * 1000 / (2 * Math.PI) + 200).toLong()
        }

        // Translation animation (subtle drift)
        val translateAnim = TranslateAnimation(
            Animation.RELATIVE_TO_SELF, -0.01f,
            Animation.RELATIVE_TO_SELF, 0.01f,
            Animation.RELATIVE_TO_SELF, -0.005f,
            Animation.RELATIVE_TO_SELF, 0.005f
        ).apply {
            duration = 1500
            repeatCount = Animation.INFINITE
            repeatMode = Animation.REVERSE
            startOffset = (phaseOffset * 1000 / (2 * Math.PI) + 400).toLong()
        }

        val state = JiggleState(rotationAnim, scaleAnim, translateAnim, phaseOffset)
        views[view] = state

        view.startAnimation(rotationAnim)
        view.startAnimation(scaleAnim)
        view.startAnimation(translateAnim)

        // Set elevated Z for floating effect
        view.translationZ = 8f
    }

    /**
     * Stop jiggle animation on a view
     */
    fun stopJiggle(view: View, onComplete: (() -> Unit)? = null) {
        views.remove(view)?.let { state ->
            view.clearAnimation()
            view.translationZ = 0f
            view.rotation = 0f
            view.scaleX = 1f
            view.scaleY = 1f
            view.translationX = 0f
            view.translationY = 0f
            onComplete?.invoke()
        }
    }

    /**
     * Start jiggle on multiple views (staggered)
     */
    fun startJiggleAll(views: List<View>, staggerMs: Long = 50) {
        if (isJiggling) return
        isJiggling = true

        job = scope.launch {
            views.forEachIndexed { index, view ->
                startJiggle(view)
                if (index < views.lastIndex) delay(staggerMs)
            }
        }
    }

    /**
     * Stop all jiggle animations
     */
    fun stopJiggleAll(onComplete: (() -> Unit)? = null) {
        isJiggling = false
        job?.cancel()
        views.keys.forEach { stopJiggle(it) }
        views.clear()
        onComplete?.invoke()
    }

    fun isJiggling(): Boolean = isJiggling
}