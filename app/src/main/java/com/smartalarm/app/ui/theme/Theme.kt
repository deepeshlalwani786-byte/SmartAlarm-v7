package com.smartalarm.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

enum class AccentTheme(val label: String, val primary: Color, val secondary: Color) {
    ELECTRIC_CORAL("Electric Coral", Color(0xFFFF6B57), Color(0xFFFF9E80)),
    HYPER_CYAN("Hyper Cyan", Color(0xFF00E5FF), Color(0xFF84FFFF)),
    NEON_MINT("Neon Mint", Color(0xFF00E676), Color(0xFFB9F6CA)),
    ULTRA_VIOLET("Ultra Violet", Color(0xFFB388FF), Color(0xFFD1C4E9)),
    SOLAR_GOLD("Solar Gold", Color(0xFFFFD54F), Color(0xFFFFE57F)),
    OBSIDIAN_TITANIUM("Obsidian Titanium", Color(0xFF90A4AE), Color(0xFFCFD8DC))
}

@Composable
fun SmartAlarmTheme(
    accent: AccentTheme = AccentTheme.HYPER_CYAN,
    content: @Composable () -> Unit
) {
    val scheme = darkColorScheme(
        primary = accent.primary,
        secondary = accent.secondary,
        background = Color(0xFF0B0F17),
        surface = Color(0xFF131A26),
        onPrimary = Color(0xFF070A0F),
        onBackground = Color(0xFFF3F6FA),
        onSurface = Color(0xFFF3F6FA)
    )
    MaterialTheme(colorScheme = scheme, content = content)
}
