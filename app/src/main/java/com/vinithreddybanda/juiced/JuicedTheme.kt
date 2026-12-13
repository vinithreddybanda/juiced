package com.vinithreddybanda.juiced

import android.app.Activity
import android.graphics.Typeface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.foundation.text.BasicText as FoundationBasicText
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.LocalContext
import androidx.core.view.WindowCompat

enum class ThemeMode(val label: String) {
    Light("Light"),
    Dark("Dark")
}

enum class AccentPalette(val label: String, val accent: Color, val soft: Color) {
    MonochromeLight("Monochrome", Color(0xFF17181B), Color(0xFF73757D)),
    MonochromeDark("Monochrome", Color(0xFFF5F5F7), Color(0xFF96979E))
}

data class JuicedColors(
    val background: Color,
    val text: Color,
    val secondaryText: Color,
    val sheet: Color,
    val outline: Color,
    val isDark: Boolean
)

val LocalJuicedInterBold = staticCompositionLocalOf<FontFamily> { error("Inter Bold font was not provided") }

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
            secondaryText = Color(0xFFA6A7AE),
            sheet = Color(0xFF1B1C21),
            outline = Color(0xFF34363D),
            isDark = true
        )
        ThemeMode.Light -> JuicedColors(
            background = Color(0xFFF4F5F7),
            text = Color(0xFF17181B),
            secondaryText = Color(0xFF62646D),
            sheet = Color(0xFFFFFFFF),
            outline = Color(0xFFDCDDE2),
            isDark = false
        )
    }
    val context = LocalContext.current
    val interBoldFamily = remember(context) {
        val typeface = Typeface.Builder(context.assets, "fonts/Inter[opsz,wght].ttf")
            .setFontVariationSettings("'wght' 700, 'opsz' 14")
            .build()
        FontFamily(typeface)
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
    CompositionLocalProvider(
        LocalJuicedColors provides colors,
        LocalJuicedInterBold provides interBoldFamily,
        content = content
    )
}


@Composable
internal fun juicedBoldStyle(style: TextStyle): TextStyle {
    return style.copy(
        fontFamily = LocalJuicedInterBold.current,
        fontWeight = FontWeight.Bold
    )
}

@Composable
internal fun JuicedText(
    text: String,
    modifier: Modifier = Modifier,
    maxLines: Int = Int.MAX_VALUE,
    style: TextStyle = TextStyle.Default
) {
    FoundationBasicText(
        text = text,
        modifier = modifier,
        maxLines = maxLines,
        style = juicedBoldStyle(style)
    )
}
