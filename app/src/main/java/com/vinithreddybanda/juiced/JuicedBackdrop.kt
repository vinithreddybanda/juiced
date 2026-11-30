package com.vinithreddybanda.juiced

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.drawRoundRect
import androidx.compose.ui.unit.dp
import com.vinithreddybanda.juiced.backdrop.BackdropEffectScope
import com.vinithreddybanda.juiced.backdrop.backdrops.LayerBackdrop
import com.vinithreddybanda.juiced.backdrop.backdrops.rememberLayerBackdrop
import com.vinithreddybanda.juiced.backdrop.drawBackdrop
import com.vinithreddybanda.juiced.backdrop.effects.blur
import com.vinithreddybanda.juiced.backdrop.effects.colorControls
import com.vinithreddybanda.juiced.backdrop.effects.lens
import com.vinithreddybanda.juiced.backdrop.highlight.Highlight
import com.vinithreddybanda.juiced.backdrop.highlight.HighlightStyle
import com.vinithreddybanda.juiced.backdrop.shadow.Shadow

@Composable
fun rememberJuicedBackdrop(): LayerBackdrop = rememberLayerBackdrop()

fun Modifier.juicedGlass(
    backdrop: LayerBackdrop,
    dark: Boolean,
    shape: CornerBasedShape = RoundedCornerShape(26.dp),
    tint: Color = Color.Transparent,
    blurRadius: Float = 22f,
    lensAmount: Float = 0.62f,
): Modifier {
    val base = if (dark) Color(0xB91A211E) else Color(0xBFFFFFFF)
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
        return clip(shape)
            .background(base)
            .background(tint.copy(alpha = tint.alpha.coerceIn(0f, 0.22f)))
    }

    return drawBackdrop(
        backdrop = backdrop,
        shape = { shape },
        effects = {
            colorControls(saturation = 1.22f)
            blur(blurRadius.dp.toPx())
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                lens(
                    refractionHeight = 15.dp.toPx(),
                    refractionAmount = lensAmount * 15.dp.toPx(),
                    depthEffect = true,
                )
            }
        },
        highlight = {
            Highlight(
                width = 0.8.dp,
                blurRadius = 1.2.dp,
                style = HighlightStyle.Default(
                    color = Color.White.copy(alpha = if (dark) 0.36f else 0.72f),
                    angle = 250f,
                    falloff = 1.2f,
                ),
            )
        },
        shadow = { Shadow.Default },
        onDrawSurface = {
            drawRoundRect(color = base, cornerRadius = androidx.compose.ui.geometry.CornerRadius(26.dp.toPx()))
            if (tint.alpha > 0f) {
                drawRoundRect(
                    color = tint.copy(alpha = tint.alpha.coerceIn(0f, 0.22f)),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(26.dp.toPx()),
                )
            }
        },
        backdropScale = 0.72f,
    )
}
