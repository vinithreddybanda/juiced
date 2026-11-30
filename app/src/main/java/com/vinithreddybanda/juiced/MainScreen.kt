package com.vinithreddybanda.juiced

import android.os.Build
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.sin
import com.vinithreddybanda.juiced.backdrop.backdrops.layerBackdrop

private enum class JuicedTab { Home, Library, Search, Charts, Account }

@Composable
fun MainScreen(
    selectedTab: Int,
    onTabSelected: (Int) -> Unit,
    palette: AccentPalette,
    themeMode: ThemeMode,
    onThemeModeChanged: (ThemeMode) -> Unit
) {
    var showAppearance by remember { mutableStateOf(false) }
    val activePalette = when (themeMode) {
        ThemeMode.Light -> AccentPalette.MonochromeLight
        ThemeMode.Dark -> AccentPalette.MonochromeDark
        ThemeMode.Song -> palette
    }
    val colors = LocalJuicedColors.current
    val backdrop = rememberJuicedBackdrop()
    val backdropModifier = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        Modifier.layerBackdrop(backdrop)
    } else Modifier

    Box(Modifier.fillMaxSize().background(colors.background)) {
        Atmosphere(activePalette, themeMode == ThemeMode.Song)

        // The captured source deliberately excludes glass controls. This prevents
        // recursive sampling and lets the dock sample the scrolling page beneath it.
        Column(
            Modifier.fillMaxSize()
                .then(backdropModifier)
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp)
        ) {
            Box(
                Modifier.fillMaxWidth().padding(top = 10.dp, bottom = 12.dp).height(44.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                BasicText(
                    "juiced",
                    style = TextStyle(
                        color = colors.text,
                        fontSize = 27.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-1.5).sp
                    )
                )
            }

            AnimatedContent(
                targetState = selectedTab,
                transitionSpec = {
                    (fadeIn(tween(260)) + slideInHorizontally(
                        animationSpec = spring(dampingRatio = 0.9f, stiffness = 360f),
                        initialOffsetX = { it / 14 }
                    )).togetherWith(
                        fadeOut(tween(150)) + slideOutHorizontally(
                            animationSpec = spring(dampingRatio = 1f, stiffness = 420f),
                            targetOffsetX = { -it / 22 }
                        )
                    )
                },
                label = "ios-root-navigation",
                modifier = Modifier.weight(1f)
            ) { tab ->
                when (tab) {
                    0 -> HomePage(activePalette)
                    1 -> LibraryPage(activePalette)
                    2 -> SearchPage(activePalette)
                    3 -> ChartsPage(activePalette)
                    else -> AccountPage(activePalette, themeMode, onThemeModeChanged)
                }
            }
            Spacer(Modifier.height(68.dp))
        }

        CompositionLocalProvider(LocalJuicedBackdrop provides backdrop) {
            Column(
                Modifier.fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp)
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(top = 10.dp, bottom = 12.dp).height(44.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.End
                ) {
                    GlassIconButton(
                        kind = IconKind.Tune,
                        description = "Appearance",
                        colors = colors,
                        onClick = { showAppearance = true }
                    )
                }
                Spacer(Modifier.weight(1f))
                GlassDock(
                    selectedTab = selectedTab,
                    onTabSelected = onTabSelected,
                    palette = activePalette,
                    colors = colors
                )
                Spacer(Modifier.height(6.dp))
            }

            if (showAppearance) {
                AppearanceSheet(
                    themeMode = themeMode,
                    onThemeModeChanged = onThemeModeChanged,
                    onDismiss = { showAppearance = false }
                )
            }
        }
    }
}

@Composable
private fun Atmosphere(palette: AccentPalette, darkMode: Boolean) {
    if (!darkMode) return
    val motion = rememberInfiniteTransition(label = "ambient-motion")
    val drift by motion.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(11000)),
        label = "ambient-drift"
    )
    Canvas(Modifier.fillMaxSize()) {
        val tint = palette.accent
        val radius = size.minDimension * .76f
        drawCircle(
            Brush.radialGradient(
                listOf(tint.copy(alpha = if (darkMode) .13f else .10f), Color.Transparent),
                center = Offset(size.width * (.82f - drift * .12f), size.height * .20f),
                radius = radius
            ),
            radius = radius,
            center = Offset(size.width * (.82f - drift * .12f), size.height * .20f)
        )
        drawCircle(
            Brush.radialGradient(
                listOf(palette.soft.copy(alpha = if (darkMode) .11f else .07f), Color.Transparent),
                center = Offset(size.width * (.08f + drift * .10f), size.height * .82f),
                radius = radius * .82f
            ),
            radius = radius * .82f,
            center = Offset(size.width * (.08f + drift * .10f), size.height * .82f)
        )
    }
}

