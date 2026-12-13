package com.uistb.remote.model

enum class ThemeStyle(val displayName: String, val subtitle: String) {
    LIQUID_GLASS("Liquid Glass", "Apple-inspired translucent glass & ambient depth"),
    NOTHING("Nothing OS", "Monochrome dot-matrix grid & crisp borders"),
    COMPACT("Compact", "Dense one-hand layout with minimal scrolling"),
    CLASSIC("Classic", "Clean Material 3 elevated remote")
}

enum class AppearanceMode(val displayName: String) {
    SYSTEM("System"),
    DARK("Dark"),
    LIGHT("Light")
}

data class AccentPreset(
    val name: String,
    val argb: Long
)

object AccentPresets {
    val ALL = listOf(
        AccentPreset("CARO Sky", 0xFF38BDF8),
        AccentPreset("Nothing Red", 0xFFD71921),
        AccentPreset("Apple Blue", 0xFF0A84FF),
        AccentPreset("Emerald", 0xFF10B981),
        AccentPreset("Violet", 0xFF8B5CF6),
        AccentPreset("Amber", 0xFFF59E0B),
        AccentPreset("Rose", 0xFFF43F5E),
        AccentPreset("Pure Mono", 0xFFE5E7EB)
    )
}

data class AppSettings(
    val themeStyle: ThemeStyle = ThemeStyle.LIQUID_GLASS,
    val appearanceMode: AppearanceMode = AppearanceMode.DARK,
    val accentColorArgb: Long = 0xFF38BDF8,
    val amoledBlack: Boolean = false,
    val highRefreshRate120Fps: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val keepScreenOn: Boolean = true,
    val repeatDelayMs: Long = 130L,
    val repeatPeriodMs: Long = 120L,
    val touchpadSensitivity: Float = 2.0f,
    val host: String = "192.168.254.10",
    val port: Int = 5555
)
