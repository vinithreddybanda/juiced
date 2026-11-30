package com.vinithreddybanda.juiced

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

enum class ThemeMode(val label: String) {
    Light("Light"),
    Dark("Dark"),
    Song("Song Dynamic")
}

enum class AccentPalette(val label: String, val accent: Color, val soft: Color) {
    MonochromeLight("Monochrome", Color(0xFF171717), Color(0xFF777777)),
    MonochromeDark("Monochrome", Color(0xFFF5F5F7), Color(0xFF85858B)),
    Dynamic("Song", Color(0xFF0A84FF), Color(0xFF315F9C))
}

data class JuicedColors(
    val background: Color,
    val text: Color,
    val secondaryText: Color,
    val sheet: Color,
    val outline: Color,
    val isDark: Boolean
)

val LocalJuicedColors = staticCompositionLocalOf {
    JuicedColors(
        background = Color(0xFF000000),
        text = Color(0xFFFFFFFF),
        secondaryText = Color(0xFF8E8E93),
        sheet = Color(0xFF1C1C1E),
        outline = Color(0xFF38383A),
        isDark = true
    )
}

@Composable
fun JuicedTheme(
    palette: AccentPalette,
    mode: ThemeMode,
    content: @Composable () -> Unit
) {
    val colors = when (mode) {
        ThemeMode.Dark -> JuicedColors(
            background = Color(0xFF000000),
            text = Color(0xFFFFFFFF),
            secondaryText = Color(0xFF8E8E93),
            sheet = Color(0xFF1C1C1E),
            outline = Color(0xFF38383A),
            isDark = true
        )
        ThemeMode.Light -> JuicedColors(
            background = Color(0xFFFFFFFF),
            text = Color(0xFF111111),
            secondaryText = Color(0xFF77777D),
            sheet = Color(0xFFF5F5F7),
            outline = Color(0xFFD1D1D6),
            isDark = false
        )
        ThemeMode.Song -> JuicedColors(
            background = if (true) Color(0xFF080A10) else Color(0xFFF7F8FC),
            text = Color(0xFFF5F6FA),
            secondaryText = Color(0xFF9DA4B3),
            sheet = Color(0xFF171B27),
            outline = Color(0xFF343B4C),
            isDark = true
        )
    }
    CompositionLocalProvider(LocalJuicedColors provides colors, content = content)
}
