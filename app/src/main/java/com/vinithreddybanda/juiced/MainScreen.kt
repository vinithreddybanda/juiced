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

internal data class PendingMediaDetail(
    val id: String,
    val title: String,
    val subtitle: String,
    val artwork: String?,
    val isAlbum: Boolean
)

@Composable
fun MainScreen(
    selectedTab: Int,
    onTabSelected: (Int) -> Unit,
    palette: AccentPalette,
    themeMode: ThemeMode,
    onThemeModeChanged: (ThemeMode) -> Unit
) {
    var showAppearance by remember { mutableStateOf(false) }
    var showNowPlaying by remember { mutableStateOf(false) }
    var searchSeed by rememberSaveable { mutableStateOf("") }
    var pendingMediaDetail by remember { mutableStateOf<PendingMediaDetail?>(null) }
    val tabStateHolder = rememberSaveableStateHolder()
    val activeTab = selectedTab.coerceIn(0, 3)
    BackHandler(enabled = showAppearance || activeTab != 0) {
        if (showAppearance) {
            showAppearance = false
        } else {
            onTabSelected(0)
        }
    }
    val activePalette = if (themeMode == ThemeMode.Light) AccentPalette.MonochromeLight else AccentPalette.MonochromeDark
    val colors = LocalJuicedColors.current
    val backdrop = rememberJuicedBackdrop(colors.background)
    val backdropModifier = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        Modifier.layerBackdrop(backdrop)
    } else Modifier
    val density = LocalDensity.current
    val dockFoldProgress = remember { mutableFloatStateOf(0f) }
    val dockScrollConnection = remember(density) {
        object : NestedScrollConnection {
            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource
            ): Offset {
                val delta = consumed.y + available.y
                val threshold = with(density) { 180.dp.toPx() }
                dockFoldProgress.floatValue =
                    (dockFoldProgress.floatValue - delta / threshold).coerceIn(0f, 1f)
                return Offset.Zero
            }
        }
    }

    Box(Modifier.fillMaxSize().background(colors.background).nestedScroll(dockScrollConnection)) {
        // Capture the actual scene, including its ambient artwork and page content.
        // Glass controls are composed afterwards so they never sample themselves.
        Box(Modifier.fillMaxSize().then(backdropModifier)) {
            Column(
                Modifier.fillMaxSize()
                    .statusBarsPadding()
                    .padding(horizontal = 15.dp)
            ) {
            AnimatedContent(
                targetState = activeTab,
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
                modifier = Modifier.weight(1f).pointerInput(activeTab) {
                    awaitEachGesture {
                        val down = awaitFirstDown(
                            requireUnconsumed = false,
                            pass = androidx.compose.ui.input.pointer.PointerEventPass.Initial
                        )
                        var previous = down.position
                        var horizontalDistance = 0f
                        var verticalDistance = 0f
                        var pointerPressed = true
                        while (pointerPressed) {
                            val event = awaitPointerEvent(androidx.compose.ui.input.pointer.PointerEventPass.Initial)
                            val change = event.changes.firstOrNull { it.id == down.id } ?: break
                            horizontalDistance += change.position.x - previous.x
                            verticalDistance += change.position.y - previous.y
                            previous = change.position
                            pointerPressed = change.pressed
                        }
                        val threshold = 64.dp.toPx()
                        if (
                            abs(horizontalDistance) >= threshold &&
                            abs(horizontalDistance) > abs(verticalDistance) * 1.25f
                        ) {
                            val destination = if (horizontalDistance < 0f) activeTab + 1 else activeTab - 1
                            if (destination in 0..3) onTabSelected(destination)
                        }
                    }
                }
            ) { tab ->
                tabStateHolder.SaveableStateProvider(tab) {
                    when (tab) {
                        0 -> HomePage(
                            activePalette,
                            { term -> searchSeed = term; onTabSelected(2) },
                            { showNowPlaying = true },
                            { id, title, isAlbum -> pendingMediaDetail = PendingMediaDetail(id, title, "", null, isAlbum); onTabSelected(2) }
                        )
                        1 -> BrowsePage(
                            activePalette,
                            { term -> searchSeed = term; onTabSelected(2) },
                            { id, title ->
                                pendingMediaDetail = PendingMediaDetail(id, title, "", null, false)
                                onTabSelected(2)
                            }
                        )
                        2 -> SearchPage(activePalette, searchSeed, pendingMediaDetail, { searchSeed = it }) {
                            pendingMediaDetail = null
                        }
                        else -> LibraryPage(
                            activePalette,
                            { term -> searchSeed = term; onTabSelected(2) },
                            { id, title, artist, artwork ->
                                pendingMediaDetail = PendingMediaDetail(id, title, artist, artwork, true)
                                onTabSelected(2)
                            }
                        )
                    }
                }
            }
            }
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
                val player = remember { GlobalContext.get().get<MediaPlayerHandler>() }
                val nowPlaying by player.nowPlayingState.collectAsStateWithLifecycle()
                val controls by player.controlState.collectAsStateWithLifecycle()
                val playbackState by player.simpleMediaState.collectAsStateWithLifecycle()
                val playerScope = rememberCoroutineScope()
                val duration = when (val state = playbackState) {
                    is SimpleMediaState.Ready -> state.duration
                    is SimpleMediaState.Loading -> state.duration
                    else -> player.getPlayerDuration()
                }
                val position = when (val state = playbackState) {
                    is SimpleMediaState.Progress -> state.progress
                    is SimpleMediaState.Buffering -> state.position
                    else -> player.getProgress()
                }
                val playbackProgress = if (duration > 0L) {
                    (position.toFloat() / duration.toFloat()).coerceIn(0f, 1f)
                } else 0f
                FoldingDock(
                    selectedTab = activeTab,
                    onTabSelected = onTabSelected,
                    palette = activePalette,
                    colors = colors,
                    foldProgress = if (nowPlaying.isNotEmpty()) dockFoldProgress.floatValue else 0f,
                    player = if (nowPlaying.isNotEmpty()) {
                        { playerModifier ->
                            MiniPlayer(
                                title = nowPlaying.mediaItem.metadata.title ?: "Unknown track",
                                artist = nowPlaying.mediaItem.metadata.artist ?: "Unknown artist",
                                artwork = nowPlaying.mediaItem.metadata.artworkUri,
                                isPlaying = controls.isPlaying,
                                progress = playbackProgress,
                                onPlayPause = { playerScope.launch { player.onPlayerEvent(PlayerEvent.PlayPause) } },
                                onNext = { playerScope.launch { player.onPlayerEvent(PlayerEvent.Next) } },
                                colors = colors,
                                onOpen = { showNowPlaying = true },
                                modifier = playerModifier
                            )
                        }
                    } else null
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
            if (showNowPlaying) {
                NowPlayingOverlay(
                    palette = activePalette,
                    onDismiss = { showNowPlaying = false }
                )
            }
        }
    }
}

