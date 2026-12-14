package com.vinithreddybanda.juiced

import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText as FoundationBasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.selection.toggleable
import androidx.compose.ui.semantics.Role
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.blur
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.collectLatest
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.roundToLong
import com.kyant.backdrop.backdrops.layerBackdrop
import com.composables.sfsymbols.SfRenderingMode
import com.composables.sfsymbols.SfSymbol
import com.composables.sfsymbols.SfSymbolIcon
import com.composables.sfsymbols.SfWeight
import com.vinithreddybanda.juiced.liquid.components.LiquidBottomTab
import com.vinithreddybanda.juiced.liquid.components.LiquidBottomTabs
import com.vinithreddybanda.juiced.liquid.components.LiquidButton
import com.vinithreddybanda.juiced.liquid.components.LiquidSlider
import coil3.compose.AsyncImage
import com.maxrave.common.Config
import com.maxrave.common.MERGING_DATA_TYPE
import com.maxrave.domain.data.model.searchResult.songs.SongsResult
import com.maxrave.domain.data.model.streams.YouTubeWatchEndpoint
import com.maxrave.domain.mediaservice.handler.MediaPlayerHandler
import com.maxrave.domain.mediaservice.handler.PlayerEvent
import com.maxrave.domain.mediaservice.handler.RepeatState
import com.maxrave.domain.mediaservice.handler.SimpleMediaState
import com.maxrave.domain.mediaservice.handler.PlaylistType
import com.maxrave.domain.mediaservice.handler.QueueData
import com.maxrave.domain.repository.SearchRepository
import com.maxrave.domain.repository.StreamRepository
import com.maxrave.domain.utils.Resource
import com.maxrave.domain.utils.isRadioQueueId
import com.maxrave.domain.utils.toTrack
import com.maxrave.domain.utils.toSongEntity
import androidx.compose.foundation.horizontalScroll
import androidx.compose.ui.window.Dialog
import com.maxrave.common.LOCAL_PLAYLIST_ID
import com.maxrave.domain.data.entities.LocalPlaylistEntity
import com.maxrave.domain.data.entities.SongEntity
import com.maxrave.domain.data.model.browse.album.Track
import com.maxrave.domain.data.model.home.Content as HomeContent
import com.maxrave.domain.data.model.home.chart.Chart
import com.maxrave.domain.manager.DataStoreManager
import com.maxrave.domain.data.model.home.HomeItem
import com.maxrave.domain.repository.AlbumRepository
import com.maxrave.domain.repository.ArtistRepository
import com.maxrave.domain.repository.HomeRepository
import com.maxrave.domain.repository.LocalPlaylistRepository
import com.maxrave.domain.repository.SongRepository
import kotlinx.coroutines.flow.first
import com.maxrave.domain.data.model.mood.MoodSection
import com.maxrave.domain.data.model.mood.moodmoments.MoodsMomentObject
import com.maxrave.domain.repository.PlaylistRepository
import com.maxrave.domain.data.model.browse.album.AlbumBrowse
import com.maxrave.domain.data.model.browse.artist.ArtistBrowse
import com.maxrave.domain.data.model.browse.playlist.PlaylistBrowse
import com.maxrave.domain.data.model.searchResult.albums.AlbumsResult
import com.maxrave.domain.data.model.searchResult.artists.ArtistsResult
import com.maxrave.domain.data.model.searchResult.playlists.PlaylistsResult
import org.koin.core.context.GlobalContext


