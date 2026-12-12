package com.vinithreddybanda.juiced.liquid.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.LayoutDirection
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
    modifier: Modifier = Modifier
) {
    val isDark = isSystemInDarkTheme()
    val isLtr = LocalLayoutDirection.current == LayoutDirection.Ltr
    val density = LocalDensity.current
    val accentColor = if (isDark) Color(0xFF30D158) else Color(0xFF34C759)
    val trackColor = if (isDark) Color(0xFF787880).copy(alpha = 0.36f) else Color(0xFF787878).copy(alpha = 0.20f)
    val travel = 20.dp
    val travelPx = with(density) { travel.toPx() }

    var dragProgress by remember { mutableFloatStateOf(if (selected()) 1f else 0f) }
    var isDragging by remember { mutableStateOf(false) }

    LaunchedEffect(selected()) {
        if (!isDragging) dragProgress = if (selected()) 1f else 0f
    }

    val targetProgress = if (isDragging) dragProgress else if (selected()) 1f else 0f
    val animatedProgress by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = spring(dampingRatio = 0.84f, stiffness = 620f),
        label = "liquid-toggle-position"
    )

    val dragState = rememberDraggableState { delta ->
        val direction = if (isLtr) 1f else -1f
        dragProgress = (dragProgress + direction * delta / travelPx).coerceIn(0f, 1f)
    }

    Box(
        modifier.size(64.dp, 40.dp)
            .toggleable(
                value = selected(),
                role = Role.Switch,
                onValueChange = onSelect
            )
            .draggable(
                state = dragState,
                orientation = Orientation.Horizontal,
                onDragStarted = {
                    isDragging = true
                    dragProgress = if (selected()) 1f else 0f
                },
                onDragStopped = {
                    val next = dragProgress >= 0.5f
                    isDragging = false
                    if (next != selected()) onSelect(next)
                }
            ),
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            Modifier.align(Alignment.Center)
                .size(64.dp, 28.dp)
                .drawBehind {
                    val color = lerp(trackColor, accentColor, animatedProgress)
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
            Modifier.offset(x = if (isLtr) 2.dp + travel * animatedProgress else -(2.dp + travel * animatedProgress))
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
