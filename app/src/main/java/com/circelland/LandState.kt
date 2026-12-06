package com.example.circelland

import android.os.Handler
import android.os.Looper
import androidx.compose.runtime.mutableStateOf

enum class IslandMode {
    IDLE,
    MUSIC
}

object LandState {
    val mode = mutableStateOf(IslandMode.IDLE)
    val musicInfo = mutableStateOf(MusicInfo())
    val isManuallyCollapsed = mutableStateOf(false)
    val isVisible = mutableStateOf(false)

    // Tampilan
    val glassAlpha = mutableStateOf(LandPreferences.DEFAULT_GLASS_ALPHA)
    val borderAlpha = mutableStateOf(LandPreferences.DEFAULT_BORDER_ALPHA)
    val islandColor = mutableStateOf(LandPreferences.DEFAULT_COLOR)
    val islandColorBottom = mutableStateOf(LandPreferences.DEFAULT_COLOR)
    val useGradient = mutableStateOf(false)

    private val handler = Handler(Looper.getMainLooper())
    private var hideRunnable: Runnable? = null
    private var collapseRunnable: Runnable? = null // <-- Timer baru untuk mengecilkan

    private const val IDLE_HIDE_DELAY_MS = 5_000L
    private const val PAUSE_HIDE_DELAY_MS = 3_000L
    private const val AUTO_COLLAPSE_DELAY_MS = 5_000L // <-- Waktu tunggu sebelum mengecil (5 detik)

    // ==================== VISIBILITY ====================
    fun showIsland() {
        isVisible.value = true
        cancelHideTimer()
        resetCollapseTimer() // Reset timer setiap kali ada interaksi baru
    }

    fun hideIsland() {
        isVisible.value = false
        cancelHideTimer()
        cancelCollapseTimer()
    }

    private fun scheduleHide(delayMs: Long) {
        cancelHideTimer()
        hideRunnable = Runnable {
            if (mode.value == IslandMode.IDLE ||
                (mode.value == IslandMode.MUSIC && !musicInfo.value.isPlaying)) {
                isVisible.value = false
            }
        }
        handler.postDelayed(hideRunnable!!, delayMs)
    }

    private fun cancelHideTimer() {
        hideRunnable?.let { handler.removeCallbacks(it) }
        hideRunnable = null
    }

    // ==================== AUTO COLLAPSE TIMER ====================
    // Fungsi untuk memulai/mengulang timer pengecilan otomatis
    fun resetCollapseTimer() {
        cancelCollapseTimer()
        
        // Hanya jalankan timer jika sedang dalam mode Music dan sedang membesar (tidak di-collapse)
        if (mode.value == IslandMode.MUSIC && !isManuallyCollapsed.value) {
            collapseRunnable = Runnable {
                // Jika waktu habis, ubah status jadi collapsed
                if (!isManuallyCollapsed.value) {
                    isManuallyCollapsed.value = true
                }
            }
            handler.postDelayed(collapseRunnable!!, AUTO_COLLAPSE_DELAY_MS)
        }
    }

    private fun cancelCollapseTimer() {
        collapseRunnable?.let { handler.removeCallbacks(it) }
        collapseRunnable = null
    }

    // ==================== MUSIC ====================
    fun updateMusic(info: MusicInfo) {
        musicInfo.value = info
        mode.value = if (info.isPlaying && !info.isEmpty) {
            IslandMode.MUSIC
        } else {
            if (info.isEmpty) {
                isManuallyCollapsed.value = false
                IslandMode.IDLE
            } else {
                IslandMode.MUSIC
            }
        }

        if (info.isPlaying && !info.isEmpty) {
            showIsland()
        } else if (!info.isEmpty) {
            scheduleHide(PAUSE_HIDE_DELAY_MS)
        } else {
            scheduleHide(IDLE_HIDE_DELAY_MS)
        }
    }

    // ==================== MANUAL COLLAPSE ====================
    fun toggleCollapse() {
        isManuallyCollapsed.value = !isManuallyCollapsed.value
        showIsland()
        
        // Jika baru di-expand manual, jalankan lagi timer-nya
        if (!isManuallyCollapsed.value) {
            resetCollapseTimer()
        }
    }

    fun shouldShowCollapsed(): Boolean {
        return isManuallyCollapsed.value && mode.value == IslandMode.MUSIC
    }

    // ==================== RESET ====================
    fun reset() {
        mode.value = IslandMode.IDLE
        musicInfo.value = MusicInfo()
        isManuallyCollapsed.value = false
        cancelCollapseTimer()
        scheduleHide(IDLE_HIDE_DELAY_MS)
    }
}
