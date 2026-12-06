package com.example.circelland

import android.os.Handler
import android.os.Looper
import androidx.compose.runtime.mutableStateOf

enum class IslandMode {
    IDLE,
    MUSIC
}

object IslandState {
    val mode = mutableStateOf(IslandMode.IDLE)
    val musicInfo = mutableStateOf(MusicInfo())
    val isManuallyCollapsed = mutableStateOf(false)
    val isVisible = mutableStateOf(false)

    // Tampilan (Tetap dipertahankan untuk setelan warna)
    val glassAlpha = mutableStateOf(IslandPreferences.DEFAULT_GLASS_ALPHA)
    val borderAlpha = mutableStateOf(IslandPreferences.DEFAULT_BORDER_ALPHA)
    val islandColor = mutableStateOf(IslandPreferences.DEFAULT_COLOR)
    val islandColorBottom = mutableStateOf(IslandPreferences.DEFAULT_COLOR)
    val useGradient = mutableStateOf(false)

    private val handler = Handler(Looper.getMainLooper())
    private var hideRunnable: Runnable? = null

    private const val IDLE_HIDE_DELAY_MS = 5_000L
    private const val PAUSE_HIDE_DELAY_MS = 3_000L

    // ==================== VISIBILITY ====================
    fun showIsland() {
        isVisible.value = true
        cancelHideTimer()
    }

    fun hideIsland() {
        isVisible.value = false
        cancelHideTimer()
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
    }

    fun shouldShowCollapsed(): Boolean {
        return isManuallyCollapsed.value && mode.value == IslandMode.MUSIC
    }

    // ==================== RESET ====================
    fun reset() {
        mode.value = IslandMode.IDLE
        musicInfo.value = MusicInfo()
        isManuallyCollapsed.value = false
        scheduleHide(IDLE_HIDE_DELAY_MS)
    }
}
