package com.vinithreddybanda.juiced

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

enum class AccentPalette(val label: String, val accent: Color, val soft: Color) {
    Mint("Mint", Color(0xFF8DE0BE), Color(0xFF245C4A)),
    Violet("Violet", Color(0xFFC4AEFF), Color(0xFF514079)),
    Amber("Amber", Color(0xFFFFC78B), Color(0xFF704A29))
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
        background = Color(0xFF090D0C),
        text = Color(0xFFF0F5F1),
        secondaryText = Color(0xFFA3B0A9),
        sheet = Color(0xFF171E1B),
        outline = Color(0xFF34433C),
        isDark = true
    )
}

@Composable
fun JuicedTheme(
    palette: AccentPalette,
    darkTheme: Boolean,
    content: @Composable () -> Unit
) {
    val colors = if (darkTheme) {
        JuicedColors(
            background = Color(0xFF090D0C),
            text = Color(0xFFF0F5F1),
            secondaryText = Color(0xFFA3B0A9),
            sheet = Color(0xFF171E1B),
            outline = Color(0xFF34433C),
            isDark = true
        )
    } else {
        JuicedColors(
            background = Color(0xFFF3F7F4),
            text = Color(0xFF17211B),
            secondaryText = Color(0xFF68776E),
            sheet = Color(0xFFF9FCFA),
            outline = Color(0xFFD3DED7),
            isDark = false
        )
    }
    CompositionLocalProvider(LocalJuicedColors provides colors, content = content)
}
