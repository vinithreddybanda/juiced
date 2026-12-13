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
    Dark("Dark")
}

enum class AccentPalette(
    val label: String,
    val accent: Color,
    val soft: Color,
    val tertiary: Color
) {
    VibrantLight("Apple Music", Color(0xFFFA2D48), Color(0xFFFA2D48), Color(0xFFFA2D48)),
    VibrantDark("Apple Music", Color(0xFFFF375F), Color(0xFFFF375F), Color(0xFFFF375F))
}

data class JuicedColors(
    val background: Color,
    val text: Color,
    val secondaryText: Color,
    val sheet: Color,
    val outline: Color,
    val accent: Color,
    val accentSecondary: Color,
    val accentTertiary: Color,
    val isDark: Boolean
)

val LocalJuicedColors = staticCompositionLocalOf {
    JuicedColors(
        background = Color.Black,
        text = Color.White,
        secondaryText = Color(0xFF8E8E93),
        sheet = Color(0xFF1C1C1E),
        outline = Color(0xFF38383A),
        accent = Color(0xFFFF375F),
        accentSecondary = Color(0xFFFF375F),
        accentTertiary = Color(0xFFFF375F),
        isDark = true
    )
}

@Composable
fun JuicedTheme(
    palette: AccentPalette,
    mode: ThemeMode,
    content: @Composable () -> Unit
) {
    val colors = if (mode == ThemeMode.Dark) {
        JuicedColors(
            background = Color.Black,
            text = Color.White,
            secondaryText = Color(0xFF8E8E93),
            sheet = Color(0xFF1C1C1E),
            outline = Color(0xFF38383A),
            accent = Color(0xFFFF375F),
            accentSecondary = Color(0xFFFF375F),
            accentTertiary = Color(0xFFFF375F),
            isDark = true
        )
    } else {
        JuicedColors(
            background = Color.White,
            text = Color(0xFF111111),
            secondaryText = Color(0xFF8E8E93),
            sheet = Color(0xFFF2F2F7),
            outline = Color(0xFFD1D1D6),
            accent = Color(0xFFFA2D48),
            accentSecondary = Color(0xFFFA2D48),
            accentTertiary = Color(0xFFFA2D48),
            isDark = false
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