internal fun FoldingDock(
    selectedTab: Int,
    onTabSelected: (Int) -> Unit,
    palette: AccentPalette,
    colors: JuicedColors,
    foldProgress: Float,
    player: (@Composable (Modifier) -> Unit)?
) {
    val progress by animateFloatAsState(
        targetValue = foldProgress.coerceIn(0f, 1f),
        animationSpec = spring(dampingRatio = 0.78f, stiffness = 220f),
        label = "convx-dock-fold"
    )
    Layout(
        modifier = Modifier.fillMaxWidth().clipToBounds(),
        content = {
            Box { GlassDock(selectedTab, onTabSelected, palette, colors) }
            if (player != null) {
                Box { player(Modifier.fillMaxSize()) }
                Box {
                    GlassSurface(
                        colors = colors,
                        modifier = Modifier.size(56.dp).clip(CircleShape)
                            .clickable(onClick = { onTabSelected(selectedTab) }, role = Role.Tab)
                            .semantics { contentDescription = listOf("Home", "Browse", "Search", "Library")[selectedTab.coerceIn(0, 3)] },
                        radius = 28.dp
                    ) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            IconGlyph(
                                when (selectedTab) {
                                    0 -> IconKind.Home
                                    1 -> IconKind.Browse
                                    2 -> IconKind.Search
                                    else -> IconKind.Library
                                },
                                colors.text,
                                Modifier.size(21.dp)
                            )
                        }
                    }
                }
            }
        }
    ) { measurables, constraints ->
        val width = constraints.maxWidth
        val dock = measurables[0].measure(Constraints.fixed(width, 64.dp.roundToPx()))
        if (player == null) {
            layout(width, 64.dp.roundToPx()) { dock.place(0, 0) }
        } else {
            val playerPlaceable = measurables[1].measure(Constraints.fixed(width, 62.dp.roundToPx()))
            val selected = measurables[2].measure(Constraints.fixed(56.dp.roundToPx(), 56.dp.roundToPx()))
            val gap = 10.dp.roundToPx()
            val expandedHeight = 62.dp.roundToPx() + gap + 64.dp.roundToPx()
            val collapsedHeight = 56.dp.roundToPx()
            val height = (expandedHeight + (collapsedHeight - expandedHeight) * progress).roundToInt()
            val playerX = (56.dp.roundToPx() * progress).roundToInt()
            val playerScaleX = ((width - playerX).toFloat() / width.toFloat()).coerceIn(0.01f, 1f)
            val playerScaleY = 1f + (56f / 62f - 1f) * progress
            layout(width, height) {
                playerPlaceable.placeWithLayer(playerX, 0) {
                    scaleX = playerScaleX
                    scaleY = playerScaleY
                    transformOrigin = TransformOrigin(0f, 0f)
                }
                val dockY = ((62.dp.roundToPx() + gap) * (1f - progress)).roundToInt()
                dock.placeWithLayer(0, dockY) {
                    alpha = 1f - progress
                    scaleY = 1f - 0.12f * progress
                    transformOrigin = TransformOrigin(0.5f, 0f)
                }
                val tabWidth = width / 4f
                val selectedStartX = (selectedTab.coerceIn(0, 3) * tabWidth + (tabWidth - selected.width) / 2f)
                val selectedX = (selectedStartX * (1f - progress)).roundToInt()
                selected.placeWithLayer(selectedX, dockY) {
                    alpha = progress
                    scaleX = 0.92f + 0.08f * progress
                    scaleY = 0.92f + 0.08f * progress
                }
            }
        }
    }
}

@Composable
internal fun GlassDock(
    selectedTab: Int,
    onTabSelected: (Int) -> Unit,
    palette: AccentPalette,
    colors: JuicedColors
) {
    val backdrop = LocalJuicedBackdrop.current
    if (backdrop != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        LiquidBottomTabs(
            selectedTabIndex = { selectedTab.coerceIn(0, 3) },
            onTabSelected = onTabSelected,
            backdrop = backdrop,
            tabsCount = 4,
            accentColor = palette.accent,
            dark = colors.isDark,
            modifier = Modifier.fillMaxWidth().height(64.dp)
        ) {
            LiquidBottomTab(
                selected = selectedTab == 0,
                description = "Home",
                onClick = { onTabSelected(0) }
            ) {
                IconGlyph(IconKind.Home, if (selectedTab == 0) colors.text else colors.secondaryText, Modifier.size(19.dp))

            }
            LiquidBottomTab(
                selected = selectedTab == 1,
                description = "Browse",
                onClick = { onTabSelected(1) }
            ) {
                IconGlyph(IconKind.Browse, if (selectedTab == 1) colors.text else colors.secondaryText, Modifier.size(19.dp))

            }
            LiquidBottomTab(
                selected = selectedTab == 2,
                description = "Search",
                onClick = { onTabSelected(2) }
            ) {
                IconGlyph(IconKind.Search, if (selectedTab == 2) colors.text else colors.secondaryText, Modifier.size(19.dp))

            }
            LiquidBottomTab(
                selected = selectedTab == 3,
                description = "Library",
                onClick = { onTabSelected(3) }
            ) {
                IconGlyph(IconKind.Library, if (selectedTab == 3) colors.text else colors.secondaryText, Modifier.size(19.dp))

            }
        }
    } else {
        Row(
            Modifier.fillMaxWidth().height(64.dp)
                .clip(RoundedCornerShape(32.dp))
                .background(if (colors.isDark) Color(0xFF292A30) else Color(0xFFE6E7EB))
                .padding(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            listOf(
                Triple(IconKind.Home, "Home", 0),
                Triple(IconKind.Browse, "Browse", 1),
                Triple(IconKind.Search, "Search", 2),
                Triple(IconKind.Library, "Library", 3)
            ).forEach { (icon, title, index) ->
                Column(
                    Modifier.weight(1f).fillMaxHeight()
                        .clip(CircleShape)
                        .background(if (selectedTab == index) colors.sheet else Color.Transparent)
                        .clickable(onClick = { onTabSelected(index) }, role = Role.Tab)
                        .semantics {
                            contentDescription = title
                            stateDescription = if (selectedTab == index) "Selected" else "Not selected"
                        },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    IconGlyph(icon, if (selectedTab == index) colors.text else colors.secondaryText, Modifier.size(19.dp))

                }
            }
        }
    }
}

@Composable
internal fun GlassIconButton(
    kind: IconKind,
    description: String,
    colors: JuicedColors,
    onClick: () -> Unit
) {
    val backdrop = LocalJuicedBackdrop.current
    if (backdrop != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        LiquidButton(
            onClick = onClick,
            backdrop = backdrop,
            modifier = Modifier.size(48.dp).semantics {
                contentDescription = description
                role = Role.Button
            }
        ) {
            IconGlyph(kind, colors.text, Modifier.size(19.dp))
        }
    } else {
        GlassSurface(
            colors = colors,
            modifier = Modifier.size(48.dp).clip(CircleShape)
                .clickable(onClick = onClick, role = Role.Button)
                .semantics { contentDescription = description },
            radius = 24.dp
        ) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                IconGlyph(kind, colors.text, Modifier.size(19.dp))
            }
        }
    }
}