@Composable
private fun HomePage(palette: AccentPalette) {
    val colors = LocalJuicedColors.current
    val scroll = rememberScrollState()
    Column(
        Modifier.fillMaxSize().verticalScroll(scroll).padding(top = 20.dp, bottom = 20.dp)
    ) {
        BasicText(
            "A little more",
            style = TextStyle(color = colors.text, fontSize = 39.sp, lineHeight = 43.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-2.1).sp)
        )
        BasicText(
            "you in every note.",
            style = TextStyle(color = palette.accent, fontSize = 39.sp, lineHeight = 43.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-2.1).sp)
        )
        Spacer(Modifier.height(13.dp))
        BasicText(
            "Your music. Your mood. Your own frequency.",
            style = TextStyle(color = colors.secondaryText, fontSize = 14.sp, lineHeight = 21.sp)
        )
        Spacer(Modifier.height(24.dp))

        GlassSurface(
            colors = colors,
            modifier = Modifier.fillMaxWidth().height(212.dp),
            radius = 28.dp,
            tint = palette.accent.copy(alpha = if (colors.isDark) .055f else .10f)
        ) {
            SoundArtwork(palette, colors.isDark, Modifier.fillMaxSize())
        }

        Spacer(Modifier.height(22.dp))
        BasicText(
            "Your sound, your space.",
            style = TextStyle(color = colors.text, fontSize = 21.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-.5).sp)
        )
        Spacer(Modifier.height(8.dp))
        BasicText(
            "A quieter place for louder feelings. Your music will find its way here when a source is connected.",
            style = TextStyle(color = colors.secondaryText, fontSize = 14.sp, lineHeight = 22.sp)
        )
    }
}

@Composable
private fun SoundArtwork(palette: AccentPalette, darkMode: Boolean, modifier: Modifier = Modifier) {
    val motion = rememberInfiniteTransition(label = "sound-art")
    val phase by motion.animateFloat(0f, (2f * PI).toFloat(), infiniteRepeatable(tween(7200)), label = "wave-phase")
    Canvas(modifier) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val base = minOf(size.width, size.height) * .28f
        for (i in 0..3) {
            val r = base + i * 19.dp.toPx()
            drawCircle(
                color = palette.accent.copy(alpha = .11f - i * .018f),
                radius = r,
                center = center,
                style = Stroke(width = 1.dp.toPx())
            )
        }
        drawCircle(
            Brush.radialGradient(
                listOf(palette.accent.copy(alpha = if (darkMode) .38f else .28f), palette.soft.copy(alpha = .10f), Color.Transparent),
                center,
                base * 1.9f
            ),
            radius = base * 1.9f,
            center = center
        )
        val wave = Path()
        val amplitude = 15.dp.toPx()
        val width = size.width * .64f
        val left = center.x - width / 2f
        for (step in 0..100) {
            val x = left + width * step / 100f
            val normalized = step / 100f
            val envelope = sin(normalized * PI).toFloat()
            val y = center.y + sin(normalized * 5.2 * PI + phase).toFloat() * amplitude * envelope
            if (step == 0) wave.moveTo(x, y) else wave.lineTo(x, y)
        }
        drawPath(wave, palette.accent.copy(alpha = .88f), style = Stroke(width = 2.dp.toPx()))
    }
}

@Composable
private fun LibraryPage(palette: AccentPalette) {
    EmptyExperience(
        title = "Your library",
        subtitle = "The music you keep close, all in one place.",
        message = "Nothing saved yet",
        symbol = IconKind.Library,
        palette = palette
    )
}

@Composable
private fun ChartsPage(palette: AccentPalette) {
    EmptyExperience(
        title = "Your listening story",
        subtitle = "Your moments, patterns and favourites will take shape here.",
        message = "Your story starts with a song",
        symbol = IconKind.Chart,
        palette = palette
    )
}

