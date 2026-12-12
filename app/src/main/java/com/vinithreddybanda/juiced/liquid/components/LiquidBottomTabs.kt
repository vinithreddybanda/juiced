package com.vinithreddybanda.juiced.liquid.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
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
import androidx.compose.ui.input.pointer.pointerInput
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
    dark: Boolean = isSystemInDarkTheme(),
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit
) {
    if (tabsCount <= 0) return

    val isDark = dark
    val containerColor = if (isDark) Color(0x99121214) else Color(0x99FAFAFC)
    val puckColor = if (isDark) Color(0x2EFFFFFF) else Color(0x33000000)
    val isLtr = LocalLayoutDirection.current == LayoutDirection.Ltr
    val density = LocalDensity.current
    val edgePaddingPx = with(density) { 4.dp.toPx() }
    val selectedIndex = selectedTabIndex().coerceIn(0, tabsCount - 1)

    var dragPosition by remember(tabsCount) { mutableFloatStateOf(selectedIndex.toFloat()) }
    var isDragging by remember(tabsCount) { mutableStateOf(false) }

    val animatedPosition by animateFloatAsState(
        targetValue = selectedIndex.toFloat(),
        animationSpec = spring(dampingRatio = 0.86f, stiffness = 680f),
        label = "dock-selection"
    )

    LaunchedEffect(selectedIndex) {
        if (!isDragging) dragPosition = selectedIndex.toFloat()
    }

    val displayedPosition = if (isDragging) dragPosition else animatedPosition

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(64.dp)
            .pointerInput(tabsCount, selectedIndex, isLtr) {
                val widthPx = size.width.toFloat()
                val tabWidthPx = ((widthPx - edgePaddingPx * 2f) / tabsCount).coerceAtLeast(1f)
                detectHorizontalDragGestures(
                    onDragStart = { start ->
                        isDragging = true
                        val x = if (isLtr) start.x else widthPx - start.x
                        dragPosition = ((x - edgePaddingPx) / tabWidthPx)
                            .coerceIn(0f, (tabsCount - 1).toFloat())
                    },
                    onHorizontalDrag = { change, _ ->
                        change.consume()
                        val x = if (isLtr) change.position.x else widthPx - change.position.x
                        dragPosition = ((x - edgePaddingPx) / tabWidthPx)
                            .coerceIn(0f, (tabsCount - 1).toFloat())
                    },
                    onDragEnd = {
                        val destination = dragPosition.roundToInt().coerceIn(0, tabsCount - 1)
                        isDragging = false
                        dragPosition = destination.toFloat()
                        if (destination != selectedIndex) onTabSelected(destination)
                    },
                    onDragCancel = {
                        isDragging = false
                        dragPosition = selectedIndex.toFloat()
                    }
                )
            },
        contentAlignment = Alignment.CenterStart
    ) {
        val tabWidth = (maxWidth - 8.dp) / tabsCount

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
            Modifier.fillMaxSize().padding(horizontal = 4.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            content = content
        )
    }
}
