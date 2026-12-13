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
import com.kyant.backdrop.backdrops.LayerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import com.kyant.backdrop.highlight.Highlight
import com.kyant.backdrop.shadow.InnerShadow
import com.kyant.backdrop.shadow.Shadow

val LocalJuicedBackdrop = staticCompositionLocalOf<LayerBackdrop?> { null }

@Composable
fun rememberJuicedBackdrop(background: Color): LayerBackdrop = rememberLayerBackdrop {
    drawRect(background)
    drawContent()
}

fun Modifier.juicedGlass(
    backdrop: LayerBackdrop,
    dark: Boolean,
    shape: CornerBasedShape = RoundedCornerShape(26.dp),
    tint: Color = Color.Transparent,
    blurRadius: Float = 4f,
    lensAmount: Float = 0.78f,
    chromaticAberration: Boolean = true,
): Modifier {
    val base = if (dark) Color.White.copy(alpha = 0.045f) else Color.Black.copy(alpha = 0.025f)
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
        return clip(shape)
            .background(base)
            .background(tint.copy(alpha = tint.alpha.coerceIn(0f, 0.08f)))
    }

    return drawBackdrop(
        backdrop = backdrop,
        shape = { shape },
        effects = {
            // Backdrop's documented material pipeline: color filter -> blur -> lens.
            vibrancy()
            blur(blurRadius.dp.toPx())
        },
        // Real Backdrop rim lighting. Never replace this with a zero-width stroke.
        highlight = {
            Highlight.Default.copy(
                width = 0.35.dp,
                blurRadius = 1.dp,
                alpha = 0.22f,
            )
        },
        shadow = {
            Shadow(
                radius = 6.dp,
                color = Color.Black.copy(alpha = if (dark) 0.08f else 0.035f),
                alpha = 0.3f,
            )
        },
        innerShadow = {
            InnerShadow(
                radius = 1.dp,
                color = Color.Black.copy(alpha = if (dark) 0.05f else 0.025f),
                alpha = 0.15f,
            )
        },
        onDrawSurface = {
            val outline = shape.createOutline(size, layoutDirection, this)
            drawOutline(outline, base)
            if (tint.alpha > 0f) {
                drawOutline(outline, tint.copy(alpha = tint.alpha.coerceIn(0f, 0.08f)))
            }
        },
    )
}
