package com.iosuilauncher.animation

import android.animation.ValueAnimator
import android.view.animation.Interpolator
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.pow
import kotlin.math.sqrt

/**
 * Spring physics animator - mimics iOS CASpringAnimation
 * Supports position, scale, rotation, alpha, and custom properties
 */
class SpringAnimator(
    private val config: SpringConfig = SpringConfig.SMOOTH,
    private val onUpdate: (Float) -> Unit,
    private val onEnd: (() -> Unit)? = null
) {

    private var animator: ValueAnimator? = null
    private var currentValue = 0f
    private var targetValue = 0f
    private var velocity = 0f
    private var isRunning = false

    // Spring physics constants (precomputed)
    private val omega0: Float = sqrt(config.stiffness / config.mass)
    private val zeta: Float = config.dampingRatio
    private val omegaD: Float = omega0 * sqrt(max(0f, 1f - zeta * zeta))
    private val criticalDamping: Float = 2f * sqrt(config.stiffness * config.mass)

    fun start(from: Float, to: Float, initialVelocity: Float = 0f) {
        if (isRunning) animator?.cancel()

        currentValue = from
        targetValue = to
        velocity = initialVelocity
        isRunning = true

        animator = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = computeDuration()
            interpolator = SpringInterpolator(config)
            addUpdateListener { animation ->
                val t = animation.animatedFraction
                currentValue = computePosition(t)
                velocity = computeVelocity(t)
                onUpdate(currentValue)
            }
            addListener(object : android.animation.AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: android.animation.Animator?) {
                    isRunning = false
                    onEnd?.invoke()
                }
                override fun onAnimationCancel(animation: android.animation.Animator?) {
                    isRunning = false
                }
            })
            start()
        }
    }

    fun cancel() {
        animator?.cancel()
        isRunning = false
    }

    private fun computeDuration(): Long {
        // Estimate duration based on spring settling time
        val settlingTime = if (zeta >= 1f) {
            // Overdamped - slower
            4f / (zeta * omega0)
        } else {
            // Underdamped - oscillates
            4f / (zeta * omega0)
        }
        return (settlingTime * 1000).toLong().coerceIn(150, 2000)
    }

    private fun computePosition(t: Float): Float {
        val elapsed = t * computeDuration() / 1000f
        val displacement = targetValue - currentValue

        if (zeta >= 1f) {
            // Overdamped / critically damped
            val beta = omega0 * sqrt(zeta * zeta - 1f)
            val c1 = (velocity + (zeta * omega0 + beta) * displacement) / (2f * beta)
            val c2 = displacement - c1
            return targetValue - (c1 * exp(-(zeta * omega0 - beta) * elapsed) + c2 * exp(-(zeta * omega0 + beta) * elapsed))
        } else {
            // Underdamped (oscillating)
            val envelope = exp(-zeta * omega0 * elapsed)
            val cosTerm = kotlin.math.cos(omegaD * elapsed)
            val sinTerm = kotlin.math.sin(omegaD * elapsed)
            val c1 = displacement
            val c2 = (velocity + zeta * omega0 * displacement) / omegaD
            return targetValue - envelope * (c1 * cosTerm + c2 * sinTerm)
        }
    }

    private fun computeVelocity(t: Float): Float {
        val elapsed = t * computeDuration() / 1000f
        val displacement = targetValue - currentValue

        if (zeta >= 1f) {
            val beta = omega0 * sqrt(zeta * zeta - 1f)
            val c1 = (velocity + (zeta * omega0 + beta) * displacement) / (2f * beta)
            val c2 = displacement - c1
            return -(-c1 * (zeta * omega0 - beta) * exp(-(zeta * omega0 - beta) * elapsed) - c2 * (zeta * omega0 + beta) * exp(-(zeta * omega0 + beta) * elapsed))
        } else {
            val envelope = exp(-zeta * omega0 * elapsed)
            val cosTerm = kotlin.math.cos(omegaD * elapsed)
            val sinTerm = kotlin.math.sin(omegaD * elapsed)
            val c1 = displacement
            val c2 = (velocity + zeta * omega0 * displacement) / omegaD
            return -(-zeta * omega0 * envelope * (c1 * cosTerm + c2 * sinTerm) + envelope * (-c1 * omegaD * sinTerm + c2 * omegaD * cosTerm))
        }
    }
}

/**
 * Spring interpolator for ValueAnimator - provides realistic spring curve
 */
class SpringInterpolator(private val config: SpringConfig) : Interpolator {
    private val omega0 = sqrt(config.stiffness / config.mass)
    private val zeta = config.dampingRatio
    private val omegaD = omega0 * sqrt(max(0f, 1f - zeta * zeta))

    override fun getInterpolation(input: Float): Float {
        if (input <= 0f) return 0f
        if (input >= 1f) return 1f

        val t = input
        if (zeta >= 1f) {
            val beta = omega0 * sqrt(zeta * zeta - 1f)
            val term1 = exp(-(zeta * omega0 - beta) * t)
            val term2 = exp(-(zeta * omega0 + beta) * t)
            return 1f - (term1 + term2) / 2f
        } else {
            val envelope = exp(-zeta * omega0 * t)
            return 1f - envelope * (kotlin.math.cos(omegaD * t) + (zeta * omega0 / omegaD) * kotlin.math.sin(omegaD * t))
        }
    }
}

/**
 * Spring view extension for easy property animation
 */
fun View.springAnimate(
    property: SpringProperty,
    to: Float,
    config: SpringConfig = SpringConfig.SMOOTH,
    onEnd: (() -> Unit)? = null
) {
    val from = property.getter(this)
    SpringAnimator(config, { property.setter(this, it) }, onEnd).start(from, to)
}

sealed class SpringProperty<T> {
    abstract fun getter(view: T): Float
    abstract fun setter(view: T, value: Float)
}

object SpringProperty {
    object TRANSLATION_X : SpringProperty<View>() {
        override fun getter(v: View) = v.translationX
        override fun setter(v: View, value: Float) { v.translationX = value }
    }
    object TRANSLATION_Y : SpringProperty<View>() {
        override fun getter(v: View) = v.translationY
        override fun setter(v: View, value: Float) { v.translationY = value }
    }
    object SCALE_X : SpringProperty<View>() {
        override fun getter(v: View) = v.scaleX
        override fun setter(v: View, value: Float) { v.scaleX = value }
    }
    object SCALE_Y : SpringProperty<View>() {
        override fun getter(v: View) = v.scaleY
        override fun setter(v: View, value: Float) { v.scaleY = value }
    }
    object ROTATION : SpringProperty<View>() {
        override fun getter(v: View) = v.rotation
        override fun setter(v: View, value: Float) { v.rotation = value }
    }
    object ALPHA : SpringProperty<View>() {
        override fun getter(v: View) = v.alpha
        override fun setter(v: View, value: Float) { v.alpha = value }
    }
}