@Composable
internal fun PlayerActionButton(
    kind: IconKind,
    description: String,
    selected: Boolean? = null,
    colors: JuicedColors,
    accent: Color,
    onClick: () -> Unit
) {
    Box(
        Modifier.size(48.dp).clip(CircleShape)
            .clickable(onClick = onClick, role = Role.Button)
            .semantics {
                contentDescription = description
                if (selected != null) stateDescription = if (selected) "On" else "Off"
            },
        contentAlignment = Alignment.Center
    ) {
        IconGlyph(
            kind,
            if (selected == true) accent else colors.text,
            Modifier.size(19.dp)
        )
    }
}

@Composable
internal fun GlassSurface(
    colors: JuicedColors,
    modifier: Modifier = Modifier,
    radius: androidx.compose.ui.unit.Dp = 24.dp,
    tint: Color = Color.Transparent,
    contentPadding: androidx.compose.ui.unit.Dp = 0.dp,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(radius)
    val backdrop = LocalJuicedBackdrop.current
    val glassModifier = if (backdrop != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        Modifier.juicedGlass(
            backdrop = backdrop,
            dark = colors.isDark,
            shape = shape,
            tint = tint,
            blurRadius = 7f,
            lensAmount = 0.82f
        )
    } else {
        Modifier.background(
            if (colors.isDark) Color.White.copy(alpha = 0.075f) else Color.White.copy(alpha = 0.12f),
            shape
        ).then(if (tint.alpha > 0f) Modifier.background(tint.copy(alpha = tint.alpha.coerceAtMost(0.08f)), shape) else Modifier)
    }

    Box(
        modifier.then(glassModifier).padding(contentPadding),
        content = content
    )
}

@Composable
internal fun AppearanceSheet(
    themeMode: ThemeMode,
    onThemeModeChanged: (ThemeMode) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = LocalJuicedColors.current
    Box(Modifier.fillMaxSize()) {
        Box(
            Modifier.fillMaxSize().background(Color.Black.copy(alpha = .30f))
                .clickable(onClick = onDismiss)
        )
        var shown by remember { mutableStateOf(false) }
        LaunchedEffect(Unit) { shown = true }
        androidx.compose.animation.AnimatedVisibility(
            visible = shown,
            modifier = Modifier.align(Alignment.BottomCenter),
            enter = androidx.compose.animation.slideInVertically(
                animationSpec = spring(dampingRatio = .88f, stiffness = 420f),
                initialOffsetY = { it }
            ) + fadeIn(tween(180)),
            exit = androidx.compose.animation.slideOutVertically(
                animationSpec = tween(190),
                targetOffsetY = { it }
            ) + fadeOut(tween(150))
        ) {
            GlassSurface(
                colors = colors,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 9.dp, vertical = 9.dp),
                radius = 30.dp,
                contentPadding = 21.dp
            ) {
                Column(Modifier.fillMaxWidth().padding(bottom = 4.dp)) {
                    Box(
                        Modifier.align(Alignment.CenterHorizontally).width(38.dp).height(5.dp)
                            .clip(CircleShape).background(colors.secondaryText.copy(alpha = .34f))
                    )
                    Spacer(Modifier.height(19.dp))
                    JuicedText(
                        "Appearance",
                        style = TextStyle(color = colors.text, fontSize = 22.sp, fontWeight = FontWeight.Bold, letterSpacing = (-.55).sp)
                    )
                    Spacer(Modifier.height(5.dp))
                    JuicedText(
                        "A quiet, monochrome interface.",
                        style = TextStyle(color = colors.secondaryText, fontSize = 12.sp)
                    )
                    Spacer(Modifier.height(17.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        ThemeMode.entries.forEach { mode ->
                            val selected = themeMode == mode
                            Box(
                                Modifier.weight(1f).height(88.dp).clip(RoundedCornerShape(19.dp))
                                    .background(
                                        if (selected) colors.text.copy(alpha = if (colors.isDark) .14f else .10f)
                                        else colors.text.copy(alpha = .035f)
                                    )
                                    .clickable { onThemeModeChanged(mode) }
                                    .padding(horizontal = 14.dp, vertical = 13.dp)
                            ) {
                                Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        JuicedText(
                                            mode.label,
                                            modifier = Modifier.weight(1f),
                                            style = TextStyle(color = colors.text, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                        )
                                        if (selected) IconGlyph(IconKind.Check, colors.text, Modifier.size(17.dp))
                                    }
                                    JuicedText(
                                        if (mode == ThemeMode.Light) "Soft, bright surfaces" else "Deep, muted surfaces",
                                        style = TextStyle(color = colors.secondaryText, fontSize = 10.sp)
                                    )
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(15.dp))
                    JuicedText(
                        "MONOCHROME  ·  NO ARTWORK-BASED ACCENTS",
                        style = TextStyle(color = colors.secondaryText, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.05.sp)
                    )
                }
            }
        }
    }
}

@Composable
internal fun SeekTrack(
    progress: Float,
    accent: Color,
    trackColor: Color,
    onSeek: (Float) -> Unit,
    onSeekFinished: () -> Unit,
    onSeekCancelled: () -> Unit = {}
) {
    val latestOnSeek by rememberUpdatedState(onSeek)
    val latestOnSeekFinished by rememberUpdatedState(onSeekFinished)
    val latestOnSeekCancelled by rememberUpdatedState(onSeekCancelled)
    BoxWithConstraints(
        Modifier.fillMaxWidth().height(32.dp)
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val width = size.width.toFloat().coerceAtLeast(1f)
                    val startX = down.position.x
                    var lastX = startX
                    var dragged = false
                    var cancelled = false
                    var pressed = true
                    while (pressed) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id }
                        if (change == null) {
                            cancelled = true
                            pressed = false
                            continue
                        }
                        lastX = change.position.x
                        val horizontalDistance = kotlin.math.abs(lastX - startX)
                        if (horizontalDistance > viewConfiguration.touchSlop) dragged = true
                        if (change.isConsumed && !dragged) cancelled = true
                        if (dragged && !cancelled) {
                            latestOnSeek((lastX / width).coerceIn(0f, 1f))
                            change.consume()
                        }
                        pressed = change.pressed
                    }
                    if (!cancelled) {
                        if (!dragged) latestOnSeek((lastX / width).coerceIn(0f, 1f))
                        latestOnSeekFinished()
                    } else {
                        latestOnSeekCancelled()
                    }
                }
            },
        contentAlignment = Alignment.CenterStart
    ) {
        val clamped = progress.coerceIn(0f, 1f)
        Box(
            Modifier.fillMaxWidth().height(4.dp).clip(CircleShape)
                .background(trackColor)
        )
        Box(
            Modifier.fillMaxWidth(clamped).height(4.dp)
                .clip(CircleShape).background(accent)
        )
        Box(
            Modifier.offset(x = (maxWidth - 12.dp) * clamped)
                .size(12.dp).clip(CircleShape)
                .background(accent)
        )
    }
}

