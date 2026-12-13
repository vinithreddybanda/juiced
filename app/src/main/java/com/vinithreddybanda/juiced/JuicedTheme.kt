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
    VibrantLight(
        "Aurora",
        Color(0xFF7047E8),
        Color(0xFFFF5F9A),
        Color(0xFF16B8CF)
    ),
    VibrantDark(
        "Aurora",
        Color(0xFFB38AFF),
        Color(0xFFFF78AE),
        Color(0xFF63E4D1)
    )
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
        background = Color(0xFF0D0A18),
        text = Color(0xFFFFFFFF),
        secondaryText = Color(0xFFB7A8D1),
        sheet = Color(0xFF1B1230),
        outline = Color(0xFF44305F),
        accent = Color(0xFFB38AFF),
        accentSecondary = Color(0xFFFF78AE),
        accentTertiary = Color(0xFF63E4D1),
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
            background = Color(0xFF0D0A18),
            text = Color(0xFFFFFFFF),
            secondaryText = Color(0xFFB7A8D1),
            sheet = Color(0xFF1B1230),
            outline = Color(0xFF44305F),
            accent = palette.accent,
            accentSecondary = palette.soft,
            accentTertiary = palette.tertiary,
            isDark = true
        )
        ThemeMode.Light -> JuicedColors(
            background = Color(0xFFF7F2FF),
            text = Color(0xFF211432),
            secondaryText = Color(0xFF725F88),
            sheet = Color(0xFFFFFCFF),
            outline = Color(0xFFE3D3FF),
            accent = palette.accent,
            accentSecondary = palette.soft,
            accentTertiary = palette.tertiary,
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
