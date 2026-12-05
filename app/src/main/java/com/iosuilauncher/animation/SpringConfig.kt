package com.iosuilauncher.animation

data class SpringConfig(
    val dampingRatio: Float = 0.8f,    // 0 = bouncy, 1 = critically damped, >1 = overdamped
    val stiffness: Float = 150f,       // Spring stiffness (higher = faster)
    val mass: Float = 1f,              // Mass of the object
    val restVelocityThreshold: Float = 0.01f,
    val restDisplacementThreshold: Float = 0.01f
) {
    companion object {
        // iOS-style presets
        val BOUNCY = SpringConfig(dampingRatio = 0.6f, stiffness = 180f, mass = 1f)
        val SMOOTH = SpringConfig(dampingRatio = 0.85f, stiffness = 150f, mass = 1f)
        val SNAPPY = SpringConfig(dampingRatio = 0.9f, stiffness = 200f, mass = 1f)
        val GENTLE = SpringConfig(dampingRatio = 1f, stiffness = 120f, mass = 1f)
        val JIGGLE = SpringConfig(dampingRatio = 0.4f, stiffness = 100f, mass = 0.8f)
        val DRAG = SpringConfig(dampingRatio = 0.7f, stiffness = 300f, mass = 1.2f)
    }
}