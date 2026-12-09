package com.example.circelland

import android.os.Handler
import android.os.Looper
import androidx.compose.runtime.mutableFloatStateOf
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
    
    // Menyimpan posisi X pill (untuk service agar sentuhan di luar pill tembus)
    val pillXPosition = mutableFloatStateOf(0f)

    // Menyimpan gaya pill yang dipilih (Lensa, Kambing, dll)
    val pillStyle = mutableStateOf(LandPreferences.DEFAULT_PILL_STYLE)

    // Tampilan
    val glassAlpha = mutableStateOf(LandPreferences.DEFAULT_GLASS_ALPHA)
    val borderAlpha = mutableStateOf(LandPreferences.DEFAULT_BORDER_ALPHA)
    val islandColor = mutableStateOf(LandPreferences.DEFAULT_COLOR)
    val islandColorBottom = mutableStateOf(LandPreferences.DEFAULT_COLOR)
    val useGradient = mutableStateOf(false)

    private val handler = Handler(Looper.getMainLooper())
    private var hideRunnable: Runnable? = null
    private var collapseRunnable: Runnable? = null

    private const val IDLE_HIDE_DELAY_MS = 5_000L
    private const val PAUSE_HIDE_DELAY_MS = 3_000L
    private const val AUTO_COLLAPSE_DELAY_MS = 5_000L

    // ==================== VISIBILITY ====================
    fun showIsland() {
        isVisible.value = true
        cancelHideTimer()
        resetCollapseTimer()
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
    fun resetCollapseTimer() {
        cancelCollapseTimer()
        if (mode.value == IslandMode.MUSIC && !isManuallyCollapsed.value) {
            collapseRunnable = Runnable {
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
        hideIsland()
        scheduleHide(IDLE_HIDE_DELAY_MS)
    }
}
