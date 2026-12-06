# ============================================
# PROGUARD RULES untuk CircelLand
# ============================================

# Jangan obfuscate data class (untuk state)
-keep class com.example.circelland.IslandState { *; }
-keep class com.example.circelland.IslandMode { *; }
-keep class com.example.circelland.MusicInfo { *; }
-keep class com.example.circelland.Song { *; }

# Keep service (WAJIB — kalau tidak, service mati)
-keep class com.example.circelland.CircelLandService { *; }
-keep class com.example.circelland.OverlayLifecycleOwner { *; }

# Keep MusicManager (WAJIB — agar ExoPlayer tidak crash)
-keep class com.example.circelland.MusicManager { *; }

# ============================================
# COMPOSE
# ============================================
-keep class androidx.compose.** { *; }
-keep class androidx.compose.runtime.** { *; }
-dontwarn androidx.compose.**

# ============================================
# KOTLIN
# ============================================
-keep class kotlin.Metadata { *; }
-dontwarn kotlin.**

# ============================================
# COROUTINES
# ============================================
-keepclassmembers class kotlinx.coroutines.** {
    volatile <fields>;
}
-dontwarn kotlinx.coroutines.**

# ============================================
# MEDIA3 / EXOPLAYER (WAJIB untuk pemutar musik)
# ============================================
-keep class androidx.media3.** { *; }
-dontwarn androidx.media3.**
-keep class com.google.common.** { *; }
-dontwarn com.google.common.**

# ============================================
# ANDROID
# ============================================
-keep public class * extends android.app.Service
-keep public class * extends android.content.BroadcastReceiver
-keep public class * extends android.app.Activity

# Keep native method
-keepclasseswithmembernames class * {
    native <methods>;
}

# Keep View (untuk inflate dari XML)
-keep public class * extends android.view.View {
    public <init>(android.content.Context);
    public <init>(android.content.Context, android.util.AttributeSet);
    public <init>(android.content.Context, android.util.AttributeSet, int);
}

# Keep enum
-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# Keep Parcelable
-keepclassmembers class * implements android.os.Parcelable {
    public static final android.os.Parcelable$Creator CREATOR;
}

# ============================================
# REMOVE LOG (opsional — hemat ruang)
# ============================================
-assumenosideeffects class android.util.Log {
    public static *** d(...);
    public static *** v(...);
    public static *** i(...);
}

# ============================================
# JANGAN WARN
# ============================================
-dontwarn org.jetbrains.annotations.**
-dontwarn javax.annotation.**
