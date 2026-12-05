# Hilt
-keep class dagger.hilt.** { *; }
-keep class * extends dagger.hilt.android.HiltAndroidApp
-keep class * extends dagger.hilt.android.HiltApplication

# Room
-keep class com.iosuilauncher.data.** { *; }

# Serialization
-keep class kotlinx.serialization.** { *; }
-keepclassmembers class * { @kotlinx.serialization.Serializable *; }

# Coil
-keep class coil.** { *; }

# Our overlay services
-keep class com.iosuilauncher.overlay.** { *; }
-keep class com.iosuilauncher.service.** { *; }

# Liquid glass
-keep class com.iosuilauncher.glass.** { *; }

# Dynamic Island
-keep class com.iosuilauncher.island.** { *; }

# Spring animations
-keep class com.iosuilauncher.animation.** { *; }

# Suppress warnings
-dontwarn kotlinx.coroutines.**
-dontwarn dagger.hilt.**
-dontwarn com.google.android.exoplayer2.**