@Composable
private fun EmptyExperience(
    title: String,
    subtitle: String,
    message: String,
    symbol: IconKind,
    palette: AccentPalette
) {
    val colors = LocalJuicedColors.current
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(top = 26.dp)) {
        BasicText(title, style = TextStyle(color = colors.text, fontSize = 35.sp, lineHeight = 40.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-1.6).sp))
        Spacer(Modifier.height(10.dp))
        BasicText(subtitle, style = TextStyle(color = colors.secondaryText, fontSize = 14.sp, lineHeight = 21.sp))
        Spacer(Modifier.height(30.dp))
        Box(
            Modifier.fillMaxWidth().height(250.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(Modifier.size(180.dp)) {
                drawCircle(palette.accent.copy(alpha = .07f), radius = size.minDimension * .48f)
                drawCircle(palette.accent.copy(alpha = .12f), radius = size.minDimension * .36f, style = Stroke(width = 1.dp.toPx()))
                drawCircle(palette.accent.copy(alpha = .22f), radius = size.minDimension * .24f, style = Stroke(width = 1.dp.toPx()))
            }
            IconGlyph(symbol, palette.accent.copy(alpha = .88f), Modifier.size(34.dp))
        }
        Spacer(Modifier.height(20.dp))
        BasicText(message, modifier = Modifier.fillMaxWidth(), style = TextStyle(color = colors.text, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center))
        Spacer(Modifier.height(8.dp))
        BasicText("This space is intentionally empty until you add music.", modifier = Modifier.fillMaxWidth(), style = TextStyle(color = colors.secondaryText, fontSize = 13.sp, textAlign = TextAlign.Center))
    }
}

@Composable
private fun SearchPage(palette: AccentPalette) {
    val colors = LocalJuicedColors.current
    var query by remember { mutableStateOf("") }
    Column(Modifier.fillMaxSize().padding(top = 38.dp)) {
        BasicText("Find your", style = TextStyle(color = colors.text, fontSize = 38.sp, lineHeight = 42.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-1.8).sp))
        BasicText("frequency.", style = TextStyle(color = palette.accent, fontSize = 38.sp, lineHeight = 42.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-1.8).sp))
        Spacer(Modifier.height(26.dp))
        GlassSurface(
            colors = colors,
            modifier = Modifier.fillMaxWidth().height(58.dp),
            radius = 22.dp
        ) {
            Row(Modifier.fillMaxSize().padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                IconGlyph(IconKind.Search, colors.secondaryText, Modifier.size(19.dp))
                Spacer(Modifier.width(12.dp))
                BasicTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    cursorBrush = SolidColor(palette.accent),
                    textStyle = TextStyle(color = colors.text, fontSize = 15.sp),
                    decorationBox = { inner ->
                        if (query.isEmpty()) {
                            BasicText("Tracks, artists, albums...", style = TextStyle(color = colors.secondaryText, fontSize = 15.sp))
                        }
                        inner()
                    }
                )
                if (query.isNotEmpty()) {
                    BasicText(
                        "×",
                        modifier = Modifier.clip(CircleShape).clickable { query = "" }.padding(horizontal = 7.dp, vertical = 2.dp),
                        style = TextStyle(color = colors.secondaryText, fontSize = 22.sp)
                    )
                }
            }
        }
        Spacer(Modifier.height(24.dp))
        BasicText(
            if (query.isBlank()) "Search is waiting for a music source." else "No music source is connected yet.",
            style = TextStyle(color = colors.secondaryText, fontSize = 13.sp)
        )
    }
}

