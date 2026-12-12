package com.vinithreddybanda.juiced.liquid.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import com.kyant.backdrop.highlight.Highlight
import com.kyant.backdrop.shadow.InnerShadow
import com.kyant.backdrop.shadow.Shadow
import com.kyant.shapes.Capsule
import kotlin.math.roundToInt

@Composable
fun LiquidBottomTabs(
    selectedTabIndex: () -> Int,
    onTabSelected: (index: Int) -> Unit,
    backdrop: Backdrop,
    tabsCount: Int,
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit
) {
    if (tabsCount <= 0) return

    val isDark = isSystemInDarkTheme()
    val containerColor = if (isDark) Color(0x99121214) else Color(0x99FAFAFC)
    val puckColor = if (isDark) Color(0x2EFFFFFF) else Color(0x33000000)
    val isLtr = LocalLayoutDirection.current == LayoutDirection.Ltr

    BoxWithConstraints(
        modifier = modifier.fillMaxWidth().height(64.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        val selectedIndex = selectedTabIndex().coerceIn(0, tabsCount - 1)
        val tabWidth = (maxWidth - 8.dp) / tabsCount
        val tabWidthPx = with(LocalDensity.current) { tabWidth.toPx() }.coerceAtLeast(1f)
        var dragPosition by remember(tabsCount) { mutableFloatStateOf(selectedIndex.toFloat()) }
        var isDragging by remember(tabsCount) { mutableStateOf(false) }

        val animatedPosition by animateFloatAsState(
            targetValue = selectedIndex.toFloat(),
            animationSpec = spring(dampingRatio = 0.82f, stiffness = 520f),
            label = "dock-selection"
        )

        LaunchedEffect(selectedIndex) {
            if (!isDragging) dragPosition = selectedIndex.toFloat()
        }

        val displayedPosition = if (isDragging) dragPosition else animatedPosition
        val dragState = rememberDraggableState { delta ->
            val direction = if (isLtr) 1f else -1f
            dragPosition = (dragPosition + direction * delta / tabWidthPx)
                .coerceIn(0f, (tabsCount - 1).toFloat())
        }

        Box(
            Modifier.fillMaxSize().drawBackdrop(
                backdrop = backdrop,
                shape = { Capsule() },
                effects = {
                    vibrancy()
                    blur(8.dp.toPx())
                    lens(20.dp.toPx(), 22.dp.toPx())
                },
                shadow = {
                    Shadow(radius = 16.dp, color = Color.Black.copy(alpha = if (isDark) 0.24f else 0.10f))
                },
                onDrawSurface = { drawRect(containerColor) }
            )
        )

        val puckOffset = if (isLtr) {
            4.dp + tabWidth * displayedPosition
        } else {
            4.dp + tabWidth * (tabsCount - 1 - displayedPosition)
        }

        Box(
            Modifier.offset(x = puckOffset, y = 4.dp)
                .height(56.dp)
                .fillMaxWidth(tabWidth.value / maxWidth.value)
                .drawBackdrop(
                    backdrop = backdrop,
                    shape = { Capsule() },
                    effects = {
                        vibrancy()
                        blur(3.dp.toPx())
                        lens(10.dp.toPx(), 14.dp.toPx(), chromaticAberration = true)
                    },
                    highlight = { Highlight.Default.copy(alpha = 0.82f, width = 0.8.dp) },
                    shadow = { Shadow(radius = 7.dp, color = Color.Black.copy(alpha = 0.18f)) },
                    innerShadow = { InnerShadow(radius = 3.dp, alpha = 0.32f) },
                    onDrawSurface = { drawRect(puckColor) }
                )
        )

        Row(
            Modifier.fillMaxSize()
                .padding(horizontal = 4.dp, vertical = 4.dp)
                .draggable(
                    state = dragState,
                    orientation = Orientation.Horizontal,
                    onDragStarted = {
                        isDragging = true
                        dragPosition = animatedPosition
                    },
                    onDragStopped = {
                        val destination = dragPosition.roundToInt().coerceIn(0, tabsCount - 1)
                        dragPosition = destination.toFloat()
                        isDragging = false
                        if (destination != selectedIndex) onTabSelected(destination)
                    }
                ),
            verticalAlignment = Alignment.CenterVertically,
            content = content
        )
    }
}
