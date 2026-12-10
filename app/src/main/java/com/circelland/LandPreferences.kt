package com.example.circelland

import android.content.Context
import android.content.SharedPreferences

object LandPreferences {
    private const val PREFS_NAME = "land_prefs"
    
    const val DEFAULT_COLOR = 0xFF1A1A1A
    const val DEFAULT_GLASS_ALPHA = 0.85f
    const val DEFAULT_BORDER_ALPHA = 0.15f

    // 🔥 Hanya ada 2 Gaya
    const val PILL_STYLE_CLASSIC = 0
    const val PILL_STYLE_BOT = 1
    const val PILL_STYLE_ROBOT = 2
    const val PILL_STYLE_DOG = 3
    const val PILL_STYLE_HAMSTER = 4
    const val PILL_STYLE_POKEMON = 5
    const val PILL_STYLE_UBUR = 6
    const val PILL_STYLE_KEONG = 7
    const val PILL_STYLE_MEN = 8

    // 🔥 10 Karakter Baru
    const val PILL_STYLE_CRAB = 9
    const val PILL_STYLE_GURITA = 10
    const val PILL_STYLE_CAT = 11
    const val PILL_STYLE_WOLF = 12
    const val PILL_STYLE_BEAR = 13
    const val PILL_STYLE_BEO = 14
    const val PILL_STYLE_BUNGLON = 15
    const val PILL_STYLE_DARA = 16
    const val PILL_STYLE_JEEP = 17
    const val PILL_STYLE_AMBULAN = 18

    const val DEFAULT_PILL_STYLE = PILL_STYLE_CLASSIC

    const val DEFAULT_PILL_STYLE = PILL_STYLE_CLASSIC

    private fun getPrefs(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    fun getGlassAlpha(context: Context): Float = getPrefs(context).getFloat("glass_alpha", DEFAULT_GLASS_ALPHA)
    fun getBorderAlpha(context: Context): Float = getPrefs(context).getFloat("border_alpha", DEFAULT_BORDER_ALPHA)
    fun getIslandColor(context: Context): Long = getPrefs(context).getLong("land_color", DEFAULT_COLOR)
    fun getIslandColorBottom(context: Context): Long = getPrefs(context).getLong("land_color_bottom", DEFAULT_COLOR)
    fun getUseGradient(context: Context): Boolean = getPrefs(context).getBoolean("use_gradient", false)
    
    fun setGlassAlpha(context: Context, value: Float) { getPrefs(context).edit().putFloat("glass_alpha", value).apply() }
    fun setBorderAlpha(context: Context, value: Float) { getPrefs(context).edit().putFloat("border_alpha", value).apply() }
    fun setIslandColor(context: Context, value: Long) { getPrefs(context).edit().putLong("land_color", value).apply() }
    fun setIslandColorBottom(context: Context, value: Long) { getPrefs(context).edit().putLong("land_color_bottom", value).apply() }
    fun setUseGradient(context: Context, value: Boolean) { getPrefs(context).edit().putBoolean("use_gradient", value).apply() }

    fun getPillStyle(context: Context): Int = getPrefs(context).getInt("pill_style", DEFAULT_PILL_STYLE)
    fun setPillStyle(context: Context, style: Int) { getPrefs(context).edit().putInt("pill_style", style).apply() }

    fun resetAll(context: Context) {
        getPrefs(context).edit().clear().apply()
    }

    // Data Class dan List COLOR_PRESETS / GRADIENT_PRESETS tetap sama
    data class ColorPreset(val name: String, val color: Long)
    data class GradientPreset(val name: String, val colorTop: Long, val colorBottom: Long)

    val COLOR_PRESETS = listOf(
        ColorPreset("Hitam", 0xFF1A1A1A), ColorPreset("Abu Tua", 0xFF2C2C2E),
        ColorPreset("Biru", 0xFF0A84FF), ColorPreset("Merah", 0xFFFF3B30),
        ColorPreset("Hijau", 0xFF30D158), ColorPreset("Ungu", 0xFF5E5CE6),
        ColorPreset("Oranye", 0xFFFF9500), ColorPreset("Pink", 0xFFFF2D55)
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