@Composable
private fun AccountPage(
    palette: AccentPalette,
    themeMode: ThemeMode,
    onThemeModeChanged: (ThemeMode) -> Unit
) {
    val colors = LocalJuicedColors.current
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(top = 26.dp, bottom = 18.dp)) {
        BasicText("Your space", style = TextStyle(color = colors.text, fontSize = 37.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-1.7).sp))
        Spacer(Modifier.height(8.dp))
        BasicText("Make it feel like yours.", style = TextStyle(color = colors.secondaryText, fontSize = 14.sp))
        Spacer(Modifier.height(32.dp))
        GlassSurface(colors, Modifier.fillMaxWidth(), radius = 26.dp, contentPadding = 18.dp) {
            Column {
                BasicText("Appearance", style = TextStyle(color = colors.text, fontSize = 18.sp, fontWeight = FontWeight.SemiBold))
                Spacer(Modifier.height(18.dp))
                ThemeMode.entries.forEachIndexed { index, mode ->
                    Row(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
                            .clickable { onThemeModeChanged(mode) }
                            .padding(vertical = 12.dp, horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        BasicText(mode.label, modifier = Modifier.weight(1f), style = TextStyle(color = colors.text, fontSize = 15.sp))
                        if (themeMode == mode) {
                            Box(Modifier.size(20.dp).clip(CircleShape).background(palette.accent), contentAlignment = Alignment.Center) {
                                BasicText("✓", style = TextStyle(color = if (mode == ThemeMode.Light) Color.White else Color.Black, fontSize = 12.sp, fontWeight = FontWeight.Bold))
                            }
                        } else {
                            Box(Modifier.size(20.dp).border(1.dp, colors.secondaryText.copy(alpha = .5f), CircleShape))
                        }
                    }
                    if (index != ThemeMode.entries.lastIndex) Spacer(Modifier.height(2.dp))
                }
                Spacer(Modifier.height(8.dp))
                BasicText(
                    "Song Dynamic picks its accent from the active track artwork when playback is connected.",
                    style = TextStyle(color = colors.secondaryText, fontSize = 12.sp, lineHeight = 18.sp)
                )
            }
        }
        Spacer(Modifier.height(22.dp))
        BasicText("A quieter place for louder feelings.", style = TextStyle(color = colors.secondaryText, fontSize = 13.sp))
    }
}

@Composable
private fun IosToggle(checked: Boolean, accent: Color, onCheckedChange: (Boolean) -> Unit) {
    val position by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (checked) 1f else 0f,
        animationSpec = spring(dampingRatio = .82f, stiffness = 620f),
        label = "toggle-position"
    )
    val trackColor = if (checked) accent else LocalJuicedColors.current.secondaryText.copy(alpha = .32f)
    Box(
        Modifier.width(51.dp).height(31.dp).clip(CircleShape)
            .background(trackColor)
            .clickable { onCheckedChange(!checked) }
            .padding(2.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            Modifier.offset(x = 20.dp * position)
                .size(27.dp).clip(CircleShape)
                .background(Color.White)
                .graphicsLayer {
                    shadowElevation = 2.5.dp.toPx()
                    shape = CircleShape
                    clip = true
                }
        )
    }
}

