package com.vinithreddybanda.juiced

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.unit.dp
import com.vinithreddybanda.juiced.backdrop.backdrops.LayerBackdrop
import com.vinithreddybanda.juiced.backdrop.backdrops.rememberLayerBackdrop
import com.vinithreddybanda.juiced.backdrop.drawBackdrop
import com.vinithreddybanda.juiced.backdrop.effects.blur
import com.vinithreddybanda.juiced.backdrop.effects.colorControls
import com.vinithreddybanda.juiced.backdrop.effects.lens
import com.vinithreddybanda.juiced.backdrop.effects.vibrancy
import com.vinithreddybanda.juiced.backdrop.highlight.Highlight
import com.vinithreddybanda.juiced.backdrop.highlight.HighlightStyle
import com.vinithreddybanda.juiced.backdrop.shadow.InnerShadow
import com.vinithreddybanda.juiced.backdrop.shadow.Shadow

val LocalJuicedBackdrop = staticCompositionLocalOf<LayerBackdrop?> { null }

@Composable
fun rememberJuicedBackdrop(): LayerBackdrop = rememberLayerBackdrop()

fun Modifier.juicedGlass(
    backdrop: LayerBackdrop,
    dark: Boolean,
    shape: CornerBasedShape = RoundedCornerShape(26.dp),
    tint: Color = Color.Transparent,
    blurRadius: Float = 24f,
    lensAmount: Float = 0.78f,
    chromaticAberration: Boolean = true,
    chromaticAberrationAmount: Float = 0.18f,
): Modifier {
    val base = if (dark) Color(0x331A211E) else Color(0x38FFFFFF)
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
        return clip(shape)
            .background(base)
            .background(tint.copy(alpha = tint.alpha.coerceIn(0f, 0.16f)))
    }

    return drawBackdrop(
        backdrop = backdrop,
        shape = { shape },
        effects = {
            // Backdrop's documented material pipeline: color filter -> blur -> lens.
            vibrancy()
            blur(6.dp.toPx())
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                lens(
                    refractionHeight = 12.dp.toPx(),
                    refractionAmount = lensAmount * 18.dp.toPx(),
                    depthEffect = true,
                    chromaticAberration = chromaticAberration,
                    chromaticAberrationAmount =
                        if (chromaticAberration) chromaticAberrationAmount.coerceIn(0f, 1f)
                        else 0f,
                )
            }
        },
        // Real Backdrop rim lighting. Never replace this with a zero-width stroke.
        highlight = {
            Highlight.Default.copy(
                width = 1.15.dp,
                blurRadius = 2.2.dp,
                alpha = 0.82f,
            )
        },
        shadow = {
            Shadow(
                radius = 18.dp,
                color = Color.Black.copy(alpha = if (dark) 0.20f else 0.10f),
                alpha = 0.72f,
            )
        },
        innerShadow = {
            InnerShadow(
                radius = 3.dp,
                color = Color.Black.copy(alpha = if (dark) 0.16f else 0.08f),
                alpha = 0.55f,
            )
        },
        onDrawSurface = {
            val outline = shape.createOutline(size, layoutDirection, this)
            drawOutline(outline, base)
            if (tint.alpha > 0f) {
                drawOutline(outline, tint.copy(alpha = tint.alpha.coerceIn(0f, 0.16f)))
            }
        },
        // Full-resolution sampling matters for crisp refraction and highlights.
        backdropScale = 1f,
    )
}
