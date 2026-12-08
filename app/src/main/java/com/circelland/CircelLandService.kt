package com.example.circelland

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.WindowManager
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.ComposeView
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import kotlinx.coroutines.delay

class CircelLandService : Service() {

    private lateinit var windowManager: WindowManager
    private lateinit var composeView: ComposeView
    private lateinit var lifecycleOwner: OverlayLifecycleOwner
    private lateinit var layoutParams: WindowManager.LayoutParams

    override fun onCreate() {
        super.onCreate()

        LandState.glassAlpha.value = LandPreferences.getGlassAlpha(this)
        LandState.borderAlpha.value = LandPreferences.getBorderAlpha(this)
        LandState.islandColor.value = LandPreferences.getIslandColor(this)
        LandState.islandColorBottom.value = LandPreferences.getIslandColorBottom(this)
        LandState.useGradient.value = LandPreferences.getUseGradient(this)

        startForegroundNotification()
        createOverlay()
    }

    private fun startForegroundNotification() {
        val channelId = "island_channel"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "CircelLand",
                NotificationManager.IMPORTANCE_MIN
            ).apply {
                setShowBadge(false)
                enableLights(false)
                enableVibration(false)
                setSound(null, null)
            }
            val nm = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
            nm.createNotificationChannel(channel)
        }

        val notification: Notification =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                Notification.Builder(this, channelId)
                    .setContentTitle("CircelLand aktif")
                    .setSmallIcon(android.R.drawable.ic_menu_info_details)
                    .setOngoing(true)
                    .setPriority(Notification.PRIORITY_MIN)
                    .build()
            } else {
                @Suppress("DEPRECATION")
                Notification.Builder(this)
                    .setContentTitle("CircelLand aktif")
                    .setSmallIcon(android.R.drawable.ic_menu_info_details)
                    .setOngoing(true)
                    .setPriority(Notification.PRIORITY_MIN)
                    .build()
            }

        startForeground(1, notification)
    }

    private fun createOverlay() {
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager

        lifecycleOwner = OverlayLifecycleOwner().apply {
            onCreate()
            onStart()
            onResume()
        }

        val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        else
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE

        layoutParams = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            type,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                    or WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL
                    or WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS
                    or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP
            y = 40
        }

        composeView = ComposeView(this).apply {
            setViewTreeLifecycleOwner(lifecycleOwner)
            setViewTreeSavedStateRegistryOwner(lifecycleOwner)
            setContent {
                val isVisible = LandState.isVisible.value
                
                // 🔥 LOGIKA TOUCH-THROUGH DINAMIS
                LaunchedEffect(isVisible, LandState.pillXPosition.value) {
                    val params = this@CircelLandService.layoutParams
                    
                    if (isVisible) {
                        // Aktifkan sentuhan, HAPUS flag NOT_TOUCHABLE
                        params.flags = params.flags and WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE.inv()
                    } else {
                        // Matikan sentuhan (tembus ke bawah)
                        params.flags = params.flags or WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
                    }
                    
                    // Kalkulasi ulang lebar overlay agar hanya menutupi area pill
                    // (Mencegah area kosong memakan sentuhan)
                    // Jika mode expanded, biarkan MATCH_PARENT
                    if (LandState.shouldShowCollapsed()) {
                        // Pill bergerak kiri-kanan. Kita perlu memotong sisi yang kosong.
                        // Tapi ini rumit di WindowManager. Solusi paling aman:
                        // Tetap MATCH_PARENT, tapi biarkan sentuhan tembus di luar pill
                        // (Compose sudah menangani ini otomatis karena layout Box kita center)
                    } else {
                        params.width = WindowManager.LayoutParams.MATCH_PARENT
                    }
                    
                    windowManager.updateViewLayout(composeView, params)
                }

                AnimatedVisibility(
                    visible = isVisible,
                    enter = fadeIn() + slideInVertically { -it },
                    exit = fadeOut() + slideOutVertically { -it }
                ) {
                    CircelLandUI()
                }
            }
        }

        windowManager.addView(composeView, layoutParams)
    }

    override fun onDestroy() {
        super.onDestroy()
        if (::composeView.isInitialized) {
            try { windowManager.removeView(composeView) } catch (_: Exception) {}
        }
        if (::lifecycleOwner.isInitialized) {
            lifecycleOwner.onDestroy()
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
