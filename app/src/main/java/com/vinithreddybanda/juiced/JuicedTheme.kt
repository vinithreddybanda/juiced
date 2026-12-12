package com.vinithreddybanda.juiced

import android.app.Activity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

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
            background = Color(0xFF101114),
            text = Color(0xFFF5F5F7),
            secondaryText = Color(0xFF96979E),
            sheet = Color(0xFF1B1C21),
            outline = Color(0xFF34363D),
            isDark = true
        )
        ThemeMode.Light -> JuicedColors(
            background = Color(0xFFF4F5F7),
            text = Color(0xFF17181B),
            secondaryText = Color(0xFF73757D),
            sheet = Color(0xFFFFFFFF),
            outline = Color(0xFFDCDDE2),
            isDark = false
        )
        ThemeMode.Song -> JuicedColors(
            background = Color(0xFF111318),
            text = Color(0xFFF5F6F8),
            secondaryText = Color(0xFF9DA1AA),
            sheet = Color(0xFF1C1F26),
            outline = Color(0xFF363A44),
            isDark = true
        )
    }
    val view = LocalView.current
    SideEffect {
        val window = (view.context as? Activity)?.window
        if (window != null) {
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !colors.isDark
            controller.isAppearanceLightNavigationBars = !colors.isDark
        }
    }
    CompositionLocalProvider(LocalJuicedColors provides colors, content = content)
}
