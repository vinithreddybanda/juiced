package com.vinithreddybanda.juiced

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

enum class AccentPalette(val label: String, val accent: Color, val soft: Color) {
    Mint("Mint", Color(0xFF8DE0BE), Color(0xFF245C4A)),
    Violet("Violet", Color(0xFFC4AEFF), Color(0xFF514079)),
    Amber("Amber", Color(0xFFFFC78B), Color(0xFF704A29))
}

@Composable
fun JuicedTheme(
    palette: AccentPalette,
    darkTheme: Boolean,
    content: @Composable () -> Unit
) {
    val scheme = if (darkTheme) {
        darkColorScheme(
            primary = palette.accent,
            onPrimary = Color(0xFF102019),
            secondary = palette.soft,
            background = Color(0xFF090D0C),
            surface = Color(0xFF111816),
            surfaceVariant = Color(0xFF1A2420),
            onBackground = Color(0xFFF0F5F1),
            onSurface = Color(0xFFF0F5F1),
            onSurfaceVariant = Color(0xFFA3B0A9),
            outline = Color(0xFF34433C)
        )
    } else {
        lightColorScheme(
            primary = palette.soft,
            onPrimary = Color.White,
            secondary = palette.accent,
            background = Color(0xFFF3F7F4),
            surface = Color(0xFFFAFCFA),
            surfaceVariant = Color(0xFFE8F0EB),
            onBackground = Color(0xFF17211B),
            onSurface = Color(0xFF17211B),
            onSurfaceVariant = Color(0xFF68776E),
            outline = Color(0xFFD3DED7)
        )
    }
    MaterialTheme(colorScheme = scheme, content = content)
}