@Composable
private fun GlassDock(
    selectedTab: Int,
    onTabSelected: (Int) -> Unit,
    palette: AccentPalette,
    colors: JuicedColors
) {
    val haptics = LocalHapticFeedback.current
    BoxWithConstraints(Modifier.fillMaxWidth().height(64.dp)) {
        val tabWidth = maxWidth / 5
        val indicatorOffset by animateDpAsState(
            targetValue = tabWidth * selectedTab + (tabWidth - 42.dp) / 2,
            animationSpec = spring(dampingRatio = .78f, stiffness = 460f),
            label = "dock-indicator"
        )
        GlassSurface(
            colors = colors,
            modifier = Modifier.fillMaxSize(),
            radius = 25.dp,
            tint = palette.accent.copy(alpha = if (colors.isDark) .035f else .02f)
        ) {}
        Box(
            Modifier.offset(x = indicatorOffset)
                .align(Alignment.CenterStart)
                .size(42.dp)
                .graphicsLayer { shadowElevation = 7.dp.toPx() }
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        listOf(
                            palette.accent.copy(alpha = if (colors.isDark) .25f else .15f),
                            palette.accent.copy(alpha = if (colors.isDark) .10f else .055f)
                        )
                    )
                )
                .border(1.dp, palette.accent.copy(alpha = .24f), CircleShape)
        )
        Row(
            Modifier.fillMaxSize().padding(horizontal = 3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(5) { index ->
                val iconScale by androidx.compose.animation.core.animateFloatAsState(
                    targetValue = if (selectedTab == index) 1.12f else 1f,
                    animationSpec = spring(dampingRatio = .72f, stiffness = 520f),
                    label = "dock-icon-scale-$index"
                )
                Box(
                    Modifier.weight(1f).fillMaxHeight(),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        Modifier.size(44.dp).clip(CircleShape).clickable {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onTabSelected(index)
                        },
                        contentAlignment = Alignment.Center
                    ) {
                        IconGlyph(
                            kind = when (index) {
                                0 -> IconKind.Home
                                1 -> IconKind.Library
                                2 -> IconKind.Search
                                3 -> IconKind.Chart
                                else -> IconKind.Account
                            },
                            color = if (selectedTab == index) palette.accent else colors.secondaryText.copy(alpha = .82f),
                            modifier = Modifier.graphicsLayer {
                                scaleX = iconScale
                                scaleY = iconScale
                            }.size(21.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GlassIconButton(
    kind: IconKind,
    description: String,
    colors: JuicedColors,
    onClick: () -> Unit
) {
    GlassSurface(
        colors = colors,
        modifier = Modifier.size(44.dp).clip(CircleShape).clickable(onClick = onClick),
        radius = 24.dp
    ) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            IconGlyph(kind, colors.text, Modifier.size(19.dp))
        }
    }
}

@Composable
private fun GlassSurface(
    colors: JuicedColors,
    modifier: Modifier = Modifier,
    radius: androidx.compose.ui.unit.Dp = 24.dp,
    tint: Color = Color.Transparent,
    contentPadding: androidx.compose.ui.unit.Dp = 0.dp,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(radius)
    val backdrop = LocalJuicedBackdrop.current
    val glassModifier = if (backdrop != null) {
        Modifier.juicedGlass(
            backdrop = backdrop,
            dark = colors.isDark,
            shape = shape,
            tint = tint,
            blurRadius = 20f,
            lensAmount = 0.62f
        )
    } else {
        Modifier.background(
            Brush.verticalGradient(
                listOf(
                    (if (colors.isDark) Color(0xE82A2A2C) else Color(0xF5FFFFFF)),
                    (if (colors.isDark) Color(0xD9161618) else Color(0xFFEDEEF2))
                )
            ),
            shape
        ).then(if (tint.alpha > 0f) Modifier.background(tint, shape) else Modifier)
    }

    Box(
        modifier.then(glassModifier)
            .border(1.dp, if (colors.isDark) Color.White.copy(alpha = .18f) else Color.White.copy(alpha = .76f), shape)
            .padding(contentPadding),
        content = content
    )
}

@Composable
private fun AppearanceSheet(
    themeMode: ThemeMode,
    onThemeModeChanged: (ThemeMode) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = LocalJuicedColors.current
    Box(Modifier.fillMaxSize()) {
        Box(
            Modifier.fillMaxSize().background(Color.Black.copy(alpha = .34f))
                .clickable(onClick = onDismiss)
        )
        var shown by remember { mutableStateOf(false) }
        LaunchedEffect(Unit) { shown = true }
        androidx.compose.animation.AnimatedVisibility(
            visible = shown,
            modifier = Modifier.align(Alignment.BottomCenter),
            enter = androidx.compose.animation.slideInVertically(
                animationSpec = spring(dampingRatio = .86f, stiffness = 360f),
                initialOffsetY = { it }
            ) + fadeIn(tween(180)),
            exit = androidx.compose.animation.slideOutVertically(
                animationSpec = tween(210),
                targetOffsetY = { it }
            ) + fadeOut(tween(160))
        ) {
            GlassSurface(
                colors = colors,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
                radius = 32.dp,
                contentPadding = 24.dp
            ) {
                Column(Modifier.fillMaxWidth().padding(bottom = 18.dp)) {
                    Box(Modifier.align(Alignment.CenterHorizontally).width(38.dp).height(5.dp).clip(CircleShape).background(colors.secondaryText.copy(alpha = .35f)))
                    Spacer(Modifier.height(22.dp))
                    BasicText("Appearance", style = TextStyle(color = colors.text, fontSize = 23.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-.5).sp))
                    Spacer(Modifier.height(14.dp))
                    ThemeMode.entries.forEach { mode ->
                        Row(
                            Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
                                .clickable { onThemeModeChanged(mode) }
                                .padding(vertical = 13.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            BasicText(mode.label, modifier = Modifier.weight(1f), style = TextStyle(color = colors.text, fontSize = 15.sp))
                            if (themeMode == mode) {
                                BasicText("✓", style = TextStyle(color = colors.text, fontSize = 18.sp, fontWeight = FontWeight.SemiBold))
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    BasicText(
                        "Song Dynamic uses the current track artwork when a music source is connected.",
                        style = TextStyle(color = colors.secondaryText, fontSize = 12.sp, lineHeight = 18.sp)
                    )
                }
            }
        }
    }
}

private enum class IconKind { Home, Library, Search, Chart, Account, Tune }

@Composable
private fun IconGlyph(kind: IconKind, color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val s = size.minDimension
        val stroke = Stroke(width = s * .085f, cap = androidx.compose.ui.graphics.StrokeCap.Round, join = androidx.compose.ui.graphics.StrokeJoin.Round)
        val cx = size.width / 2f
        val cy = size.height / 2f
        fun line(x1: Float, y1: Float, x2: Float, y2: Float) {
            drawLine(color, Offset(x1, y1), Offset(x2, y2), stroke.width, cap = stroke.cap)
        }
        when (kind) {
            IconKind.Home -> {
                val p = Path().apply {
                    moveTo(cx - s * .39f, cy - s * .02f)
                    lineTo(cx, cy - s * .36f)
                    lineTo(cx + s * .39f, cy - s * .02f)
                    moveTo(cx - s * .28f, cy - s * .11f)
                    lineTo(cx - s * .28f, cy + s * .34f)
                    lineTo(cx + s * .28f, cy + s * .34f)
                    lineTo(cx + s * .28f, cy - s * .11f)
                    moveTo(cx - s * .07f, cy + s * .34f)
                    lineTo(cx - s * .07f, cy + s * .08f)
                    lineTo(cx + s * .07f, cy + s * .08f)
                    lineTo(cx + s * .07f, cy + s * .34f)
                }
                drawPath(p, color, style = stroke)
            }
            IconKind.Library -> {
                drawRoundRect(color, Offset(cx - s * .36f, cy - s * .34f), androidx.compose.ui.geometry.Size(s * .72f, s * .68f), androidx.compose.ui.geometry.CornerRadius(s * .10f), style = stroke)
                line(cx - s * .12f, cy - s * .32f, cx - s * .12f, cy + s * .31f)
                line(cx + s * .10f, cy - s * .32f, cx + s * .10f, cy + s * .31f)
            }
            IconKind.Search -> {
                drawCircle(color, s * .27f, Offset(cx - s * .07f, cy - s * .08f), style = stroke)
                line(cx + s * .13f, cy + s * .13f, cx + s * .37f, cy + s * .37f)
            }
            IconKind.Chart -> {
                line(cx - s * .36f, cy + s * .35f, cx + s * .36f, cy + s * .35f)
                line(cx - s * .25f, cy + s * .22f, cx - s * .25f, cy - s * .03f)
                line(cx, cy + s * .22f, cx, cy - s * .25f)
                line(cx + s * .25f, cy + s * .22f, cx + s * .25f, cy - s * .39f)
            }
            IconKind.Account -> {
                drawCircle(color, s * .15f, Offset(cx, cy - s * .19f), style = stroke)
                val p = Path().apply {
                    moveTo(cx - s * .35f, cy + s * .34f)
                    cubicTo(cx - s * .32f, cy + s * .03f, cx + s * .32f, cy + s * .03f, cx + s * .35f, cy + s * .34f)
                }
                drawPath(p, color, style = stroke)
            }
            IconKind.Tune -> {
                line(cx - s * .34f, cy - s * .25f, cx + s * .34f, cy - s * .25f)
                line(cx - s * .34f, cy, cx + s * .34f, cy)
                line(cx - s * .34f, cy + s * .25f, cx + s * .34f, cy + s * .25f)
                drawCircle(color, s * .10f, Offset(cx - s * .10f, cy - s * .25f))
                drawCircle(color, s * .10f, Offset(cx + s * .18f, cy))
                drawCircle(color, s * .10f, Offset(cx - s * .20f, cy + s * .25f))
            }
        }
    }
}
