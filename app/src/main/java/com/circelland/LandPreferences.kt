package com.example.circelland

import android.content.Context
import android.content.SharedPreferences

object LandPreferences {
    private const val PREFS_NAME = "land_prefs"
    
    // Nilai Default
    const val DEFAULT_COLOR = 0xFF1A1A1A // Hitam elegan
    const val DEFAULT_GLASS_ALPHA = 0.85f
    const val DEFAULT_BORDER_ALPHA = 0.15f

    // Helper untuk SharedPreferences
    private fun getPrefs(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    // ================= GETTER =================
    fun getGlassAlpha(context: Context): Float {
        return getPrefs(context).getFloat("glass_alpha", DEFAULT_GLASS_ALPHA)
    }

    fun getBorderAlpha(context: Context): Float {
        return getPrefs(context).getFloat("border_alpha", DEFAULT_BORDER_ALPHA)
    }

    fun getIslandColor(context: Context): Long {
        return getPrefs(context).getLong("land_color", DEFAULT_COLOR)
    }

    fun getIslandColorBottom(context: Context): Long {
        return getPrefs(context).getLong("land_color_bottom", DEFAULT_COLOR)
    }

    fun getUseGradient(context: Context): Boolean {
        return getPrefs(context).getBoolean("use_gradient", false)
    }

    // ================= SETTER =================
    fun setGlassAlpha(context: Context, value: Float) {
        getPrefs(context).edit().putFloat("glass_alpha", value).apply()
    }

    fun setBorderAlpha(context: Context, value: Float) {
        getPrefs(context).edit().putFloat("border_alpha", value).apply()
    }

    fun setIslandColor(context: Context, value: Long) {
        getPrefs(context).edit().putLong("land_color", value).apply()
    }

    fun setIslandColorBottom(context: Context, value: Long) {
        getPrefs(context).edit().putLong("land_color_bottom", value).apply()
    }

    fun setUseGradient(context: Context, value: Boolean) {
        getPrefs(context).edit().putBoolean("use_gradient", value).apply()
    }

    // ================= RESET =================
    fun resetAll(context: Context) {
        getPrefs(context).edit().clear().apply()
    }

    // ================= DATA CLASS UNTUK PRESET WARNA =================
    data class ColorPreset(val name: String, val color: Long)

    data class GradientPreset(val name: String, val colorTop: Long, val colorBottom: Long)

    // ================= DAFTAR WARNA (PRESET) =================
    val COLOR_PRESETS = listOf(
        ColorPreset("Hitam", 0xFF1A1A1A),
        ColorPreset("Abu Tua", 0xFF2C2C2E),
        ColorPreset("Biru", 0xFF0A84FF),
        ColorPreset("Merah", 0xFFFF3B30),
        ColorPreset("Hijau", 0xFF30D158),
        ColorPreset("Ungu", 0xFF5E5CE6),
        ColorPreset("Oranye", 0xFFFF9500),
        ColorPreset("Pink", 0xFFFF2D55)
    )

    val GRADIENT_PRESETS = listOf(
        GradientPreset("Sunset", 0xFFFF3B30, 0xFFFF9500),
        GradientPreset("Ocean", 0xFF0A84FF, 0xFF30D158),
        GradientPreset("Purple", 0xFF5E5CE6, 0xFFFF2D55),
        GradientPreset("Midnight", 0xFF1A1A1A, 0xFF5E5CE6),
        GradientPreset("Mint", 0xFF30D158, 0xFF0A84FF),
        GradientPreset("Fire", 0xFFFF9500, 0xFFFF3B30)
    )
}
