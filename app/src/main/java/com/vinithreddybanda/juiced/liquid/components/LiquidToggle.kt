package com.vinithreddybanda.juiced.liquid.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.lerp
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.highlight.Highlight
import com.kyant.backdrop.shadow.InnerShadow
import com.kyant.backdrop.shadow.Shadow
import com.kyant.shapes.Capsule

@Composable
fun LiquidToggle(
    selected: () -> Boolean,
    onSelect: (Boolean) -> Unit,
    backdrop: Backdrop,
    dark: Boolean = isSystemInDarkTheme(),
    modifier: Modifier = Modifier
) {
    val isDark = dark
    val accentColor = if (isDark) Color(0xFF30D158) else Color(0xFF34C759)
    val trackColor = if (isDark) Color(0xFF787880).copy(alpha = 0.36f) else Color(0xFF787878).copy(alpha = 0.20f)
    val progress by animateFloatAsState(
        targetValue = if (selected()) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.84f, stiffness = 620f),
        label = "liquid-toggle-position"
    )

    Box(
        modifier.size(64.dp, 48.dp).toggleable(
            value = selected(),
            role = Role.Switch,
            onValueChange = onSelect
        ),
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            Modifier.align(Alignment.Center)
                .size(64.dp, 28.dp)
                .drawBehind {
                    val color = lerp(trackColor, accentColor, progress)
                    drawRoundRect(
                        color = color,
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(size.height / 2f)
                    )
                    drawRoundRect(
                        color = Color.White.copy(alpha = if (isDark) 0.10f else 0.30f),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(size.height / 2f),
                        style = Stroke(width = 0.7.dp.toPx())
                    )
                }
        )
        Box(
            Modifier.offset(x = 2.dp + 20.dp * progress)
                .size(40.dp, 24.dp)
                .drawBackdrop(
                    backdrop = backdrop,
                    shape = { Capsule() },
                    effects = {
                        blur(4.dp.toPx())
                        lens(6.dp.toPx(), 8.dp.toPx())
                    },
                    highlight = { Highlight.Ambient.copy(alpha = 0.8f, width = 0.7.dp) },
                    shadow = { Shadow(radius = 4.dp, color = Color.Black.copy(alpha = 0.12f)) },
                    innerShadow = { InnerShadow(radius = 2.dp, alpha = 0.12f) },
                    onDrawSurface = { drawRect(Color.White.copy(alpha = if (isDark) 0.88f else 0.98f)) }
                )
        )
    }
}