@Composable
internal fun MiniPlayer(
    title: String,
    artist: String,
    artwork: String?,
    isPlaying: Boolean,
    progress: Float,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    colors: JuicedColors,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier
) {
    val backdrop = LocalJuicedBackdrop.current
    GlassSurface(
        colors = colors,
        modifier = modifier.fillMaxWidth().height(62.dp).clip(RoundedCornerShape(19.dp))
            .clickable(onClick = onOpen, role = Role.Button)
            .semantics { contentDescription = "Open Now Playing" },
        radius = 19.dp,
        tint = colors.text.copy(alpha = if (colors.isDark) .025f else .018f),
        contentPadding = 6.dp
    ) {
        Box(Modifier.fillMaxSize()) {
            Row(
                Modifier.fillMaxSize().padding(bottom = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AsyncImage(
                    model = artwork,
                    contentDescription = title,
                    modifier = Modifier.size(36.dp).clip(RoundedCornerShape(10.dp))
                )
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    JuicedText(
                        title,
                        maxLines = 1,
                        style = TextStyle(color = colors.text, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    )
                    Spacer(Modifier.height(3.dp))
                    JuicedText(
                        artist,
                        maxLines = 1,
                        style = TextStyle(color = colors.secondaryText, fontSize = 12.sp)
                    )
                }
                if (backdrop != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    LiquidButton(
                        onClick = onPlayPause,
                        backdrop = backdrop,
                        modifier = Modifier.size(36.dp).semantics {
                            contentDescription = if (isPlaying) "Pause" else "Play"
                        }
                    ) {
                        IconGlyph(if (isPlaying) IconKind.Pause else IconKind.Play, colors.text, Modifier.size(20.dp))
                    }
                    LiquidButton(
                        onClick = onNext,
                        backdrop = backdrop,
                        modifier = Modifier.size(36.dp).semantics { contentDescription = "Next track" }
                    ) {
                        IconGlyph(IconKind.Next, colors.text, Modifier.size(20.dp))
                    }
                } else {
                    Box(Modifier.size(36.dp).clip(CircleShape)
                        .clickable(onClick = onPlayPause, role = Role.Button)
                        .semantics { contentDescription = if (isPlaying) "Pause" else "Play" }, contentAlignment = Alignment.Center) {
                        IconGlyph(if (isPlaying) IconKind.Pause else IconKind.Play, colors.text, Modifier.size(20.dp))
                    }
                    Box(Modifier.size(36.dp).clip(CircleShape)
                        .clickable(onClick = onNext, role = Role.Button)
                        .semantics { contentDescription = "Next track" }, contentAlignment = Alignment.Center) {
                        IconGlyph(IconKind.Next, colors.text, Modifier.size(20.dp))
                    }
                }
            }
            Box(
                Modifier.align(Alignment.BottomCenter).width(42.dp).height(2.dp)
                    .clip(CircleShape).background(colors.secondaryText.copy(alpha = .28f))
            ) {
                Box(
                    Modifier.fillMaxWidth(progress.coerceIn(0f, 1f)).fillMaxHeight()
                        .background(colors.text, CircleShape)
                )
            }
        }
    }
}

internal fun formatPlaybackTime(milliseconds: Long): String {
    val totalSeconds = (milliseconds.coerceAtLeast(0L) / 1000L).toInt()
    return "%d:%02d".format(totalSeconds / 60, totalSeconds % 60)
}

@Composable
internal fun NowPlayingOverlay(
    palette: AccentPalette,
    onDismiss: () -> Unit
) {
    val colors = LocalJuicedColors.current
    val player = remember { GlobalContext.get().get<MediaPlayerHandler>() }
    val songRepository = remember { GlobalContext.get().get<SongRepository>() }
    val streamRepository = remember { GlobalContext.get().get<StreamRepository>() }
    val nowPlaying by player.nowPlayingState.collectAsStateWithLifecycle()
    val controls by player.controlState.collectAsStateWithLifecycle()
    val playbackState by player.simpleMediaState.collectAsStateWithLifecycle()
    val queue by player.queueData.collectAsStateWithLifecycle()
    val currentIndex by player.currentSongIndex.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    var showQueue by rememberSaveable { mutableStateOf(false) }
    var radioLoading by remember { mutableStateOf(false) }
    var radioError by remember { mutableStateOf<String?>(null) }
    BackHandler(enabled = true) {
        if (showQueue) showQueue = false else onDismiss()
    }
    val duration = when (val state = playbackState) {
        is SimpleMediaState.Ready -> state.duration
        is SimpleMediaState.Loading -> state.duration
        else -> player.getPlayerDuration()
    }.coerceAtLeast(0L)
    val rawPosition = when (val state = playbackState) {
        is SimpleMediaState.Progress -> state.progress
        is SimpleMediaState.Buffering -> state.position
        else -> player.getProgress()
    }.coerceAtLeast(0L)
    val position = if (duration > 0L) rawPosition.coerceAtMost(duration) else rawPosition
    val progress = if (duration > 0L) position.toFloat() / duration.toFloat() else 0f
    val track = nowPlaying.mediaItem
    var volumePreview by remember(track.mediaId) { mutableFloatStateOf(controls.volume) }
    var isVolumeSeeking by remember(track.mediaId) { mutableStateOf(false) }
    var pendingVolume by remember(track.mediaId) { mutableStateOf<Float?>(null) }
    val displayVolume = if (isVolumeSeeking) volumePreview else pendingVolume ?: controls.volume
    var seekProgress by remember(track.mediaId) { mutableFloatStateOf(progress) }
    var isSeeking by remember(track.mediaId) { mutableStateOf(false) }
    var pendingSeekProgress by remember(track.mediaId) { mutableStateOf<Float?>(null) }
    val displaySeekProgress = if (isSeeking) seekProgress else pendingSeekProgress ?: progress
    val displayPosition = if (duration > 0L && (isSeeking || pendingSeekProgress != null)) {
        (displaySeekProgress * duration).roundToLong().coerceIn(0L, duration)
    } else {
        position
    }
    LaunchedEffect(progress, pendingSeekProgress, isSeeking) {
        if (!isSeeking && pendingSeekProgress == null) seekProgress = progress
        val target = pendingSeekProgress
        if (target != null && duration > 0L) {
            val actualMs = (progress * duration).roundToLong()
            val targetMs = (target * duration).roundToLong()
            if (kotlin.math.abs(actualMs - targetMs) <= 750L) pendingSeekProgress = null
        }
    }
    var audioQualityLabel by remember(track.mediaId) { mutableStateOf<String?>(null) }
    val formatMediaId = track.mediaId.removePrefix(MERGING_DATA_TYPE.VIDEO)
    LaunchedEffect(streamRepository, formatMediaId) {
        audioQualityLabel = null
        streamRepository.getFormatFlow(formatMediaId).collectLatest { format ->
            audioQualityLabel = format?.let {
                listOfNotNull(
                    it.bitrate?.takeIf { bitrate -> bitrate > 0 }?.let { bitrate -> "${(bitrate / 1000.0).roundToInt()} kbps" },
                    it.sampleRate?.takeIf { rate -> rate > 0 }?.let { rate -> "${(rate / 1000.0).roundToInt()} kHz" }
                ).joinToString(" · ").takeIf(String::isNotBlank)
            }
        }
    }
    val title = track.metadata.title ?: "Unknown track"
    val artist = track.metadata.artist ?: "Unknown artist"
    val artwork = track.metadata.artworkUri
    val queueTracks = queue?.data?.listTracks.orEmpty()
    val backdrop = LocalJuicedBackdrop.current

    LaunchedEffect(controls.volume, isVolumeSeeking, pendingVolume) {
        if (!isVolumeSeeking) {
            val requested = pendingVolume
            if (requested != null && kotlin.math.abs(controls.volume - requested) <= 0.01f) pendingVolume = null
            if (pendingVolume == null) volumePreview = controls.volume
        }
    }
    LaunchedEffect(track.mediaId) {
        radioError = null
        radioLoading = false
    }

    fun startSongRadio() {
        val videoId = nowPlaying.track?.videoId
            ?: nowPlaying.songEntity?.videoId
            ?: track.mediaId.removePrefix(MERGING_DATA_TYPE.VIDEO)
        if (videoId.isBlank()) {
            radioError = "This track has no YouTube Music video ID."
            return
        }
        scope.launch {
            radioLoading = true
            radioError = null
            try {
                val endpoint = YouTubeWatchEndpoint(videoId = videoId, playlistId = "RDAMVM$videoId")
                val response = songRepository.getRadioFromEndpoint(endpoint).first()
                if (response is Resource.Success) {
                    val data = response.data
                    val radioTracks = data?.first.orEmpty()
                    if (radioTracks.isNotEmpty()) {
                        player.reset()
                        player.setQueueData(
                            QueueData.Data(
                                listTracks = radioTracks,
                                firstPlayedTrack = radioTracks.first(),
                                playlistId = "RDAMVM$videoId",
                                playlistName = "$title Radio",
                                playlistType = PlaylistType.RADIO,
                                continuation = data?.second
                            )
                        )
                        player.loadMediaItem(radioTracks.first(), Config.RADIO_CLICK, 0)
                    } else {
                        radioError = "YouTube Music returned no radio tracks."
                    }
                } else {
                    radioError = response.message ?: "Could not start radio."
                }
            } catch (exception: kotlinx.coroutines.CancellationException) {
                throw exception
            } catch (exception: Exception) {
                radioError = exception.message ?: "Could not start radio."
            } finally {
                radioLoading = false
            }
        }
    }

    Box(Modifier.fillMaxSize().background(colors.background)) {
        AsyncImage(
            model = artwork,
            contentDescription = null,
            modifier = Modifier.fillMaxSize().blur(42.dp).graphicsLayer { alpha = .30f }
        )
        Box(Modifier.fillMaxSize().background(colors.background.copy(alpha = .76f)))
        Column(
            Modifier.fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 26.dp)
        ) {
            Row(
                Modifier.fillMaxWidth().height(52.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier.size(48.dp).clip(CircleShape)
                        .clickable(onClick = onDismiss, role = Role.Button)
                        .semantics { contentDescription = "Close player" },
                    contentAlignment = Alignment.Center
                ) {
                    IconGlyph(IconKind.ChevronDown, colors.text, Modifier.size(20.dp))
                }
                Spacer(Modifier.weight(1f))
                JuicedText(
                    "Now Playing",
                    style = TextStyle(color = colors.secondaryText, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                )
                Spacer(Modifier.weight(1f))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    PlayerActionButton(IconKind.Radio, if (radioLoading) "Building radio" else "Start song radio", radioLoading, colors, palette.accent) {
                        if (!radioLoading) startSongRadio()
                    }
                    PlayerActionButton(IconKind.Queue, "Queue", showQueue, colors, palette.accent) {
                        showQueue = !showQueue
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            AsyncImage(
                model = artwork,
                contentDescription = title,
                modifier = Modifier.fillMaxWidth().heightIn(max = 330.dp).aspectRatio(1f)
                    .clip(RoundedCornerShape(16.dp))
            )
            Spacer(Modifier.height(25.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    JuicedText(
                        title,
                        maxLines = 2,
                        style = TextStyle(color = colors.text, fontSize = 22.sp, lineHeight = 27.sp, fontWeight = FontWeight.Bold, letterSpacing = (-.6).sp)
                    )
                    Spacer(Modifier.height(4.dp))
                    JuicedText(
                        artist,
                        maxLines = 1,
                        style = TextStyle(color = colors.secondaryText, fontSize = 14.sp)
                    )
                }
                PlayerActionButton(
                    if (controls.isLiked) IconKind.HeartFilled else IconKind.Heart,
                    if (controls.isLiked) "Unlike" else "Like",
                    controls.isLiked,
                    colors,
                    palette.accent
                ) {
                    scope.launch { player.onPlayerEvent(PlayerEvent.ToggleLike) }
                }
            }
            Spacer(Modifier.height(20.dp))
            if (backdrop != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                LiquidSlider(
                    value = { displaySeekProgress },
                    onValueChange = { value ->
                        seekProgress = value
                        isSeeking = true
                    },
                    onValueChangeFinished = {
                        val target = seekProgress.coerceIn(0f, 1f)
                        isSeeking = false
                        pendingSeekProgress = target
                        scope.launch {
                            try {
                                player.onPlayerEvent(PlayerEvent.UpdateProgress(target * 100f))
                            } catch (exception: kotlinx.coroutines.CancellationException) {
                                throw exception
                            } catch (exception: Exception) {
                                pendingSeekProgress = null
                                seekProgress = progress
                            }
                        }
                    },
                    valueRange = 0f..1f,
                    visibilityThreshold = .001f,
                    onValueChangeCancelled = {
                        isSeeking = false
                        seekProgress = progress
                    },
                    backdrop = backdrop,
                    dark = colors.isDark,
                    accent = palette.accent,
                    modifier = Modifier.fillMaxWidth().height(28.dp)
                )
            } else {
                SeekTrack(
                    progress = displaySeekProgress,
                    accent = palette.accent,
                    trackColor = colors.secondaryText.copy(alpha = .22f),
                    onSeek = { value ->
                        seekProgress = value
                        isSeeking = true
                    },
                    onSeekFinished = {
                        val target = seekProgress.coerceIn(0f, 1f)
                        isSeeking = false
                        pendingSeekProgress = target
                        scope.launch {
                            try {
                                player.onPlayerEvent(PlayerEvent.UpdateProgress(target * 100f))
                            } catch (exception: kotlinx.coroutines.CancellationException) {
                                throw exception
                            } catch (exception: Exception) {
                                pendingSeekProgress = null
                                seekProgress = progress
                            }
                        }
                    },
                    onSeekCancelled = {
                        isSeeking = false
                        seekProgress = progress
                    }
                )
            }
            Row(
                Modifier.fillMaxWidth().padding(top = 1.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                JuicedText(
                    formatPlaybackTime(displayPosition),
                    style = TextStyle(color = colors.secondaryText, fontSize = 11.sp, fontFeatureSettings = "tnum")
                )
                JuicedText(
                    if (duration > 0L) "-${formatPlaybackTime((duration - displayPosition).coerceAtLeast(0L))}" else "--:--",
                    style = TextStyle(color = colors.secondaryText, fontSize = 11.sp, fontFeatureSettings = "tnum")
                )
            }
            if (radioError != null) {
                JuicedText(
                    radioError!!,
                    modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                    style = TextStyle(color = colors.secondaryText, fontSize = 11.sp, textAlign = TextAlign.Center)
                )
            } else if (radioLoading) {
                JuicedText(
                    "Building a YouTube Music radio…",
                    modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                    style = TextStyle(color = colors.secondaryText, fontSize = 11.sp, textAlign = TextAlign.Center)
                )
            }
            if (audioQualityLabel != null) {
                JuicedText(
                    audioQualityLabel!!,
                    modifier = Modifier.fillMaxWidth().padding(top = 5.dp),
                    style = TextStyle(color = colors.secondaryText.copy(alpha = .72f), fontSize = 10.sp, textAlign = TextAlign.Center)
                )
            }
            Spacer(Modifier.height(19.dp))
            Row(
                Modifier.fillMaxWidth().height(68.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                PlayerActionButton(IconKind.Shuffle, "Shuffle", controls.isShuffle, colors, palette.accent) {
                    scope.launch { player.onPlayerEvent(PlayerEvent.Shuffle) }
                }
                PlayerActionButton(IconKind.Previous, "Previous track", colors = colors, accent = palette.accent) {
                    scope.launch { player.onPlayerEvent(PlayerEvent.Previous) }
                }
                Box(
                    Modifier.size(64.dp).clip(CircleShape)
                        .background(colors.text)
                        .clickable(
                            onClick = { scope.launch { player.onPlayerEvent(PlayerEvent.PlayPause) } },
                            role = Role.Button
                        )
                        .semantics { contentDescription = if (controls.isPlaying) "Pause" else "Play" },
                    contentAlignment = Alignment.Center
                ) {
                    IconGlyph(
                        if (controls.isPlaying) IconKind.Pause else IconKind.Play,
                        colors.background,
                        Modifier.size(27.dp)
                    )
                }
                PlayerActionButton(IconKind.Next, "Next track", colors = colors, accent = palette.accent) {
                    scope.launch { player.onPlayerEvent(PlayerEvent.Next) }
                }
                PlayerActionButton(
                    when (controls.repeatState) {
                        RepeatState.One -> IconKind.RepeatOne
                        RepeatState.All -> IconKind.Repeat
                        RepeatState.None -> IconKind.Repeat
                    },
                    "Repeat",
                    controls.repeatState != RepeatState.None,
                    colors,
                    palette.accent
                ) {
                    scope.launch { player.onPlayerEvent(PlayerEvent.Repeat) }
                }
            }
            Spacer(Modifier.height(15.dp))
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                JuicedText("Volume", style = TextStyle(color = colors.text, fontSize = 13.sp, fontWeight = FontWeight.Bold))
                Spacer(Modifier.weight(1f))
                JuicedText(
                    "${(displayVolume.coerceIn(0f, 1f) * 100f).roundToInt()}%",
                    style = TextStyle(color = colors.secondaryText, fontSize = 11.sp, fontFeatureSettings = "tnum")
                )
            }
            Spacer(Modifier.height(5.dp))
            if (backdrop != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                LiquidSlider(
                    value = { displayVolume },
                    onValueChange = { value ->
                        volumePreview = value
                        isVolumeSeeking = true
                    },
                    onValueChangeFinished = {
                        val target = volumePreview.coerceIn(0f, 1f)
                        isVolumeSeeking = false
                        pendingVolume = target
                        scope.launch {
                            try {
                                player.onPlayerEvent(PlayerEvent.UpdateVolume(target))
                            } catch (exception: kotlinx.coroutines.CancellationException) {
                                throw exception
                            } catch (exception: Exception) {
                                pendingVolume = null
                                volumePreview = controls.volume
                            }
                        }
                    },
                    valueRange = 0f..1f,
                    visibilityThreshold = .001f,
                    onValueChangeCancelled = {
                        isVolumeSeeking = false
                        volumePreview = controls.volume
                    },
                    backdrop = backdrop,
                    dark = colors.isDark,
                    accent = colors.text,
                    modifier = Modifier.fillMaxWidth().height(26.dp)
                )
            } else {
                SeekTrack(
                    progress = displayVolume,
                    accent = colors.text,
                    trackColor = colors.secondaryText.copy(alpha = .24f),
                    onSeek = { value ->
                        volumePreview = value
                        isVolumeSeeking = true
                    },
                    onSeekFinished = {
                        val target = volumePreview.coerceIn(0f, 1f)
                        isVolumeSeeking = false
                        pendingVolume = target
                        scope.launch {
                            try {
                                player.onPlayerEvent(PlayerEvent.UpdateVolume(target))
                            } catch (exception: kotlinx.coroutines.CancellationException) {
                                throw exception
                            } catch (exception: Exception) {
                                pendingVolume = null
                                volumePreview = controls.volume
                            }
                        }
                    },
                    onSeekCancelled = {
                        isVolumeSeeking = false
                        volumePreview = controls.volume
                    }
                )
            }
            Spacer(Modifier.height(12.dp))
            if (showQueue) {
                Spacer(Modifier.height(22.dp))
                Row(
                    Modifier.fillMaxWidth().padding(bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    JuicedText("Up Next", style = TextStyle(color = colors.text, fontSize = 17.sp, fontWeight = FontWeight.Bold))
                    Spacer(Modifier.weight(1f))
                    JuicedText("${queueTracks.size} songs", style = TextStyle(color = colors.secondaryText, fontSize = 11.sp))
                }
                val queueRowHeightPx = with(LocalDensity.current) { 56.dp.toPx() }
                queueTracks.forEachIndexed { index, item ->
                    var dragOffset by remember(item.videoId) { mutableFloatStateOf(0f) }
                    Row(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                            .clickable { player.playMediaItemInMediaSource(index) }
                            .pointerInput(index, queueTracks.size) {
                                var dragDistance = 0f
                                detectDragGesturesAfterLongPress(
                                    onDragStart = {
                                        dragDistance = 0f
                                        dragOffset = 0f
                                    },
                                    onDragEnd = {
                                        val shift = (dragDistance / queueRowHeightPx).roundToInt()
                                        val destination = (index + shift).coerceIn(0, queueTracks.lastIndex)
                                        dragOffset = 0f
                                        if (destination != index) scope.launch { player.swap(index, destination) }
                                    },
                                    onDragCancel = { dragOffset = 0f }
                                ) { _, dragAmount ->
                                    dragDistance += dragAmount.y
                                    dragOffset = dragDistance
                                }
                            }
                            .graphicsLayer { translationY = dragOffset }
                            .padding(vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AsyncImage(
                            model = item.thumbnails?.lastOrNull()?.url,
                            contentDescription = item.title,
                            modifier = Modifier.size(42.dp).clip(RoundedCornerShape(8.dp))
                        )
                        Spacer(Modifier.width(11.dp))
                        Column(Modifier.weight(1f)) {
                            JuicedText(
                                item.title,
                                maxLines = 1,
                                style = TextStyle(color = if (index == currentIndex) palette.accent else colors.text, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            )
                            JuicedText(
                                item.artists.orEmpty().joinToString { it.name },
                                maxLines = 1,
                                style = TextStyle(color = colors.secondaryText, fontSize = 11.sp)
                            )
                        }
                        Box(
                            Modifier.size(48.dp).clip(CircleShape)
                                .clickable { player.removeMediaItem(index) },
                            contentAlignment = Alignment.Center
                        ) {
                            IconGlyph(IconKind.Close, colors.secondaryText, Modifier.size(15.dp))
                        }
                    }
                }
                if (queueTracks.isNotEmpty()) {
                    JuicedText(
                        "Clear queue",
                        modifier = Modifier.align(Alignment.End).clickable { player.clearMediaItems() }
                            .sizeIn(minHeight = 48.dp).padding(12.dp),
                        style = TextStyle(color = colors.secondaryText, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    )
                }
            }
            Spacer(Modifier.height(26.dp))
        }
    }
}


