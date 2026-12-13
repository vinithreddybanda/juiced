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
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.selection.toggleable
import androidx.compose.ui.semantics.Role
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.blur
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.collectLatest
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.roundToLong
import com.kyant.backdrop.backdrops.layerBackdrop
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

private data class PendingMediaDetail(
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

    Box(Modifier.fillMaxSize().background(colors.background)) {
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
                modifier = Modifier.weight(1f)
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
                if (nowPlaying.isNotEmpty()) {
                    MiniPlayer(
                        title = nowPlaying.mediaItem.metadata.title ?: "Unknown track",
                        artist = nowPlaying.mediaItem.metadata.artist ?: "Unknown artist",
                        artwork = nowPlaying.mediaItem.metadata.artworkUri,
                        isPlaying = controls.isPlaying,
                        progress = playbackProgress,
                        onPlayPause = { playerScope.launch { player.onPlayerEvent(PlayerEvent.PlayPause) } },
                        onNext = { playerScope.launch { player.onPlayerEvent(PlayerEvent.Next) } },
                        colors = colors,
                        onOpen = { showNowPlaying = true }
                    )
                    Spacer(Modifier.height(10.dp))
                }
                GlassDock(
                    selectedTab = activeTab,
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
            if (showNowPlaying) {
                NowPlayingOverlay(
                    palette = activePalette,
                    onDismiss = { showNowPlaying = false }
                )
            }
        }
    }
}

private suspend fun startYouTubeQueue(
    player: MediaPlayerHandler,
    songRepository: SongRepository,
    endpoint: YouTubeWatchEndpoint,
    name: String
): Boolean {
    val response = songRepository.getRadioFromEndpoint(endpoint).first()
    if (response !is Resource.Success) return false
    val data = response.data ?: return false
    val tracks = data.first
    if (tracks.isEmpty()) return false
    val isRadio = endpoint.playlistId?.isRadioQueueId() == true
    player.reset()
    player.setQueueData(
        QueueData.Data(
            listTracks = tracks,
            firstPlayedTrack = tracks.first(),
            playlistId = endpoint.playlistId,
            playlistName = name,
            playlistType = if (isRadio) PlaylistType.RADIO else PlaylistType.PLAYLIST,
            continuation = data.second
        )
    )
    player.loadMediaItem(
        tracks.first(),
        if (isRadio) Config.RADIO_CLICK else Config.PLAYLIST_CLICK,
        0
    )
    return true
}

@Composable
private fun HomePage(
    palette: AccentPalette,
    onSearchClick: (String) -> Unit,
    onOpenPlayer: () -> Unit,
    onOpenChartPlaylist: (String, String, Boolean) -> Unit
) {
    val colors = LocalJuicedColors.current
    val player = remember { GlobalContext.get().get<MediaPlayerHandler>() }
    val homeRepository = remember { GlobalContext.get().get<HomeRepository>() }
    val songRepository = remember { GlobalContext.get().get<SongRepository>() }
    val scope = rememberCoroutineScope()
    val mostPlayed by songRepository.getMostPlayedSongs().collectAsStateWithLifecycle(initialValue = emptyList())
    var shelves by remember { mutableStateOf<List<HomeItem>>(emptyList()) }
    var homeContinuation by remember { mutableStateOf<String?>(null) }
    var isLoadingMore by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(true) }
    var loadError by remember { mutableStateOf<String?>(null) }
    var selectedShelfTitle by remember { mutableStateOf<String?>(null) }
    var selectedShelfItems by remember { mutableStateOf<List<HomeContent>>(emptyList()) }
    var selectedShelfLoading by remember { mutableStateOf(false) }
    BackHandler(enabled = selectedShelfTitle != null) {
        selectedShelfTitle = null
        selectedShelfItems = emptyList()
        selectedShelfLoading = false
    }

    LaunchedEffect(homeRepository) {
        homeRepository.getHomeData(viewString = "View all", songString = "Song").collect { response ->
            when (response) {
                is Resource.Success -> {
                    shelves = response.data?.second.orEmpty()
                    homeContinuation = response.data?.first
                    isLoading = false
                    loadError = null
                }
                is Resource.Error -> {
                    isLoading = false
                    loadError = response.message
                }
            }
        }
    }

    LaunchedEffect(homeRepository) {
        homeRepository.getNewRelease("New releases", "Music videos").collect { response ->
            if (response is Resource.Success) {
                val incoming = response.data.orEmpty()
                if (incoming.isNotEmpty()) {
                    shelves = incoming + shelves.filterNot { existing -> incoming.any { it.title == existing.title } }
                }
            }
        }
    }

    fun playHomeItem(item: HomeContent, sectionTitle: String) {
        val endpoint = item.playEndpoint ?: item.videoId?.let { videoId ->
            YouTubeWatchEndpoint(videoId = videoId, playlistId = "RDAMVM$videoId")
        }
        if (endpoint == null) {
            onSearchClick(item.title)
            return
        }
        scope.launch {
            val started = runCatching {
                startYouTubeQueue(player, songRepository, endpoint, item.title.ifBlank { sectionTitle })
            }.getOrDefault(false)
            if (!started) onSearchClick(item.title)
        }
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(top = 14.dp, bottom = 24.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                BasicText(
                    if (selectedShelfTitle == null) "Listen Now" else selectedShelfTitle.orEmpty(),
                    style = TextStyle(color = colors.text, fontSize = 31.sp, lineHeight = 36.sp, fontWeight = FontWeight.Bold, letterSpacing = (-1.25).sp)
                )
                if (selectedShelfTitle == null) {
                    BasicText("Your music, picked up where you left off.", style = TextStyle(color = colors.secondaryText, fontSize = 12.sp))
                }
            }
            if (selectedShelfTitle != null) {
                GlassIconButton(IconKind.ChevronLeft, "Back to Listen Now", colors) {
                    selectedShelfTitle = null
                    selectedShelfItems = emptyList()
                }
            }
        }
        Spacer(Modifier.height(20.dp))

        if (selectedShelfTitle != null) {
            when {
                selectedShelfLoading -> BasicText("Loading collection…", style = TextStyle(color = colors.secondaryText, fontSize = 13.sp))
                selectedShelfItems.isEmpty() -> LibraryEmptyState(
                    "Collection unavailable",
                    loadError ?: "YouTube Music did not return any items for this section.",
                    colors
                ) { selectedShelfTitle = null }
                else -> selectedShelfItems.forEach { item ->
                    Row(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
                            .clickable {
                                val playlistId = item.playlistId
                                val browseId = item.browseId
                                when {
                                    !playlistId.isNullOrBlank() -> onOpenChartPlaylist(playlistId, item.title, false)
                                    browseId?.startsWith("MPREb_") == true -> onOpenChartPlaylist(browseId, item.title, true)
                                    else -> playHomeItem(item, selectedShelfTitle.orEmpty())
                                }
                            }
                            .padding(vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AsyncImage(
                            model = item.thumbnails.lastOrNull()?.url,
                            contentDescription = item.title,
                            modifier = Modifier.size(54.dp).clip(RoundedCornerShape(11.dp)),
                            contentScale = androidx.compose.ui.layout.ContentScale.Crop
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            BasicText(item.title, maxLines = 1, style = TextStyle(color = colors.text, fontSize = 14.sp, fontWeight = FontWeight.SemiBold))
                            BasicText(
                                item.artists.orEmpty().joinToString { it.name }.ifBlank { item.views ?: item.description.orEmpty() },
                                maxLines = 1,
                                style = TextStyle(color = colors.secondaryText, fontSize = 11.sp)
                            )
                        }
                        IconGlyph(IconKind.Play, colors.text, Modifier.size(18.dp))
                    }
                }
            }
        } else {
            ChartsSection(onSearchClick) { id, title, isAlbum -> onOpenChartPlaylist(id, title, isAlbum) }
            Spacer(Modifier.height(20.dp))
            if (mostPlayed.isNotEmpty()) {
                Row(Modifier.fillMaxWidth().padding(bottom = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                    BasicText("Your rotation", style = TextStyle(color = colors.text, fontSize = 20.sp, fontWeight = FontWeight.Bold, letterSpacing = (-.4).sp))
                    Spacer(Modifier.weight(1f))
                    BasicText("Based on listening", style = TextStyle(color = colors.secondaryText, fontSize = 10.sp))
                }
                Row(
                    Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(11.dp)
                ) {
                    mostPlayed.take(10).forEach { song ->
                        Column(Modifier.width(116.dp)) {
                            Box {
                                AsyncImage(
                                    model = song.thumbnails,
                                    contentDescription = song.title,
                                    modifier = Modifier.fillMaxWidth().aspectRatio(1f).clip(RoundedCornerShape(13.dp))
                                        .clickable { scope.launch { player.loadMediaItem(song, Config.SONG_CLICK) } },
                                    contentScale = androidx.compose.ui.layout.ContentScale.Crop
                                )
                                Box(
                                    Modifier.align(Alignment.BottomEnd).padding(6.dp).size(32.dp).clip(CircleShape)
                                        .background(colors.background.copy(alpha = .82f))
                                        .clickable {
                                            scope.launch {
                                                runCatching {
                                                    startYouTubeQueue(
                                                        player,
                                                        songRepository,
                                                        YouTubeWatchEndpoint(videoId = song.videoId, playlistId = "RDAMVM${song.videoId}"),
                                                        "${song.title} Radio"
                                                    )
                                                }
                                            }
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    IconGlyph(IconKind.Radio, colors.text, Modifier.size(17.dp))
                                }
                            }
                            Spacer(Modifier.height(7.dp))
                            BasicText(song.title, maxLines = 2, style = TextStyle(color = colors.text, fontSize = 12.sp, lineHeight = 15.sp, fontWeight = FontWeight.SemiBold))
                            BasicText(song.artistName.orEmpty().joinToString(), maxLines = 1, style = TextStyle(color = colors.secondaryText, fontSize = 10.sp))
                        }
                    }
                }
                Spacer(Modifier.height(24.dp))
            }

            when {
                shelves.isNotEmpty() -> {
                    shelves.forEach { shelf ->
                        val items = shelf.contents.filterNotNull()
                        if (items.isNotEmpty()) {
                            Row(
                                Modifier.fillMaxWidth().padding(bottom = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                BasicText(
                                    shelf.title,
                                    modifier = Modifier.weight(1f),
                                    style = TextStyle(color = colors.text, fontSize = 20.sp, fontWeight = FontWeight.Bold, letterSpacing = (-.4).sp)
                                )
                                shelf.moreEndpoint?.let { endpoint ->
                                    BasicText(
                                        "See all",
                                        modifier = Modifier.clickable {
                                            if (endpoint.pageType == HomeItem.MoreEndpoint.PAGE_TYPE_ALBUM ||
                                                endpoint.pageType == HomeItem.MoreEndpoint.PAGE_TYPE_PLAYLIST
                                            ) {
                                                onOpenChartPlaylist(
                                                    endpoint.browseId,
                                                    shelf.title,
                                                    endpoint.pageType == HomeItem.MoreEndpoint.PAGE_TYPE_ALBUM
                                                )
                                            } else {
                                                selectedShelfTitle = shelf.title
                                                selectedShelfLoading = true
                                                selectedShelfItems = emptyList()
                                                scope.launch {
                                                    try {
                                                        val response = homeRepository.getBrowsePage(endpoint.browseId, endpoint.params, "Song").first()
                                                        if (response is Resource.Success) {
                                                            selectedShelfItems = response.data?.contents.orEmpty()
                                                            selectedShelfTitle = response.data?.title?.takeIf { it.isNotBlank() } ?: shelf.title
                                                            loadError = null
                                                        } else {
                                                            loadError = response.message
                                                        }
                                                    } catch (exception: kotlinx.coroutines.CancellationException) {
                                                        throw exception
                                                    } catch (exception: Exception) {
                                                        loadError = exception.message ?: "Could not open this collection."
                                                    } finally {
                                                        selectedShelfLoading = false
                                                    }
                                                }
                                            }
                                        }.sizeIn(minWidth = 48.dp, minHeight = 44.dp).padding(horizontal = 7.dp, vertical = 5.dp),
                                        style = TextStyle(color = colors.text, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                    )
                                }
                            }
                            Row(
                                Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items.forEach { item ->
                                    Column(
                                        Modifier.width(132.dp).clip(RoundedCornerShape(14.dp))
                                            .clickable {
                                                val playlistId = item.playlistId
                                                val browseId = item.browseId
                                                when {
                                                    !playlistId.isNullOrBlank() -> onOpenChartPlaylist(playlistId, item.title, false)
                                                    browseId?.startsWith("MPREb_") == true -> onOpenChartPlaylist(browseId, item.title, true)
                                                    else -> playHomeItem(item, shelf.title)
                                                }
                                            }
                                    ) {
                                        AsyncImage(
                                            model = item.thumbnails.lastOrNull()?.url,
                                            contentDescription = item.title,
                                            modifier = Modifier.fillMaxWidth().aspectRatio(1f).clip(RoundedCornerShape(13.dp)),
                                            contentScale = androidx.compose.ui.layout.ContentScale.Crop
                                        )
                                        Spacer(Modifier.height(8.dp))
                                        BasicText(item.title, maxLines = 2, style = TextStyle(color = colors.text, fontSize = 12.sp, lineHeight = 15.sp, fontWeight = FontWeight.SemiBold))
                                        Spacer(Modifier.height(3.dp))
                                        BasicText(
                                            item.artists.orEmpty().joinToString { it.name }.ifBlank { item.views ?: item.description.orEmpty() },
                                            maxLines = 1,
                                            style = TextStyle(color = colors.secondaryText, fontSize = 10.sp)
                                        )
                                    }
                                }
                            }
                            Spacer(Modifier.height(23.dp))
                        }
                    }
                    if (homeContinuation != null) {
                        BasicText(
                            if (isLoadingMore) "Loading more…" else "Load more",
                            modifier = Modifier.fillMaxWidth().clickable(enabled = !isLoadingMore) {
                                val token = homeContinuation ?: return@clickable
                                isLoadingMore = true
                                scope.launch {
                                    try {
                                        when (val response = homeRepository.getHomeDataContinue(token, "View all", "Song").first()) {
                                            is Resource.Success -> {
                                                response.data?.let { page ->
                                                    shelves = shelves + page.second
                                                    homeContinuation = page.first
                                                }
                                            }
                                            is Resource.Error -> loadError = response.message
                                        }
                                    } catch (exception: kotlinx.coroutines.CancellationException) {
                                        throw exception
                                    } catch (exception: Exception) {
                                        loadError = exception.message ?: "Could not load more music."
                                    } finally {
                                        isLoadingMore = false
                                    }
                                }
                            }.padding(vertical = 16.dp),
                            style = TextStyle(color = colors.secondaryText, fontSize = 13.sp, textAlign = TextAlign.Center)
                        )
                    }
                }
                isLoading -> BasicText("Finding your music…", style = TextStyle(color = colors.secondaryText, fontSize = 13.sp))
                else -> LibraryEmptyState(
                    "Your listening space",
                    loadError ?: "Your Home feed is unavailable right now. Search for a track and start listening.",
                    colors
                ) { onSearchClick("") }
            }
        }
    }
}


private data class ChartCountry(val code: String, val name: String)

private val chartCountries = listOf(
    ChartCountry("ZZ", "Global"),
    ChartCountry("AR", "Argentina"), ChartCountry("AU", "Australia"),
    ChartCountry("AT", "Austria"), ChartCountry("BE", "Belgium"),
    ChartCountry("BO", "Bolivia"), ChartCountry("BR", "Brazil"),
    ChartCountry("CA", "Canada"), ChartCountry("CL", "Chile"),
    ChartCountry("CO", "Colombia"), ChartCountry("CR", "Costa Rica"),
    ChartCountry("CZ", "Czechia"), ChartCountry("DK", "Denmark"),
    ChartCountry("DO", "Dominican Republic"), ChartCountry("EC", "Ecuador"),
    ChartCountry("EG", "Egypt"), ChartCountry("SV", "El Salvador"),
    ChartCountry("EE", "Estonia"), ChartCountry("FI", "Finland"),
    ChartCountry("FR", "France"), ChartCountry("DE", "Germany"),
    ChartCountry("GT", "Guatemala"), ChartCountry("HN", "Honduras"),
    ChartCountry("HK", "Hong Kong"), ChartCountry("HU", "Hungary"),
    ChartCountry("IS", "Iceland"), ChartCountry("IN", "India"),
    ChartCountry("ID", "Indonesia"), ChartCountry("IE", "Ireland"),
    ChartCountry("IL", "Israel"), ChartCountry("IT", "Italy"),
    ChartCountry("JP", "Japan"), ChartCountry("KE", "Kenya"),
    ChartCountry("LU", "Luxembourg"), ChartCountry("MY", "Malaysia"),
    ChartCountry("MX", "Mexico"), ChartCountry("NL", "Netherlands"),
    ChartCountry("NZ", "New Zealand"), ChartCountry("NI", "Nicaragua"),
    ChartCountry("NG", "Nigeria"), ChartCountry("NO", "Norway"),
    ChartCountry("PA", "Panama"), ChartCountry("PY", "Paraguay"),
    ChartCountry("PE", "Peru"), ChartCountry("PH", "Philippines"),
    ChartCountry("PL", "Poland"), ChartCountry("PT", "Portugal"),
    ChartCountry("RO", "Romania"), ChartCountry("RU", "Russia"),
    ChartCountry("SA", "Saudi Arabia"), ChartCountry("RS", "Serbia"),
    ChartCountry("SG", "Singapore"), ChartCountry("ZA", "South Africa"),
    ChartCountry("KR", "South Korea"), ChartCountry("ES", "Spain"),
    ChartCountry("SE", "Sweden"), ChartCountry("CH", "Switzerland"),
    ChartCountry("TW", "Taiwan"), ChartCountry("TZ", "Tanzania"),
    ChartCountry("TH", "Thailand"), ChartCountry("TR", "Turkey"),
    ChartCountry("UG", "Uganda"), ChartCountry("GB", "United Kingdom"),
    ChartCountry("UA", "Ukraine"), ChartCountry("AE", "United Arab Emirates"),
    ChartCountry("UY", "Uruguay"), ChartCountry("US", "United States"),
    ChartCountry("VN", "Vietnam"), ChartCountry("ZW", "Zimbabwe")
)

@Composable
private fun ChartsSection(
    onSearchClick: (String) -> Unit,
    onOpenPlaylist: (String, String, Boolean) -> Unit
) {
    val colors = LocalJuicedColors.current
    val homeRepository = remember { GlobalContext.get().get<HomeRepository>() }
    val player = remember { GlobalContext.get().get<MediaPlayerHandler>() }
    val dataStore = remember { GlobalContext.get().get<DataStoreManager>() }
    val region by dataStore.chartKey.collectAsStateWithLifecycle(initialValue = "ZZ")
    var chart by remember { mutableStateOf<Chart?>(null) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var countryPicker by remember { mutableStateOf(false) }
    var selectedCategoryTitle by rememberSaveable(region) { mutableStateOf<String?>(null) }
    val selectedCategory = chart?.categories?.firstOrNull { it.title == selectedCategoryTitle }
    val scope = rememberCoroutineScope()

    LaunchedEffect(homeRepository, region) {
        loading = true
        error = null
        homeRepository.getChartData(region).collect { response ->
            when (response) {
                is Resource.Success -> {
                    chart = response.data
                    if (selectedCategoryTitle !in response.data?.categories.orEmpty().map { it.title }) {
                        selectedCategoryTitle = response.data?.categories?.firstOrNull()?.title
                    }
                    loading = false
                    error = null
                }
                is Resource.Error -> {
                    loading = false
                    error = response.message
                }
            }
        }
    }


    Column(Modifier.fillMaxWidth()) {
        Row(
            Modifier.fillMaxWidth().clickable { countryPicker = true }.padding(vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                BasicText("Charts", style = TextStyle(color = colors.text, fontSize = 22.sp, fontWeight = FontWeight.Bold))
                BasicText(
                    chartCountries.firstOrNull { it.code == region }?.name ?: "Global",
                    style = TextStyle(color = colors.secondaryText, fontSize = 12.sp)
                )
            }
            BasicText("Change country  ›", style = TextStyle(color = colors.secondaryText, fontSize = 12.sp, fontWeight = FontWeight.SemiBold))
        }
        when {
            loading -> BasicText("Loading charts…", style = TextStyle(color = colors.secondaryText, fontSize = 12.sp))
            chart != null -> {
                val activeSongShelves = selectedCategory?.songShelves ?: chart!!.songShelves
                val activePlaylists = selectedCategory?.listChartItem ?: chart!!.listChartItem
                val activeArtists = selectedCategory?.artists ?: chart!!.artists.itemArtists
                val activePodcasts = selectedCategory?.podcasts ?: chart!!.podcasts

                if (chart!!.categories.size > 1) {
                    Row(
                        Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(bottom = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        chart!!.categories.forEach { category ->
                            val selected = category.title == selectedCategoryTitle
                            BasicText(
                                category.title,
                                modifier = Modifier.clip(RoundedCornerShape(18.dp))
                                    .background(if (selected) colors.text.copy(alpha = 0.12f) else colors.sheet)
                                    .clickable { selectedCategoryTitle = category.title }
                                    .padding(horizontal = 14.dp, vertical = 9.dp),
                                style = TextStyle(
                                    color = colors.text,
                                    fontSize = 12.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                )
                            )
                        }
                    }
                }

                activeSongShelves.forEach { shelf ->
                    if (shelf.tracks.isNotEmpty()) {
                        BasicText(shelf.title, style = TextStyle(color = colors.text, fontSize = 19.sp, fontWeight = FontWeight.Bold))
                        Spacer(Modifier.height(8.dp))
                        shelf.tracks.forEachIndexed { index, track ->
                            Row(
                                Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        scope.launch {
                                            val first = shelf.tracks.getOrNull(index) ?: return@launch
                                            player.reset()
                                            player.setQueueData(
                                                QueueData.Data(
                                                    listTracks = shelf.tracks,
                                                    firstPlayedTrack = first,
                                                    playlistId = null,
                                                    playlistName = shelf.title,
                                                    playlistType = PlaylistType.PLAYLIST
                                                )
                                            )
                                            player.loadMediaItem(first, Config.PLAYLIST_CLICK, index)
                                        }
                                    }
                                    .padding(vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                BasicText((index + 1).toString(), modifier = Modifier.width(25.dp), style = TextStyle(color = colors.secondaryText, fontSize = 12.sp))
                                AsyncImage(
                                    model = track.thumbnails?.lastOrNull()?.url,
                                    contentDescription = track.title,
                                    modifier = Modifier.size(46.dp).clip(RoundedCornerShape(9.dp)),
                                    contentScale = androidx.compose.ui.layout.ContentScale.Crop
                                )
                                Spacer(Modifier.width(10.dp))
                                Column(Modifier.weight(1f)) {
                                    BasicText(track.title, maxLines = 1, style = TextStyle(color = colors.text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold))
                                    BasicText(track.artists.orEmpty().joinToString { it.name }, maxLines = 1, style = TextStyle(color = colors.secondaryText, fontSize = 11.sp))
                                }
                                BasicText(track.duration.orEmpty(), style = TextStyle(color = colors.secondaryText, fontSize = 10.sp))
                            }
                        }
                        Spacer(Modifier.height(20.dp))
                    }
                }
                activePlaylists.forEach { shelf ->
                    if (shelf.playlists.isNotEmpty()) {
                        BasicText(shelf.title, style = TextStyle(color = colors.text, fontSize = 19.sp, fontWeight = FontWeight.Bold))
                        Spacer(Modifier.height(9.dp))
                        Row(
                            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            shelf.playlists.forEach { item ->
                                Column(
                                    Modifier.width(138.dp).clickable { onOpenPlaylist(item.id, item.title, item.id.startsWith("MPREb_")) }
                                ) {
                                    AsyncImage(
                                        model = item.thumbnails.lastOrNull()?.url,
                                        contentDescription = item.title,
                                        modifier = Modifier.fillMaxWidth().aspectRatio(1f).clip(RoundedCornerShape(12.dp)),
                                        contentScale = androidx.compose.ui.layout.ContentScale.Crop
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    BasicText(item.title, maxLines = 2, style = TextStyle(color = colors.text, fontSize = 12.sp, fontWeight = FontWeight.SemiBold))
                                    BasicText(item.author, maxLines = 1, style = TextStyle(color = colors.secondaryText, fontSize = 10.sp))
                                }
                            }
                        }
                        Spacer(Modifier.height(20.dp))
                    }
                }
                val artists = activeArtists
                if (artists.isNotEmpty()) {
                    BasicText("Top Artists", style = TextStyle(color = colors.text, fontSize = 19.sp, fontWeight = FontWeight.Bold))
                    Spacer(Modifier.height(9.dp))
                    Row(
                        Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(13.dp)
                    ) {
                        artists.forEach { artist ->
                            Column(
                                Modifier.width(96.dp).clickable { onSearchClick(artist.title) },
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                AsyncImage(
                                    model = artist.thumbnails.lastOrNull()?.url,
                                    contentDescription = artist.title,
                                    modifier = Modifier.size(82.dp).clip(CircleShape),
                                    contentScale = androidx.compose.ui.layout.ContentScale.Crop
                                )
                                Spacer(Modifier.height(6.dp))
                                BasicText(artist.title, maxLines = 2, style = TextStyle(color = colors.text, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center))
                            }
                        }
                    }
                    Spacer(Modifier.height(20.dp))
                }
                activePodcasts?.let { podcasts ->
                    if (podcasts.shows.isNotEmpty()) {
                        BasicText(podcasts.title, style = TextStyle(color = colors.text, fontSize = 19.sp, fontWeight = FontWeight.Bold))
                        Spacer(Modifier.height(9.dp))
                        Row(
                            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            podcasts.shows.forEach { show ->
                                Column(Modifier.width(128.dp).clickable { onSearchClick(show.title) }) {
                                    AsyncImage(
                                        model = show.thumbnails.lastOrNull()?.url,
                                        contentDescription = show.title,
                                        modifier = Modifier.fillMaxWidth().aspectRatio(1f).clip(RoundedCornerShape(12.dp)),
                                        contentScale = androidx.compose.ui.layout.ContentScale.Crop
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    BasicText(show.title, maxLines = 2, style = TextStyle(color = colors.text, fontSize = 12.sp, fontWeight = FontWeight.SemiBold))
                                }
                            }
                        }
                    }
                }
            }
            else -> BasicText(error ?: "Charts are unavailable right now.", style = TextStyle(color = colors.secondaryText, fontSize = 12.sp))
        }
    }

    if (countryPicker) {
        Dialog(onDismissRequest = { countryPicker = false }) {
            Column(
                Modifier.fillMaxWidth().heightIn(max = 560.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(colors.sheet)
                    .padding(16.dp)
            ) {
                BasicText("Chart country", style = TextStyle(color = colors.text, fontSize = 20.sp, fontWeight = FontWeight.Bold))
                Spacer(Modifier.height(10.dp))
                Column(Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState())) {
                    chartCountries.forEach { country ->
                        Row(
                            Modifier.fillMaxWidth().clickable {
                                countryPicker = false
                                scope.launch { dataStore.setChartKey(country.code) }
                            }.padding(vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            BasicText(country.name, modifier = Modifier.weight(1f), style = TextStyle(color = colors.text, fontSize = 14.sp))
                            if (region == country.code) BasicText("✓", style = TextStyle(color = colors.text, fontWeight = FontWeight.Bold))
                        }
                    }
                }
            }
        }
    }
}

private fun HomeContent.toTrackOrNull(): Track? {
    val id = videoId ?: return null
    val seconds = durationSeconds ?: 0
    val durationLabel = "${seconds / 60}:${(seconds % 60).toString().padStart(2, '0')}"
    return Track(
        album = album,
        artists = artists,
        duration = durationLabel,
        durationSeconds = seconds,
        isAvailable = true,
        isExplicit = isExplicit ?: false,
        likeStatus = null,
        thumbnails = thumbnails,
        title = title,
        videoId = id,
        videoType = videoType,
        category = null,
        feedbackTokens = null,
        resultType = null
    )
}



@Composable
private fun LibraryPage(
    palette: AccentPalette,
    onSearchClick: (String) -> Unit,
    onOpenAlbum: (String, String, String, String?) -> Unit
) {
    val colors = LocalJuicedColors.current
    val scope = rememberCoroutineScope()
    val player = remember { GlobalContext.get().get<MediaPlayerHandler>() }
    val songRepository = remember { GlobalContext.get().get<SongRepository>() }
    val playlistRepository = remember { GlobalContext.get().get<LocalPlaylistRepository>() }
    val albumRepository = remember { GlobalContext.get().get<AlbumRepository>() }
    val artistRepository = remember { GlobalContext.get().get<ArtistRepository>() }

    val likedSongs by songRepository.getLikedSongs().collectAsStateWithLifecycle(initialValue = emptyList())
    val mostPlayedSongs by songRepository.getMostPlayedSongs().collectAsStateWithLifecycle(initialValue = emptyList())
    val downloadedSongs by songRepository.getDownloadedSongs().collectAsStateWithLifecycle(initialValue = emptyList())
    val playlists by playlistRepository.getAllLocalPlaylists().collectAsStateWithLifecycle(initialValue = emptyList())
    val albums by albumRepository.getLikedAlbums().collectAsStateWithLifecycle(initialValue = emptyList())
    val artists by artistRepository.getFollowedArtists().collectAsStateWithLifecycle(initialValue = emptyList())

    var section by rememberSaveable { mutableStateOf("Songs") }
    var activePlaylistId by rememberSaveable { mutableStateOf<String?>(null) }
    val activePlaylist = playlists.firstOrNull { it.id.toString() == activePlaylistId }
    var playlistTracks by remember { mutableStateOf<List<SongEntity>>(emptyList()) }
    var showCreatePlaylist by rememberSaveable { mutableStateOf(false) }
    var playlistName by rememberSaveable { mutableStateOf("") }
    BackHandler(enabled = activePlaylistId != null) {
        activePlaylistId = null
    }

    LaunchedEffect(activePlaylist?.id) {
        playlistTracks = activePlaylist?.let { playlistRepository.getFullPlaylistTracks(it.id) }.orEmpty()
    }

    suspend fun playSong(song: SongEntity) {
        player.loadMediaItem(song, Config.SONG_CLICK)
    }

    suspend fun playPlaylist(playlist: LocalPlaylistEntity, tracks: List<SongEntity>) {
        val converted = tracks.map { it.toTrack() }
        val first = converted.firstOrNull() ?: return
        player.setQueueData(
            QueueData.Data(
                listTracks = converted,
                firstPlayedTrack = first,
                playlistId = LOCAL_PLAYLIST_ID + playlist.id,
                playlistName = playlist.title,
                playlistType = PlaylistType.LOCAL_PLAYLIST
            )
        )
        player.loadMediaItem(first, Config.PLAYLIST_CLICK, 0)
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(top = 18.dp, bottom = 24.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (activePlaylist != null) {
                GlassIconButton(IconKind.ChevronLeft, "Back to library", colors) { activePlaylistId = null }
                Spacer(Modifier.width(12.dp))
            }
            Column(Modifier.weight(1f)) {
                BasicText(
                    activePlaylist?.title ?: "Library",
                    style = TextStyle(color = colors.text, fontSize = 34.sp, lineHeight = 40.sp, fontWeight = FontWeight.Bold, letterSpacing = (-1.6).sp)
                )
            }
            if (activePlaylist == null) {
                GlassIconButton(IconKind.Search, "Find music", colors) { onSearchClick("") }
            }
        }
        Spacer(Modifier.height(22.dp))

        if (activePlaylist != null) {
            GlassSurface(
                colors = colors,
                modifier = Modifier.fillMaxWidth().height(50.dp).clip(RoundedCornerShape(16.dp))
                    .clickable { scope.launch { playPlaylist(activePlaylist!!, playlistTracks) } },
                radius = 16.dp,
                tint = palette.accent.copy(alpha = .10f)
            ) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                        IconGlyph(IconKind.Play, colors.text, Modifier.size(17.dp))
                        Spacer(Modifier.width(8.dp))
                        BasicText("Play playlist", style = TextStyle(color = colors.text, fontSize = 14.sp, fontWeight = FontWeight.Bold))
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            if (playlistTracks.isEmpty()) {
                LibraryEmptyState(
                    title = "This playlist is empty",
                    message = "Add songs from Search to start the collection.",
                    colors = colors,
                    action = { onSearchClick("") }
                )
            } else {
                playlistTracks.forEach { song ->
                    LibrarySongRow(song, colors, palette) {
                        scope.launch { playSong(song) }
                    }
                }
            }
        } else {
            Row(
                Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("Songs", "Most played", "Playlists", "Albums", "Artists", "Downloaded").forEach { item ->
                    GlassSurface(
                        colors = colors,
                        modifier = Modifier.clip(RoundedCornerShape(14.dp)).clickable { section = item }.sizeIn(minHeight = 48.dp),
                        radius = 14.dp,
                        tint = if (section == item) palette.accent.copy(alpha = .16f) else Color.Transparent,
                        contentPadding = 12.dp
                    ) {
                        BasicText(
                            item,
                            style = TextStyle(
                                color = if (section == item) colors.text else colors.secondaryText,
                                fontSize = 12.sp,
                                fontWeight = if (section == item) FontWeight.Bold else FontWeight.Medium
                            )
                        )
                    }
                }
            }
            Spacer(Modifier.height(19.dp))
            when (section) {
                "Songs" -> {
                    BasicText("Liked songs", style = TextStyle(color = colors.text, fontSize = 19.sp, fontWeight = FontWeight.Bold))
                    Spacer(Modifier.height(10.dp))
                    if (likedSongs.isEmpty()) {
                        LibraryEmptyState("No liked songs yet", "Like a track while listening and it will appear here.", colors) { onSearchClick("") }
                    } else {
                        likedSongs.forEach { song ->
                            LibrarySongRow(song, colors, palette) { scope.launch { playSong(song) } }
                        }
                    }
                }
                "Most played" -> {
                    BasicText("Most played", style = TextStyle(color = colors.text, fontSize = 19.sp, fontWeight = FontWeight.Bold))
                    Spacer(Modifier.height(10.dp))
                    if (mostPlayedSongs.isEmpty()) {
                        LibraryEmptyState("No listening history yet", "Your most played tracks will build up as you listen.", colors) { onSearchClick("") }
                    } else {
                        mostPlayedSongs.forEach { song ->
                            LibrarySongRow(song, colors, palette) { scope.launch { playSong(song) } }
                        }
                    }
                }
                "Playlists" -> {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        BasicText("Your playlists", modifier = Modifier.weight(1f), style = TextStyle(color = colors.text, fontSize = 19.sp, fontWeight = FontWeight.Bold))
                        Row(
                            Modifier.clip(RoundedCornerShape(10.dp))
                                .clickable { showCreatePlaylist = true }
                                .sizeIn(minHeight = 48.dp)
                                .padding(horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconGlyph(IconKind.Plus, palette.accent, Modifier.size(17.dp))
                            Spacer(Modifier.width(5.dp))
                            BasicText("Create", style = TextStyle(color = palette.accent, fontSize = 13.sp, fontWeight = FontWeight.SemiBold))
                        }
                    }
                    Spacer(Modifier.height(9.dp))
                    if (playlists.isEmpty()) {
                        LibraryEmptyState("Make a playlist", "Create a collection and add music to it from your library.", colors) { showCreatePlaylist = true }
                    } else {
                        playlists.forEach { playlist ->
                            Row(
                                Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).clickable { activePlaylistId = playlist.id.toString() }
                                    .padding(vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AsyncImage(
                                    model = playlist.thumbnail,
                                    contentDescription = playlist.title,
                                    modifier = Modifier.size(54.dp).clip(RoundedCornerShape(13.dp))
                                )
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    BasicText(playlist.title, maxLines = 1, style = TextStyle(color = colors.text, fontSize = 14.sp, fontWeight = FontWeight.SemiBold))
                                    Spacer(Modifier.height(3.dp))
                                    BasicText("${playlist.tracks?.size ?: 0} songs", style = TextStyle(color = colors.secondaryText, fontSize = 11.sp))
                                }
                                IconGlyph(IconKind.ChevronRight, colors.secondaryText, Modifier.size(17.dp))
                            }
                        }
                    }
                }
                "Albums" -> {
                    BasicText("Saved albums", style = TextStyle(color = colors.text, fontSize = 19.sp, fontWeight = FontWeight.Bold))
                    Spacer(Modifier.height(10.dp))
                    if (albums.isEmpty()) {
                        LibraryEmptyState("No saved albums", "Albums you add to your library will appear here.", colors) { onSearchClick("") }
                    } else {
                        albums.forEach { album ->
                            Row(
                                Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).clickable {
                                    onOpenAlbum(
                                        album.browseId,
                                        album.title,
                                        album.artistName.orEmpty().joinToString(),
                                        album.thumbnails
                                    )
                                }.padding(vertical = 9.dp),                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AsyncImage(model = album.thumbnails, contentDescription = album.title, modifier = Modifier.size(54.dp).clip(RoundedCornerShape(13.dp)))
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    BasicText(album.title, maxLines = 1, style = TextStyle(color = colors.text, fontSize = 14.sp, fontWeight = FontWeight.SemiBold))
                                    BasicText(album.artistName.orEmpty().joinToString(), maxLines = 1, style = TextStyle(color = colors.secondaryText, fontSize = 11.sp))
                                }
                                IconGlyph(IconKind.ChevronRight, colors.secondaryText, Modifier.size(17.dp))
                            }
                        }
                    }
                }
                "Artists" -> {
                    BasicText("Followed artists", style = TextStyle(color = colors.text, fontSize = 19.sp, fontWeight = FontWeight.Bold))
                    Spacer(Modifier.height(10.dp))
                    if (artists.isEmpty()) {
                        LibraryEmptyState("No followed artists", "Follow artists as you discover music to keep them here.", colors) { onSearchClick("") }
                    } else {
                        artists.forEach { artist ->
                            Row(
                                Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).clickable { onSearchClick(artist.name) }
                                    .padding(vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AsyncImage(model = artist.thumbnails, contentDescription = artist.name, modifier = Modifier.size(54.dp).clip(CircleShape))
                                Spacer(Modifier.width(12.dp))
                                BasicText(artist.name, modifier = Modifier.weight(1f), maxLines = 1, style = TextStyle(color = colors.text, fontSize = 14.sp, fontWeight = FontWeight.SemiBold))
                                IconGlyph(IconKind.ChevronRight, colors.secondaryText, Modifier.size(17.dp))
                            }
                        }
                    }
                }
                else -> {
                    BasicText("Downloaded", style = TextStyle(color = colors.text, fontSize = 19.sp, fontWeight = FontWeight.Bold))
                    Spacer(Modifier.height(10.dp))
                    val downloaded = downloadedSongs.orEmpty()
                    if (downloaded.isEmpty()) {
                        LibraryEmptyState("Nothing downloaded", "Downloads will be available here for offline listening.", colors) { onSearchClick("") }
                    } else {
                        downloaded.forEach { song ->
                            LibrarySongRow(song, colors, palette) { scope.launch { playSong(song) } }
                        }
                    }
                }
            }
        }
    }

    if (showCreatePlaylist) {
        Dialog(onDismissRequest = { showCreatePlaylist = false }) {
            GlassSurface(colors, Modifier.fillMaxWidth(), radius = 26.dp, contentPadding = 20.dp) {
                Column {
                    BasicText("New playlist", style = TextStyle(color = colors.text, fontSize = 20.sp, fontWeight = FontWeight.Bold))
                    Spacer(Modifier.height(12.dp))
                    GlassSurface(colors, Modifier.fillMaxWidth().height(50.dp), radius = 14.dp, contentPadding = 12.dp) {
                        BasicTextField(
                            value = playlistName,
                            onValueChange = { playlistName = it },
                            singleLine = true,
                            textStyle = TextStyle(color = colors.text, fontSize = 14.sp),
                            decorationBox = { inner ->
                                if (playlistName.isEmpty()) BasicText("Playlist name", style = TextStyle(color = colors.secondaryText, fontSize = 14.sp))
                                inner()
                            }
                        )
                    }
                    Spacer(Modifier.height(16.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        BasicText(
                            "Cancel",
                            modifier = Modifier.weight(1f).clip(RoundedCornerShape(12.dp)).clickable { showCreatePlaylist = false }.sizeIn(minHeight = 48.dp).padding(12.dp),
                            style = TextStyle(color = colors.secondaryText, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
                        )
                        GlassSurface(
                            colors,
                            Modifier.weight(1f).height(48.dp).clip(RoundedCornerShape(12.dp)).clickable {
                                val title = playlistName.trim()
                                if (title.isNotEmpty()) {
                                    scope.launch {
                                        playlistRepository.insertLocalPlaylist(
                                            LocalPlaylistEntity(title = title),
                                            successMessage = "Playlist created"
                                        ).collect { }
                                        playlistName = ""
                                        showCreatePlaylist = false
                                    }
                                }
                            },
                            radius = 12.dp,
                            tint = palette.accent.copy(alpha = .14f)
                        ) {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                BasicText("Create", style = TextStyle(color = colors.text, fontSize = 13.sp, fontWeight = FontWeight.Bold))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LibrarySongRow(
    song: SongEntity,
    colors: JuicedColors,
    palette: AccentPalette,
    onClick: () -> Unit
) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(15.dp)).clickable(onClick = onClick).padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AsyncImage(
            model = song.thumbnails,
            contentDescription = song.title,
            modifier = Modifier.size(52.dp).clip(RoundedCornerShape(11.dp))
        )
        Spacer(Modifier.width(11.dp))
        Column(Modifier.weight(1f)) {
            BasicText(song.title, maxLines = 1, style = TextStyle(color = colors.text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold))
            Spacer(Modifier.height(3.dp))
            BasicText(song.artistName.orEmpty().joinToString(), maxLines = 1, style = TextStyle(color = colors.secondaryText, fontSize = 11.sp))
        }
        IconGlyph(IconKind.Play, palette.accent, Modifier.size(15.dp))
    }
}

@Composable
private fun LibraryEmptyState(
    title: String,
    message: String,
    colors: JuicedColors,
    action: () -> Unit
) {
    GlassSurface(colors, Modifier.fillMaxWidth(), radius = 20.dp, contentPadding = 17.dp) {
        Column {
            BasicText(title, style = TextStyle(color = colors.text, fontSize = 15.sp, fontWeight = FontWeight.Bold))
            Spacer(Modifier.height(5.dp))
            BasicText(message, style = TextStyle(color = colors.secondaryText, fontSize = 12.sp, lineHeight = 18.sp))
            Spacer(Modifier.height(10.dp))
            BasicText(
                "Explore music",
                modifier = Modifier.clickable(onClick = action).sizeIn(minHeight = 48.dp).padding(vertical = 5.dp),
                style = TextStyle(color = colors.text, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            )
        }
    }
}

@Composable
private fun BrowsePage(
    palette: AccentPalette,
    onSearch: (String) -> Unit,
    onOpenPlaylist: (String, String) -> Unit
) {
    val colors = LocalJuicedColors.current
    val homeRepository = remember { GlobalContext.get().get<HomeRepository>() }
    val playlistRepository = remember { GlobalContext.get().get<PlaylistRepository>() }
    val player = remember { GlobalContext.get().get<MediaPlayerHandler>() }
    val songRepository = remember { GlobalContext.get().get<SongRepository>() }
    val scope = rememberCoroutineScope()
    var sections by remember { mutableStateOf<List<MoodSection>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var selectedTitle by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedParams by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedMood by remember { mutableStateOf<MoodsMomentObject?>(null) }
    var isLoadingMood by remember { mutableStateOf(false) }
    BackHandler(enabled = selectedTitle != null) {
        selectedTitle = null
        selectedParams = null
        selectedMood = null
        isLoadingMood = false
    }

    LaunchedEffect(homeRepository) {
        homeRepository.getMoodAndMomentsData().collect { response ->
            when (response) {
                is Resource.Success -> {
                    sections = response.data?.sections.orEmpty()
                    isLoading = false
                    error = null
                }
                is Resource.Error -> {
                    isLoading = false
                    error = response.message
                }
            }
        }
    }

    LaunchedEffect(selectedParams) {
        val params = selectedParams ?: return@LaunchedEffect
        isLoadingMood = true
        selectedMood = null
        homeRepository.getMoodData(params).collect { response ->
            when (response) {
                is Resource.Success -> {
                    selectedMood = response.data
                    isLoadingMood = false
                }
                is Resource.Error -> {
                    isLoadingMood = false
                    error = response.message
                }
            }
        }
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(top = 18.dp, bottom = 24.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (selectedTitle != null) {
                GlassIconButton(IconKind.ChevronLeft, "Back to Browse", colors) {
                    selectedTitle = null
                    selectedParams = null
                    selectedMood = null
                }
                Spacer(Modifier.width(12.dp))
            }
            Column(Modifier.weight(1f)) {
                BasicText(
                    selectedTitle ?: "Browse",
                    style = TextStyle(color = colors.text, fontSize = 34.sp, lineHeight = 40.sp, fontWeight = FontWeight.Bold, letterSpacing = (-1.6).sp)
                )
            }
        }
        Spacer(Modifier.height(24.dp))

        if (selectedTitle == null) {
            when {
                isLoading -> BasicText("Loading music categories…", style = TextStyle(color = colors.secondaryText, fontSize = 13.sp))
                sections.isEmpty() -> LibraryEmptyState(
                    "Browse is unavailable",
                    error ?: "Music categories could not be loaded right now.",
                    colors,
                    action = { onSearch("") }
                )
                else -> sections.forEach { section ->
                    BasicText(
                        section.title,
                        style = TextStyle(color = colors.text, fontSize = 21.sp, fontWeight = FontWeight.Bold, letterSpacing = (-.5).sp)
                    )
                    Spacer(Modifier.height(12.dp))
                    section.items.chunked(2).forEach { pair ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            pair.forEach { item ->
                                GlassSurface(
                                    colors = colors,
                                    modifier = Modifier.weight(1f).height(88.dp)
                                        .clip(RoundedCornerShape(18.dp))
                                        .clickable {
                                            selectedTitle = item.title
                                            selectedParams = item.params
                                        },
                                    radius = 18.dp,
                                    tint = colors.text.copy(alpha = if (colors.isDark) .075f else .055f),
                                    contentPadding = 14.dp
                                ) {
                                    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
                                        BasicText(
                                            item.title,
                                            maxLines = 2,
                                            style = TextStyle(color = colors.text, fontSize = 15.sp, fontWeight = FontWeight.Bold, lineHeight = 18.sp)
                                        )
                                                        }
                                }
                            }
                            if (pair.size == 1) Spacer(Modifier.weight(1f))
                        }
                        Spacer(Modifier.height(10.dp))
                    }
                    Spacer(Modifier.height(20.dp))
                }
            }
        } else {
            when {
                isLoadingMood -> BasicText("Finding this collection…", style = TextStyle(color = colors.secondaryText, fontSize = 13.sp))
                selectedMood == null -> LibraryEmptyState(
                    "Collection unavailable",
                    error ?: "This category could not be loaded.",
                    colors,
                    action = { onSearch(selectedTitle.orEmpty()) }
                )
                else -> selectedMood!!.items.forEach { group ->
                    BasicText(
                        group.header,
                        style = TextStyle(color = colors.text, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(
                        Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        group.contents.forEach { item ->
                            GlassSurface(
                                colors = colors,
                                modifier = Modifier.width(148.dp).clip(RoundedCornerShape(19.dp))
                                    .clickable {
                                        scope.launch {
                                            if (!item.videoId.isNullOrBlank()) {
                                                val videoId = item.videoId
                                                scope.launch {
                                                    runCatching {
                                                        startYouTubeQueue(
                                                            player,
                                                            songRepository,
                                                            YouTubeWatchEndpoint(videoId = videoId, playlistId = "RDAMVM$videoId"),
                                                            "${item.title} Radio"
                                                        )
                                                    }
                                                }
                                            } else if (item.playlistBrowseId.isNotBlank()) {
                                                onOpenPlaylist(item.playlistBrowseId, item.title)
                                            }
                                        }
                                    },
                                radius = 19.dp,
                                contentPadding = 9.dp
                            ) {
                                Column {
                                    AsyncImage(
                                        model = item.thumbnails?.lastOrNull()?.url,
                                        contentDescription = item.title,
                                        modifier = Modifier.fillMaxWidth().aspectRatio(1f).clip(RoundedCornerShape(13.dp))
                                    )
                                    Spacer(Modifier.height(9.dp))
                                    BasicText(item.title, maxLines = 2, style = TextStyle(color = colors.text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold))
                                    Spacer(Modifier.height(4.dp))
                                    BasicText(item.subtitle, maxLines = 1, style = TextStyle(color = colors.secondaryText, fontSize = 10.sp))
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(24.dp))
                }
            }
        }
    }
}


@Composable
private fun SearchPage(
    palette: AccentPalette,
    query: String,
    pendingDetail: PendingMediaDetail?,
    onQueryChanged: (String) -> Unit,
    onDetailConsumed: () -> Unit
) {
    val colors = LocalJuicedColors.current
    val searchRepository = remember { GlobalContext.get().get<SearchRepository>() }
    val mediaPlayerHandler = remember { GlobalContext.get().get<MediaPlayerHandler>() }
    val songRepository = remember { GlobalContext.get().get<SongRepository>() }
    val homeRepository = remember { GlobalContext.get().get<HomeRepository>() }
    val albumRepository = remember { GlobalContext.get().get<AlbumRepository>() }
    val artistRepository = remember { GlobalContext.get().get<ArtistRepository>() }
    val playlistRepository = remember { GlobalContext.get().get<PlaylistRepository>() }
    val localPlaylistRepository = remember { GlobalContext.get().get<LocalPlaylistRepository>() }
    val localPlaylists by localPlaylistRepository.getAllLocalPlaylists().collectAsStateWithLifecycle(initialValue = emptyList())
    val scope = rememberCoroutineScope()
    var songForPlaylist by remember { mutableStateOf<SongsResult?>(null) }

    var category by rememberSaveable { mutableStateOf("Songs") }
    var songs by remember { mutableStateOf<List<SongsResult>>(emptyList()) }
    var artists by remember { mutableStateOf<List<ArtistsResult>>(emptyList()) }
    var albums by remember { mutableStateOf<List<AlbumsResult>>(emptyList()) }
    var playlists by remember { mutableStateOf<List<PlaylistsResult>>(emptyList()) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    var detailTitle by remember { mutableStateOf<String?>(null) }
    var detailSubtitle by remember { mutableStateOf("") }
    var detailArtwork by remember { mutableStateOf<String?>(null) }
    var detailTracks by remember { mutableStateOf<List<Track>>(emptyList()) }
    var detailAlbums by remember { mutableStateOf<List<HomeContent>>(emptyList()) }
    var detailSingles by remember { mutableStateOf<List<HomeContent>>(emptyList()) }
    var detailPlaylistId by remember { mutableStateOf<String?>(null) }
    var detailPlaylistContinuation by remember { mutableStateOf<String?>(null) }
    var detailPlaylistType by remember { mutableStateOf(PlaylistType.PLAYLIST) }
    var detailArtistChannelId by remember { mutableStateOf<String?>(null) }
    var detailArtistFollowed by remember { mutableStateOf(false) }
    var detailIsLoading by remember { mutableStateOf(false) }
    var detailRequestId by remember { mutableIntStateOf(0) }
    BackHandler(enabled = detailTitle != null) {
        detailTitle = null
        detailSubtitle = ""
        detailArtwork = null
        detailTracks = emptyList()
        detailAlbums = emptyList()
        detailSingles = emptyList()
        detailPlaylistId = null
        detailPlaylistContinuation = null
        detailArtistChannelId = null
        detailIsLoading = false
        detailRequestId++
    }

    LaunchedEffect(query, category) {
        val term = query.trim()
        songs = emptyList()
        artists = emptyList()
        albums = emptyList()
        playlists = emptyList()
        errorMessage = null
        isLoading = term.length >= 2
        if (term.length < 2) {
            songs = emptyList()
            artists = emptyList()
            albums = emptyList()
            playlists = emptyList()
            isLoading = false
            return@LaunchedEffect
        }
        try {
            delay(180)
            when (category) {
            "Songs" -> searchRepository.getSearchDataSong(term).collect { response ->
                when (response) {
                    is Resource.Success -> { songs = response.data.orEmpty(); isLoading = false }
                    is Resource.Error -> { songs = response.data.orEmpty(); errorMessage = response.message; isLoading = false }
                }
            }
            "Artists" -> searchRepository.getSearchDataArtist(term).collect { response ->
                when (response) {
                    is Resource.Success -> { artists = response.data.orEmpty(); isLoading = false }
                    is Resource.Error -> { artists = response.data.orEmpty(); errorMessage = response.message; isLoading = false }
                }
            }
            "Albums" -> searchRepository.getSearchDataAlbum(term).collect { response ->
                when (response) {
                    is Resource.Success -> { albums = response.data.orEmpty(); isLoading = false }
                    is Resource.Error -> { albums = response.data.orEmpty(); errorMessage = response.message; isLoading = false }
                }
            }
            else -> searchRepository.getSearchDataPlaylist(term).collect { response ->
                when (response) {
                    is Resource.Success -> { playlists = response.data.orEmpty(); isLoading = false }
                    is Resource.Error -> { playlists = response.data.orEmpty(); errorMessage = response.message; isLoading = false }
                }
            }
            }
        } catch (exception: kotlinx.coroutines.CancellationException) {
            throw exception
        } catch (exception: Exception) {
            errorMessage = exception.message ?: "Search failed. Please try again."
        } finally {
            isLoading = false
        }
    }

    suspend fun playTrackList(
        tracks: List<Track>,
        title: String,
        playlistId: String?,
        playlistType: PlaylistType,
        index: Int = 0,
        continuation: String? = null
    ) {
        if (tracks.isEmpty()) return
        val safeIndex = index.coerceIn(tracks.indices)
        val firstTrack = tracks[safeIndex]
        mediaPlayerHandler.reset()
        mediaPlayerHandler.setQueueData(
            QueueData.Data(
                listTracks = tracks,
                firstPlayedTrack = firstTrack,
                playlistId = playlistId,
                playlistName = title,
                playlistType = playlistType,
                continuation = continuation
            )
        )
        val clickType = when (playlistType) {
            PlaylistType.ALBUM -> Config.ALBUM_CLICK
            PlaylistType.RADIO -> Config.RADIO_CLICK
            else -> Config.PLAYLIST_CLICK
        }
        mediaPlayerHandler.loadMediaItem(firstTrack, clickType, safeIndex)
    }

    fun playSearchSong(song: SongsResult, source: List<SongsResult>) {
        val track = song.toTrack()
        val tracks = source.map { it.toTrack() }
        val selectedIndex = tracks.indexOfFirst { it.videoId == track.videoId }.coerceAtLeast(0)
        scope.launch {
            mediaPlayerHandler.reset()
            mediaPlayerHandler.setQueueData(
                QueueData.Data(
                    listTracks = tracks,
                    firstPlayedTrack = track,
                    playlistId = null,
                    playlistName = "Search results for $query",
                    playlistType = PlaylistType.PLAYLIST
                )
            )
            mediaPlayerHandler.loadMediaItem(track, Config.SONG_CLICK, selectedIndex)
        }
    }

    fun openTrackRadio(song: SongsResult) {
        val track = song.toTrack()
        scope.launch {
            val radioId = "RDAMVM${track.videoId}"
            val endpoint = YouTubeWatchEndpoint(videoId = track.videoId, playlistId = radioId)
            try {
                val response = songRepository.getRadioFromEndpoint(endpoint).first()
                if (response is Resource.Success) {
                    val data = response.data
                    val tracks = data?.first.orEmpty()
                    if (tracks.isNotEmpty()) {
                        mediaPlayerHandler.reset()
                        mediaPlayerHandler.setQueueData(
                            QueueData.Data(
                                listTracks = tracks,
                                firstPlayedTrack = tracks.first(),
                                playlistId = radioId,
                                playlistName = "${track.title} Radio",
                                playlistType = PlaylistType.RADIO,
                                continuation = data?.second
                            )
                        )
                        mediaPlayerHandler.loadMediaItem(tracks.first(), Config.RADIO_CLICK, 0)
                    } else {
                        errorMessage = "YouTube Music returned an empty radio."
                    }
                } else {
                    errorMessage = response.message ?: "Could not start song radio."
                }
            } catch (exception: kotlinx.coroutines.CancellationException) {
                throw exception
            } catch (exception: Exception) {
                errorMessage = exception.message ?: "Could not start song radio."
            }
        }
    }

    fun openAlbum(album: AlbumsResult) {
        scope.launch {
            val requestId = ++detailRequestId
            detailIsLoading = true
            errorMessage = null
            detailTitle = album.title
            detailSubtitle = album.artists.joinToString { it.name }
            detailArtwork = album.thumbnails.lastOrNull()?.url
            detailTracks = emptyList()
            detailAlbums = emptyList()
            detailSingles = emptyList()
            detailPlaylistId = null
            detailPlaylistContinuation = null
            detailPlaylistType = PlaylistType.ALBUM
            detailArtistChannelId = null
            detailArtistFollowed = false
            try {
                val response = albumRepository.getAlbumData(album.browseId).first()
                if (requestId != detailRequestId) return@launch
                if (response is Resource.Success) {
                    val data: AlbumBrowse? = response.data
                    if (data != null) {
                        detailTitle = data.title
                        detailSubtitle = listOfNotNull(data.year, data.type, data.artists.joinToString { it.name }).joinToString(" · ")
                        detailArtwork = data.thumbnails?.lastOrNull()?.url ?: detailArtwork
                        detailTracks = data.tracks
                        detailPlaylistId = data.audioPlaylistId
                        if (!data.audioPlaylistId.isNullOrBlank()) {
                            val fullAlbum = playlistRepository.getFullPlaylistData(data.audioPlaylistId, "Song").first()
                            if (requestId != detailRequestId) return@launch
                            val fullAlbumData = fullAlbum.data
                            if (fullAlbum is Resource.Success && fullAlbumData != null && fullAlbumData.tracks.isNotEmpty()) {
                                detailTracks = fullAlbumData.tracks
                                detailPlaylistId = fullAlbumData.id
                            }
                        }
                    } else {
                        errorMessage = "Album details are unavailable."
                    }
                } else if (response is Resource.Error) {
                    errorMessage = response.message
                }
            } catch (exception: kotlinx.coroutines.CancellationException) {
                throw exception
            } catch (exception: Exception) {
                if (requestId == detailRequestId) errorMessage = exception.message ?: "Could not load album."
            } finally {
                if (requestId == detailRequestId) detailIsLoading = false
            }
        }
    }

    fun openArtist(artist: ArtistsResult) {
        scope.launch {
            val requestId = ++detailRequestId
            detailIsLoading = true
            errorMessage = null
            detailTitle = artist.artist
            detailSubtitle = "Artist"
            detailArtwork = artist.thumbnails.lastOrNull()?.url
            detailArtistChannelId = artist.browseId
            detailArtistFollowed = false
            detailTracks = emptyList()
            detailAlbums = emptyList()
            detailSingles = emptyList()
            detailPlaylistId = null
            detailPlaylistContinuation = null
            detailPlaylistType = PlaylistType.PLAYLIST
            try {
                val response = artistRepository.getArtistData(artist.browseId).first()
                if (requestId != detailRequestId) return@launch
                if (response is Resource.Success) {
                    val data: ArtistBrowse? = response.data
                    if (data != null) {
                        detailTitle = data.name
                        detailSubtitle = data.subscribers ?: "Artist"
                        detailArtwork = data.thumbnails?.lastOrNull()?.url ?: detailArtwork
                        detailArtistChannelId = data.channelId ?: artist.browseId
                        detailArtistFollowed = artistRepository.getArtistById(detailArtistChannelId!!).first()?.followed == true

                        val initialTracks = data.songs?.results.orEmpty().map { item ->
                            val seconds = item.durationSeconds
                            Track(
                                album = item.album,
                                artists = item.artists,
                                duration = "${seconds / 60}:${(seconds % 60).toString().padStart(2, '0')}",
                                durationSeconds = seconds,
                                isAvailable = item.isAvailable,
                                isExplicit = item.isExplicit,
                                likeStatus = item.likeStatus,
                                thumbnails = item.thumbnails,
                                title = item.title,
                                videoId = item.videoId,
                                videoType = item.videoType,
                                category = null,
                                feedbackTokens = null,
                                resultType = null
                            )
                        }
                        detailTracks = initialTracks

                        val songsBrowseId = data.songs?.browseId
                        if (!songsBrowseId.isNullOrBlank()) {
                            val moreSongs = homeRepository.getBrowsePage(
                                songsBrowseId,
                                data.songs?.params,
                                "Song"
                            ).first()
                            if (requestId != detailRequestId) return@launch
                            if (moreSongs is Resource.Success) {
                                val expanded = moreSongs.data?.contents.orEmpty().mapNotNull { it.toTrackOrNull() }
                                if (expanded.isNotEmpty()) detailTracks = expanded
                            }
                        }

                        val fallbackAlbums = data.albums?.results.orEmpty().map { album ->
                            HomeContent(
                                album = null,
                                artists = null,
                                description = album.year,
                                isExplicit = album.isExplicit,
                                playlistId = null,
                                browseId = album.browseId,
                                thumbnails = album.thumbnails,
                                title = album.title,
                                videoId = null,
                                views = null
                            )
                        }
                        val albumBrowseId = data.albums?.browseId?.toString()?.takeIf { it.isNotBlank() }
                        detailAlbums = fallbackAlbums
                        if (albumBrowseId != null) {
                            val albumPage = homeRepository.getBrowsePage(albumBrowseId, data.albums?.params, "Song").first()
                            if (requestId != detailRequestId) return@launch
                            if (albumPage is Resource.Success) {
                                val expanded = albumPage.data?.contents.orEmpty().filter { !it.browseId.isNullOrBlank() }
                                if (expanded.isNotEmpty()) detailAlbums = expanded
                            }
                        }

                        val fallbackSingles = data.singles?.results.orEmpty().map { single ->
                            HomeContent(
                                album = null,
                                artists = null,
                                description = single.year,
                                isExplicit = null,
                                playlistId = null,
                                browseId = single.browseId,
                                thumbnails = single.thumbnails,
                                title = single.title,
                                videoId = null,
                                views = null
                            )
                        }
                        detailSingles = fallbackSingles
                        val singlesBrowseId = data.singles?.browseId?.takeIf { it.isNotBlank() }
                        if (singlesBrowseId != null) {
                            val singlesPage = homeRepository.getBrowsePage(singlesBrowseId, data.singles?.params, "Song").first()
                            if (requestId != detailRequestId) return@launch
                            if (singlesPage is Resource.Success) {
                                val expanded = singlesPage.data?.contents.orEmpty().filter { !it.browseId.isNullOrBlank() }
                                if (expanded.isNotEmpty()) detailSingles = expanded
                            }
                        }
                    } else {
                        errorMessage = "Artist details are unavailable."
                    }
                } else if (response is Resource.Error) {
                    errorMessage = response.message
                }
            } catch (exception: kotlinx.coroutines.CancellationException) {
                throw exception
            } catch (exception: Exception) {
                if (requestId == detailRequestId) errorMessage = exception.message ?: "Could not load artist."
            } finally {
                if (requestId == detailRequestId) detailIsLoading = false
            }
        }
    }

    fun openArtistAlbum(item: HomeContent) {
        val browseId = item.browseId ?: return
        scope.launch {
            val requestId = ++detailRequestId
            detailIsLoading = true
            errorMessage = null
            detailTitle = item.title
            detailSubtitle = item.description.orEmpty()
            detailArtwork = item.thumbnails.lastOrNull()?.url ?: detailArtwork
            detailTracks = emptyList()
            detailAlbums = emptyList()
            detailSingles = emptyList()
            detailArtistChannelId = null
            detailArtistFollowed = false
            detailPlaylistId = null
            detailPlaylistType = PlaylistType.ALBUM
            try {
                val response = albumRepository.getAlbumData(browseId).first()
                if (requestId != detailRequestId) return@launch
                if (response is Resource.Success) {
                    val data: AlbumBrowse? = response.data
                    if (data != null) {
                        detailTitle = data.title
                        detailSubtitle = listOfNotNull(data.year, data.type, data.artists.joinToString { it.name }).joinToString(" · ")
                        detailArtwork = data.thumbnails?.lastOrNull()?.url ?: detailArtwork
                        detailTracks = data.tracks
                        detailPlaylistId = data.audioPlaylistId
                        if (!data.audioPlaylistId.isNullOrBlank()) {
                            val fullAlbum = playlistRepository.getFullPlaylistData(data.audioPlaylistId, "Song").first()
                            if (requestId != detailRequestId) return@launch
                            val fullAlbumData = fullAlbum.data
                            if (fullAlbum is Resource.Success && fullAlbumData != null && fullAlbumData.tracks.isNotEmpty()) {
                                detailTracks = fullAlbumData.tracks
                                detailPlaylistId = fullAlbumData.id
                            }
                        }
                    } else {
                        errorMessage = "Album details are unavailable."
                    }
                } else if (response is Resource.Error) {
                    errorMessage = response.message
                }
            } catch (exception: kotlinx.coroutines.CancellationException) {
                throw exception
            } catch (exception: Exception) {
                if (requestId == detailRequestId) errorMessage = exception.message ?: "Could not load album."
            } finally {
                if (requestId == detailRequestId) detailIsLoading = false
            }
        }
    }

    fun openPlaylist(playlist: PlaylistsResult) {
        scope.launch {
            val requestId = ++detailRequestId
            detailIsLoading = true
            errorMessage = null
            detailTitle = playlist.title
            detailSubtitle = playlist.author
            detailArtwork = playlist.thumbnails.lastOrNull()?.url
            detailTracks = emptyList()
            detailAlbums = emptyList()
            detailSingles = emptyList()
            detailPlaylistId = null
            detailPlaylistContinuation = null
            detailPlaylistType = if (playlist.browseId.isRadioQueueId()) PlaylistType.RADIO else PlaylistType.PLAYLIST
            detailArtistChannelId = null
            detailArtistFollowed = false
            try {
                if (playlist.browseId.isRadioQueueId()) {
                    val response = playlistRepository.getPlaylistData(playlist.browseId, "Song").first()
                    if (requestId != detailRequestId) return@launch
                    if (response is Resource.Success) {
                        val data = response.data?.first
                        if (data != null) {
                            detailTitle = data.title
                            detailSubtitle = listOf(data.author.name, data.trackCount.toString() + " songs").filter { it.isNotBlank() }.joinToString(" · ")
                            detailArtwork = data.thumbnails.lastOrNull()?.url ?: detailArtwork
                            detailTracks = data.tracks
                            detailPlaylistId = data.id
                            detailPlaylistContinuation = response.data?.second
                        } else {
                            errorMessage = "Radio details are unavailable."
                        }
                    } else if (response is Resource.Error) {
                        errorMessage = response.message
                    }
                } else {
                    val response = playlistRepository.getFullPlaylistData(playlist.browseId, "Song").first()
                    if (requestId != detailRequestId) return@launch
                    if (response is Resource.Success) {
                        val data = response.data
                        if (data != null) {
                            detailTitle = data.title
                            detailSubtitle = listOf(data.author.name, data.trackCount.toString() + " songs").filter { it.isNotBlank() }.joinToString(" · ")
                            detailArtwork = data.thumbnails.lastOrNull()?.url ?: detailArtwork
                            detailTracks = data.tracks
                            detailPlaylistId = data.id
                        } else {
                            errorMessage = "Playlist details are unavailable."
                        }
                    } else if (response is Resource.Error) {
                        errorMessage = response.message
                    }
                }
            } catch (exception: kotlinx.coroutines.CancellationException) {
                throw exception
            } catch (exception: Exception) {
                if (requestId == detailRequestId) errorMessage = exception.message ?: "Could not load playlist."
            } finally {
                if (requestId == detailRequestId) detailIsLoading = false
            }
        }
    }


    fun openPendingDetail(pending: PendingMediaDetail) {
        scope.launch {
            val requestId = ++detailRequestId
            detailIsLoading = true
            errorMessage = null
            detailTitle = pending.title
            detailSubtitle = pending.subtitle
            detailArtwork = pending.artwork
            detailTracks = emptyList()
            detailAlbums = emptyList()
            detailSingles = emptyList()
            detailPlaylistId = null
            detailPlaylistContinuation = null
            detailArtistChannelId = null
            detailArtistFollowed = false
            detailPlaylistType = when {
                pending.isAlbum -> PlaylistType.ALBUM
                pending.id.isRadioQueueId() -> PlaylistType.RADIO
                else -> PlaylistType.PLAYLIST
            }
            try {
                if (pending.isAlbum) {
                    val response = albumRepository.getAlbumData(pending.id).first()
                    if (requestId != detailRequestId) return@launch
                    if (response is Resource.Success) {
                        val data = response.data
                        if (data != null) {
                            detailTitle = data.title
                            detailSubtitle = listOfNotNull(data.year, data.type, data.artists.joinToString { it.name }).joinToString(" · ")
                            detailArtwork = data.thumbnails?.lastOrNull()?.url ?: detailArtwork
                            detailTracks = data.tracks
                            detailPlaylistId = data.audioPlaylistId
                            if (!data.audioPlaylistId.isNullOrBlank()) {
                                val full = playlistRepository.getFullPlaylistData(data.audioPlaylistId, "Song").first()
                                if (requestId != detailRequestId) return@launch
                                if (full is Resource.Success) {
                                    detailTracks = full.data?.tracks.orEmpty().ifEmpty { detailTracks }
                                    detailPlaylistId = full.data?.id ?: data.audioPlaylistId
                                }
                            }
                        } else errorMessage = "Album details are unavailable."
                    } else if (response is Resource.Error) errorMessage = response.message
                } else if (pending.id.isRadioQueueId()) {
                    val response = playlistRepository.getPlaylistData(pending.id, "Song").first()
                    if (requestId != detailRequestId) return@launch
                    if (response is Resource.Success) {
                        val data = response.data
                        val playlist = data?.first
                        if (playlist != null) {
                            detailTitle = playlist.title
                            detailSubtitle = listOf(playlist.author.name, "${playlist.trackCount} songs").filter { it.isNotBlank() }.joinToString(" · ")
                            detailArtwork = playlist.thumbnails.lastOrNull()?.url ?: detailArtwork
                            detailTracks = playlist.tracks
                            detailPlaylistId = playlist.id
                            detailPlaylistContinuation = data.second
                        } else errorMessage = "Radio details are unavailable."
                    } else if (response is Resource.Error) errorMessage = response.message
                } else {
                    val response = playlistRepository.getFullPlaylistData(pending.id, "Song").first()
                    if (requestId != detailRequestId) return@launch
                    if (response is Resource.Success) {
                        val data = response.data
                        if (data != null) {
                            detailTitle = data.title
                            detailSubtitle = listOf(data.author.name, "${data.trackCount} songs").filter { it.isNotBlank() }.joinToString(" · ")
                            detailArtwork = data.thumbnails.lastOrNull()?.url ?: detailArtwork
                            detailTracks = data.tracks
                            detailPlaylistId = data.id
                        } else errorMessage = "Chart playlist details are unavailable."
                    } else if (response is Resource.Error) errorMessage = response.message
                }
            } catch (exception: kotlinx.coroutines.CancellationException) {
                throw exception
            } catch (exception: Exception) {
                if (requestId == detailRequestId) errorMessage = exception.message ?: "Could not open this collection."
            } finally {
                if (requestId == detailRequestId) detailIsLoading = false
            }
        }
    }


    LaunchedEffect(pendingDetail) {
        pendingDetail?.let {
            openPendingDetail(it)
            onDetailConsumed()
        }
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(top = 26.dp, bottom = 18.dp)
    ) {
        if (detailTitle != null) {
            Box(
                Modifier.fillMaxWidth().height(244.dp)
                    .clip(RoundedCornerShape(22.dp))
            ) {
                AsyncImage(
                    model = detailArtwork,
                    contentDescription = detailTitle,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = androidx.compose.ui.layout.ContentScale.Crop
                )
                Box(
                    Modifier.fillMaxSize().background(
                        Brush.verticalGradient(
                            listOf(Color.Black.copy(alpha = .04f), Color.Black.copy(alpha = .18f), Color.Black.copy(alpha = .82f))
                        )
                    )
                )
                GlassIconButton(IconKind.ChevronLeft, "Back to search", colors) {
                    detailTitle = null
                    detailSubtitle = ""
                    detailArtwork = null
                    detailTracks = emptyList()
                    detailAlbums = emptyList()
                    detailSingles = emptyList()
                    detailPlaylistId = null
                    detailArtistChannelId = null
                    detailArtistFollowed = false
                }
                Column(
                    Modifier.align(Alignment.BottomStart).padding(start = 20.dp, end = 84.dp, bottom = 19.dp)
                ) {
                    BasicText(
                        detailTitle.orEmpty(),
                        maxLines = 2,
                        style = TextStyle(color = Color.White, fontSize = 27.sp, lineHeight = 31.sp, fontWeight = FontWeight.Bold, letterSpacing = (-.7).sp)
                    )
                    if (detailSubtitle.isNotBlank()) {
                        Spacer(Modifier.height(5.dp))
                        BasicText(
                            detailSubtitle,
                            maxLines = 2,
                            style = TextStyle(color = Color.White.copy(alpha = .82f), fontSize = 12.sp, lineHeight = 16.sp)
                        )
                    }
                }
                if (detailTracks.isNotEmpty()) {
                    Box(
                        Modifier.align(Alignment.BottomEnd).padding(end = 18.dp, bottom = 19.dp)
                            .size(52.dp).clip(CircleShape)
                            .background(Color.White)
                            .clickable {
                                scope.launch {
                                    playTrackList(
                                        detailTracks,
                                        detailTitle.orEmpty(),
                                        detailPlaylistId,
                                        detailPlaylistType,
                                        continuation = detailPlaylistContinuation
                                    )
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        IconGlyph(IconKind.Play, Color.Black, Modifier.size(20.dp))
                    }
                }
            }
            Spacer(Modifier.height(18.dp))
            if (detailArtistChannelId != null && (detailAlbums.isNotEmpty() || detailSingles.isNotEmpty())) {
                if (detailAlbums.isNotEmpty()) {
                    BasicText("Albums", style = TextStyle(color = colors.text, fontSize = 19.sp, fontWeight = FontWeight.Bold))
                    Spacer(Modifier.height(10.dp))
                    Row(
                        Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        detailAlbums.forEach { item ->
                            Column(
                                Modifier.width(132.dp).clip(RoundedCornerShape(13.dp))
                                    .clickable { openArtistAlbum(item) }
                            ) {
                                AsyncImage(
                                    model = item.thumbnails.lastOrNull()?.url,
                                    contentDescription = item.title,
                                    modifier = Modifier.fillMaxWidth().aspectRatio(1f).clip(RoundedCornerShape(12.dp)),
                                    contentScale = androidx.compose.ui.layout.ContentScale.Crop
                                )
                                Spacer(Modifier.height(7.dp))
                                BasicText(item.title, maxLines = 2, style = TextStyle(color = colors.text, fontSize = 12.sp, lineHeight = 15.sp, fontWeight = FontWeight.SemiBold))
                                BasicText(item.description.orEmpty(), maxLines = 1, style = TextStyle(color = colors.secondaryText, fontSize = 10.sp))
                            }
                        }
                    }
                    Spacer(Modifier.height(19.dp))
                }
                if (detailSingles.isNotEmpty()) {
                    BasicText("Singles & EPs", style = TextStyle(color = colors.text, fontSize = 19.sp, fontWeight = FontWeight.Bold))
                    Spacer(Modifier.height(10.dp))
                    Row(
                        Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        detailSingles.forEach { item ->
                            Column(
                                Modifier.width(132.dp).clip(RoundedCornerShape(13.dp))
                                    .clickable { openArtistAlbum(item) }
                            ) {
                                AsyncImage(
                                    model = item.thumbnails.lastOrNull()?.url,
                                    contentDescription = item.title,
                                    modifier = Modifier.fillMaxWidth().aspectRatio(1f).clip(RoundedCornerShape(12.dp)),
                                    contentScale = androidx.compose.ui.layout.ContentScale.Crop
                                )
                                Spacer(Modifier.height(7.dp))
                                BasicText(item.title, maxLines = 2, style = TextStyle(color = colors.text, fontSize = 12.sp, lineHeight = 15.sp, fontWeight = FontWeight.SemiBold))
                                BasicText(item.description.orEmpty(), maxLines = 1, style = TextStyle(color = colors.secondaryText, fontSize = 10.sp))
                            }
                        }
                    }
                    Spacer(Modifier.height(19.dp))
                }
            }
            if (detailArtistChannelId != null) {
                GlassSurface(
                    colors = colors,
                    modifier = Modifier.clip(RoundedCornerShape(14.dp)).clickable {
                        val channelId = detailArtistChannelId ?: return@clickable
                        scope.launch {
                            val next = !detailArtistFollowed
                            artistRepository.updateFollowedStatus(channelId, if (next) 1 else 0)
                            detailArtistFollowed = next
                        }
                    },
                    radius = 14.dp,
                    tint = if (detailArtistFollowed) palette.accent.copy(alpha = .14f) else Color.Transparent,
                    contentPadding = 12.dp
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconGlyph(
                            if (detailArtistFollowed) IconKind.Check else IconKind.Plus,
                            colors.text,
                            Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(7.dp))
                        BasicText(
                            if (detailArtistFollowed) "Following" else "Follow artist",
                            style = TextStyle(color = colors.text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))
            }
            Spacer(Modifier.height(18.dp))
            if (detailTracks.isNotEmpty()) {
                Row(
                    Modifier.fillMaxWidth().padding(bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BasicText(
                        if (detailArtistChannelId != null) "Songs" else "Tracks",
                        style = TextStyle(color = colors.text, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                    )
                    Spacer(Modifier.weight(1f))
                    BasicText(
                        "${detailTracks.size} songs",
                        style = TextStyle(color = colors.secondaryText, fontSize = 11.sp)
                    )
                }
                detailTracks.forEachIndexed { index, track ->
                    Row(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).clickable {
                            scope.launch {
                                playTrackList(
                                    detailTracks,
                                    detailTitle.orEmpty(),
                                    detailPlaylistId,
                                    detailPlaylistType,
                                    index,
                                    detailPlaylistContinuation
                                )
                            }
                        }.padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AsyncImage(
                            model = track.thumbnails?.lastOrNull()?.url,
                            contentDescription = track.title,
                            modifier = Modifier.size(48.dp).clip(RoundedCornerShape(11.dp))
                        )
                        Spacer(Modifier.width(11.dp))
                        Column(Modifier.weight(1f)) {
                            BasicText(track.title, maxLines = 1, style = TextStyle(color = colors.text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold))
                            Spacer(Modifier.height(3.dp))
                            BasicText(track.artists.orEmpty().joinToString { it.name }, maxLines = 1, style = TextStyle(color = colors.secondaryText, fontSize = 11.sp))
                        }
                        IconGlyph(IconKind.Play, palette.accent, Modifier.size(15.dp))
                    }
                }
            } else if (detailIsLoading) {
                BasicText("Loading tracks…", style = TextStyle(color = colors.secondaryText, fontSize = 13.sp))
            } else {
                LibraryEmptyState("No tracks available", errorMessage ?: "This catalogue entry did not return any playable tracks.", colors) {
                    detailTitle?.let { onQueryChanged(it); category = "Songs"; detailTitle = null }
                }
            }
        } else {
            BasicText("Search", style = TextStyle(color = colors.text, fontSize = 34.sp, lineHeight = 40.sp, fontWeight = FontWeight.Bold, letterSpacing = (-1.6).sp))
            Spacer(Modifier.height(20.dp))
            GlassSurface(
                colors = colors,
                modifier = Modifier.fillMaxWidth().height(56.dp),
                radius = 20.dp
            ) {
                Row(Modifier.fillMaxSize().padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconGlyph(IconKind.Search, colors.secondaryText, Modifier.size(19.dp))
                    Spacer(Modifier.width(12.dp))
                    BasicTextField(
                        value = query,
                        onValueChange = onQueryChanged,
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        cursorBrush = SolidColor(palette.accent),
                        textStyle = TextStyle(color = colors.text, fontSize = 15.sp),
                        decorationBox = { inner ->
                            if (query.isEmpty()) BasicText("Songs, artists, albums or playlists…", style = TextStyle(color = colors.secondaryText, fontSize = 14.sp))
                            inner()
                        }
                    )
                    if (query.isNotEmpty()) {
                        Box(
                            Modifier.size(36.dp).clip(CircleShape)
                                .clickable { onQueryChanged("") },
                            contentAlignment = Alignment.Center
                        ) {
                            IconGlyph(IconKind.Close, colors.secondaryText, Modifier.size(16.dp))
                        }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(
                Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                listOf("Songs", "Artists", "Albums", "Playlists").forEach { item ->
                    GlassSurface(
                        colors = colors,
                        modifier = Modifier.clip(RoundedCornerShape(13.dp)).clickable { category = item }.sizeIn(minHeight = 48.dp),
                        radius = 13.dp,
                        tint = if (category == item) palette.accent.copy(alpha = .14f) else Color.Transparent,
                        contentPadding = 11.dp
                    ) {
                        BasicText(
                            item,
                            style = TextStyle(color = if (category == item) colors.text else colors.secondaryText, fontSize = 12.sp, fontWeight = if (category == item) FontWeight.Bold else FontWeight.Medium)
                        )
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            when {
                isLoading -> BasicText("Searching YouTube Music…", style = TextStyle(color = colors.secondaryText, fontSize = 13.sp))
                errorMessage != null && songs.isEmpty() && artists.isEmpty() && albums.isEmpty() && playlists.isEmpty() -> BasicText(errorMessage ?: "Search failed", style = TextStyle(color = colors.secondaryText, fontSize = 13.sp))
                query.trim().length < 2 -> BasicText("Search the catalogue by track, artist, album or playlist.", style = TextStyle(color = colors.secondaryText, fontSize = 13.sp))
                else -> when (category) {
                    "Songs" -> {
                        if (songs.isEmpty()) BasicText("No songs found.", style = TextStyle(color = colors.secondaryText, fontSize = 13.sp))
                        songs.take(30).forEach { song ->
                            Row(
                                Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
                                    .clickable { playSearchSong(song, songs) }
                                    .padding(vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AsyncImage(
                                    model = song.thumbnails?.lastOrNull()?.url,
                                    contentDescription = song.title,
                                    modifier = Modifier.size(50.dp).clip(RoundedCornerShape(12.dp)),
                                    contentScale = androidx.compose.ui.layout.ContentScale.Crop
                                )
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    BasicText(
                                        song.title ?: "Unknown track",
                                        maxLines = 1,
                                        style = TextStyle(color = colors.text, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                    )
                                    Spacer(Modifier.height(3.dp))
                                    BasicText(
                                        song.artists.orEmpty().joinToString { it.name },
                                        maxLines = 1,
                                        style = TextStyle(color = colors.secondaryText, fontSize = 11.sp)
                                    )
                                }
                                Box(
                                    Modifier.size(36.dp).clip(CircleShape)
                                        .clickable { songForPlaylist = song },
                                    contentAlignment = Alignment.Center
                                ) {
                                    IconGlyph(IconKind.Plus, colors.secondaryText, Modifier.size(18.dp))
                                }
                                Spacer(Modifier.width(4.dp))
                                Box(
                                    Modifier.size(44.dp).clip(CircleShape)
                                        .clickable(onClick = { openTrackRadio(song) }, role = Role.Button)
                                        .semantics { contentDescription = "Start song radio" },
                                    contentAlignment = Alignment.Center
                                ) {
                                    IconGlyph(IconKind.Radio, colors.secondaryText, Modifier.size(17.dp))
                                }
                            }
                            Box(Modifier.fillMaxWidth().height(1.dp).background(colors.secondaryText.copy(alpha = .10f)))
                        }

                    }
                    "Artists" -> {
                        if (artists.isEmpty()) BasicText("No artists found.", style = TextStyle(color = colors.secondaryText, fontSize = 13.sp))
                        artists.take(30).forEach { artist ->
                            Row(
                                Modifier.fillMaxWidth().clip(RoundedCornerShape(15.dp)).clickable { openArtist(artist) }
                                    .padding(vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AsyncImage(model = artist.thumbnails.lastOrNull()?.url, contentDescription = artist.artist, modifier = Modifier.size(52.dp).clip(CircleShape))
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    BasicText(artist.artist, maxLines = 1, style = TextStyle(color = colors.text, fontSize = 14.sp, fontWeight = FontWeight.SemiBold))
                                    BasicText("Artist", style = TextStyle(color = colors.secondaryText, fontSize = 11.sp))
                                }
                                IconGlyph(IconKind.ChevronRight, colors.secondaryText, Modifier.size(17.dp))
                            }
                        }
                    }
                    "Albums" -> {
                        if (albums.isEmpty()) BasicText("No albums found.", style = TextStyle(color = colors.secondaryText, fontSize = 13.sp))
                        albums.take(30).forEach { album ->
                            Row(
                                Modifier.fillMaxWidth().clip(RoundedCornerShape(15.dp)).clickable { openAlbum(album) }
                                    .padding(vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AsyncImage(model = album.thumbnails.lastOrNull()?.url, contentDescription = album.title, modifier = Modifier.size(52.dp).clip(RoundedCornerShape(11.dp)))
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    BasicText(album.title, maxLines = 1, style = TextStyle(color = colors.text, fontSize = 14.sp, fontWeight = FontWeight.SemiBold))
                                    BasicText(listOf(album.artists.joinToString { it.name }, album.year).filter { it.isNotBlank() }.joinToString(" · "), maxLines = 1, style = TextStyle(color = colors.secondaryText, fontSize = 11.sp))
                                }
                                IconGlyph(IconKind.ChevronRight, colors.secondaryText, Modifier.size(17.dp))
                            }
                        }
                    }
                    else -> {
                        if (playlists.isEmpty()) BasicText("No playlists found.", style = TextStyle(color = colors.secondaryText, fontSize = 13.sp))
                        playlists.take(30).forEach { playlist ->
                            Row(
                                Modifier.fillMaxWidth().clip(RoundedCornerShape(15.dp)).clickable { openPlaylist(playlist) }
                                    .padding(vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AsyncImage(model = playlist.thumbnails.lastOrNull()?.url, contentDescription = playlist.title, modifier = Modifier.size(52.dp).clip(RoundedCornerShape(11.dp)))
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    BasicText(playlist.title, maxLines = 1, style = TextStyle(color = colors.text, fontSize = 14.sp, fontWeight = FontWeight.SemiBold))
                                    BasicText(listOf(playlist.author, playlist.itemCount).filter { it.isNotBlank() }.joinToString(" · "), maxLines = 1, style = TextStyle(color = colors.secondaryText, fontSize = 11.sp))
                                }
                                IconGlyph(IconKind.ChevronRight, colors.secondaryText, Modifier.size(17.dp))
                            }
                        }
                    }
                }
            }
        }
        if (songForPlaylist != null) {
            Dialog(onDismissRequest = { songForPlaylist = null }) {
                GlassSurface(
                    colors = colors,
                    modifier = Modifier.fillMaxWidth(),
                    radius = 24.dp,
                    contentPadding = 18.dp
                ) {
                    Column(Modifier.fillMaxWidth()) {
                        BasicText(
                            "Add to playlist",
                            style = TextStyle(color = colors.text, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                        )
                        Spacer(Modifier.height(5.dp))
                        BasicText(songForPlaylist?.title ?: "", maxLines = 1, style = TextStyle(color = colors.secondaryText, fontSize = 12.sp))
                        Spacer(Modifier.height(13.dp))
                        if (localPlaylists.isEmpty()) {
                            BasicText("Create a playlist in Library first.", style = TextStyle(color = colors.secondaryText, fontSize = 13.sp))
                        } else {
                            localPlaylists.forEach { playlist ->
                                Row(
                                    Modifier.fillMaxWidth().clip(RoundedCornerShape(13.dp))
                                        .clickable {
                                            val selectedSong = songForPlaylist ?: return@clickable
                                            scope.launch {
                                                localPlaylistRepository.addTrackToLocalPlaylist(
                                                    id = playlist.id,
                                                    song = selectedSong.toTrack().toSongEntity(),
                                                    successMessage = "Added to ${playlist.title}",
                                                    updatedYtMessage = "Playlist updated",
                                                    errorMessage = "Could not add track"
                                                ).collect { }
                                                songForPlaylist = null
                                            }
                                        }
                                        .padding(vertical = 11.dp, horizontal = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    AsyncImage(
                                        model = playlist.thumbnail,
                                        contentDescription = playlist.title,
                                        modifier = Modifier.size(42.dp).clip(RoundedCornerShape(10.dp))
                                    )
                                    Spacer(Modifier.width(11.dp))
                                    BasicText(
                                        playlist.title,
                                        modifier = Modifier.weight(1f),
                                        maxLines = 1,
                                        style = TextStyle(color = colors.text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                    )
                                    IconGlyph(IconKind.Plus, palette.accent, Modifier.size(18.dp))
                                }
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        BasicText(
                            "Cancel",
                            modifier = Modifier.align(Alignment.End).sizeIn(minWidth = 48.dp, minHeight = 48.dp).clip(RoundedCornerShape(10.dp))
                                .clickable { songForPlaylist = null }.padding(9.dp),
                            style = TextStyle(color = colors.secondaryText, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        )
                    }
                }
            }
        }
    }
}



@Composable
private fun GlassDock(
    selectedTab: Int,
    onTabSelected: (Int) -> Unit,
    palette: AccentPalette,
    colors: JuicedColors
) {
    val backdrop = LocalJuicedBackdrop.current
    val capsule = RoundedCornerShape(50.dp)
    val glass = if (backdrop != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        Modifier.juicedGlass(
            backdrop = backdrop,
            dark = colors.isDark,
            shape = capsule,
            tint = Color.Transparent,
            blurRadius = 9f,
            lensAmount = .92f
        )
    } else {
        Modifier.background(
            if (colors.isDark) Color.White.copy(alpha = 0.075f) else Color.White.copy(alpha = 0.12f),
            capsule
        )
    }

    Box(
        Modifier.fillMaxWidth().height(54.dp)
            .clip(capsule)
            .then(glass)
            .padding(horizontal = 4.dp, vertical = 3.dp)
    ) {
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val tabWidth = maxWidth / 4f
            val selectedOffset by animateDpAsState(
                targetValue = tabWidth * selectedTab.coerceIn(0, 3),
                animationSpec = spring(dampingRatio = .88f, stiffness = 720f),
                label = "floating-dock-selection"
            )
            Box(
                Modifier.offset(x = selectedOffset)
                    .width(tabWidth).fillMaxHeight()
                    .padding(2.dp).clip(CircleShape)
                    .background(colors.text.copy(alpha = if (colors.isDark) .11f else .10f))
            )
            Row(Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                repeat(4) { index ->
                    val title = when (index) {
                        0 -> "Home"
                        1 -> "Browse"
                        2 -> "Search"
                        else -> "Library"
                    }
                    Box(
                        Modifier.weight(1f).fillMaxHeight()
                            .clip(CircleShape)
                            .clickable(onClick = { onTabSelected(index) }, role = Role.Tab)
                            .semantics {
                                contentDescription = title
                                stateDescription = if (selectedTab == index) "Selected" else "Not selected"
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        IconGlyph(
                            kind = when (index) {
                                0 -> IconKind.Home
                                1 -> IconKind.Browse
                                2 -> IconKind.Search
                                else -> IconKind.Library
                            },
                            color = if (selectedTab == index) colors.text else colors.secondaryText,
                            modifier = Modifier.size(23.dp)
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
private fun PlayerActionButton(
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
            Modifier.size(21.dp)
        )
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
private fun AppearanceSheet(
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
                    BasicText(
                        "Appearance",
                        style = TextStyle(color = colors.text, fontSize = 22.sp, fontWeight = FontWeight.Bold, letterSpacing = (-.55).sp)
                    )
                    Spacer(Modifier.height(5.dp))
                    BasicText(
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
                                        BasicText(
                                            mode.label,
                                            modifier = Modifier.weight(1f),
                                            style = TextStyle(color = colors.text, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                                        )
                                        if (selected) IconGlyph(IconKind.Check, colors.text, Modifier.size(17.dp))
                                    }
                                    BasicText(
                                        if (mode == ThemeMode.Light) "Soft, bright surfaces" else "Deep, muted surfaces",
                                        style = TextStyle(color = colors.secondaryText, fontSize = 10.sp)
                                    )
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(15.dp))
                    BasicText(
                        "MONOCHROME  ·  NO ARTWORK-BASED ACCENTS",
                        style = TextStyle(color = colors.secondaryText, fontSize = 9.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.05.sp)
                    )
                }
            }
        }
    }
}

@Composable
private fun SeekTrack(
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
private fun MiniPlayer(
    title: String,
    artist: String,
    artwork: String?,
    isPlaying: Boolean,
    progress: Float,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    colors: JuicedColors,
    onOpen: () -> Unit
) {
    val backdrop = LocalJuicedBackdrop.current
    GlassSurface(
        colors = colors,
        modifier = Modifier.fillMaxWidth().height(58.dp).clip(RoundedCornerShape(17.dp))
            .clickable(onClick = onOpen, role = Role.Button)
            .semantics { contentDescription = "Open Now Playing" },
        radius = 17.dp,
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
                    BasicText(
                        title,
                        maxLines = 1,
                        style = TextStyle(color = colors.text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    )
                    Spacer(Modifier.height(3.dp))
                    BasicText(
                        artist,
                        maxLines = 1,
                        style = TextStyle(color = colors.secondaryText, fontSize = 11.sp)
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
                        IconGlyph(if (isPlaying) IconKind.Pause else IconKind.Play, colors.text, Modifier.size(19.dp))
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
                        IconGlyph(if (isPlaying) IconKind.Pause else IconKind.Play, colors.text, Modifier.size(19.dp))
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

private fun formatPlaybackTime(milliseconds: Long): String {
    val totalSeconds = (milliseconds.coerceAtLeast(0L) / 1000L).toInt()
    return "%d:%02d".format(totalSeconds / 60, totalSeconds % 60)
}

@Composable
private fun NowPlayingOverlay(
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
                BasicText(
                    "Now Playing",
                    style = TextStyle(color = colors.secondaryText, fontSize = 13.sp, fontWeight = FontWeight.Medium)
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
                    BasicText(
                        title,
                        maxLines = 2,
                        style = TextStyle(color = colors.text, fontSize = 22.sp, lineHeight = 27.sp, fontWeight = FontWeight.Bold, letterSpacing = (-.6).sp)
                    )
                    Spacer(Modifier.height(4.dp))
                    BasicText(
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
                BasicText(
                    formatPlaybackTime(displayPosition),
                    style = TextStyle(color = colors.secondaryText, fontSize = 11.sp, fontFeatureSettings = "tnum")
                )
                BasicText(
                    if (duration > 0L) "-${formatPlaybackTime((duration - displayPosition).coerceAtLeast(0L))}" else "--:--",
                    style = TextStyle(color = colors.secondaryText, fontSize = 11.sp, fontFeatureSettings = "tnum")
                )
            }
            if (radioError != null) {
                BasicText(
                    radioError!!,
                    modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                    style = TextStyle(color = colors.secondaryText, fontSize = 11.sp, textAlign = TextAlign.Center)
                )
            } else if (radioLoading) {
                BasicText(
                    "Building a YouTube Music radio…",
                    modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                    style = TextStyle(color = colors.secondaryText, fontSize = 11.sp, textAlign = TextAlign.Center)
                )
            }
            if (audioQualityLabel != null) {
                BasicText(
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
                BasicText("Volume", style = TextStyle(color = colors.text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold))
                Spacer(Modifier.weight(1f))
                BasicText(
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
                    BasicText("Up Next", style = TextStyle(color = colors.text, fontSize = 17.sp, fontWeight = FontWeight.Bold))
                    Spacer(Modifier.weight(1f))
                    BasicText("${queueTracks.size} songs", style = TextStyle(color = colors.secondaryText, fontSize = 11.sp))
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
                            BasicText(
                                item.title,
                                maxLines = 1,
                                style = TextStyle(color = if (index == currentIndex) palette.accent else colors.text, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                            )
                            BasicText(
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
                    BasicText(
                        "Clear queue",
                        modifier = Modifier.align(Alignment.End).clickable { player.clearMediaItems() }
                            .sizeIn(minHeight = 48.dp).padding(12.dp),
                        style = TextStyle(color = colors.secondaryText, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    )
                }
            }
            Spacer(Modifier.height(26.dp))
        }
    }
}


private enum class IconKind {
    Home, Browse, Search, Library, Tune, Radio,
    Heart, HeartFilled, Queue, Shuffle, Previous, Next, Play, Pause,
    Repeat, RepeatOne, ChevronDown, ChevronLeft, ChevronRight, Plus, Check, Close
}

@Composable
private fun IconGlyph(
    kind: IconKind,
    color: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier) {
        val s = size.minDimension
        val cx = size.width / 2f
        val cy = size.height / 2f
        val weight = s * .12f
        val stroke = Stroke(
            width = weight,
            cap = androidx.compose.ui.graphics.StrokeCap.Round,
            join = androidx.compose.ui.graphics.StrokeJoin.Round
        )
        fun line(x1: Float, y1: Float, x2: Float, y2: Float, width: Float = weight) {
            drawLine(
                color = color,
                start = Offset(x1, y1),
                end = Offset(x2, y2),
                strokeWidth = width,
                cap = androidx.compose.ui.graphics.StrokeCap.Round
            )
        }
        fun triangle(left: Float, top: Float, right: Float, bottom: Float, direction: Int = 1) {
            val path = Path().apply {
                if (direction > 0) {
                    moveTo(left, top)
                    lineTo(right, cy)
                    lineTo(left, bottom)
                } else {
                    moveTo(right, top)
                    lineTo(left, cy)
                    lineTo(right, bottom)
                }
                close()
            }
            drawPath(path, color)
        }
        when (kind) {
            IconKind.Home -> {
                val path = Path().apply {
                    moveTo(cx, cy - s * .43f)
                    lineTo(cx + s * .42f, cy - s * .06f)
                    lineTo(cx + s * .33f, cy + s * .03f)
                    lineTo(cx + s * .29f, cy - s * .01f)
                    lineTo(cx + s * .29f, cy + s * .34f)
                    quadraticTo(cx + s * .29f, cy + s * .41f, cx + s * .22f, cy + s * .41f)
                    lineTo(cx + s * .07f, cy + s * .41f)
                    lineTo(cx + s * .07f, cy + s * .13f)
                    quadraticTo(cx, cy + s * .07f, cx - s * .07f, cy + s * .13f)
                    lineTo(cx - s * .07f, cy + s * .41f)
                    lineTo(cx - s * .22f, cy + s * .41f)
                    quadraticTo(cx - s * .29f, cy + s * .41f, cx - s * .29f, cy + s * .34f)
                    lineTo(cx - s * .29f, cy - s * .01f)
                    lineTo(cx - s * .33f, cy + s * .03f)
                    lineTo(cx - s * .42f, cy - s * .06f)
                    close()
                }
                drawPath(path, color)
            }
            IconKind.Browse -> {
                val tile = s * .27f
                val gap = s * .13f
                for (row in 0..1) {
                    for (column in 0..1) {
                        drawRoundRect(
                            color,
                            Offset(
                                cx - tile - gap / 2f + column * (tile + gap),
                                cy - tile - gap / 2f + row * (tile + gap)
                            ),
                            androidx.compose.ui.geometry.Size(tile, tile),
                            androidx.compose.ui.geometry.CornerRadius(s * .075f)
                        )
                    }
                }
            }
            IconKind.Search -> {
                drawCircle(
                    color,
                    radius = s * .27f,
                    center = Offset(cx - s * .07f, cy - s * .08f),
                    style = stroke
                )
                line(cx + s * .13f, cy + s * .13f, cx + s * .39f, cy + s * .39f, weight * 1.18f)
            }
            IconKind.Library -> {
                drawRoundRect(
                    color,
                    Offset(cx - s * .34f, cy - s * .36f),
                    androidx.compose.ui.geometry.Size(s * .19f, s * .72f),
                    androidx.compose.ui.geometry.CornerRadius(s * .055f)
                )
                drawRoundRect(
                    color,
                    Offset(cx - s * .075f, cy - s * .31f),
                    androidx.compose.ui.geometry.Size(s * .19f, s * .67f),
                    androidx.compose.ui.geometry.CornerRadius(s * .055f)
                )
                drawRoundRect(
                    color,
                    Offset(cx + s * .19f, cy - s * .25f),
                    androidx.compose.ui.geometry.Size(s * .16f, s * .61f),
                    androidx.compose.ui.geometry.CornerRadius(s * .055f)
                )
            }
            IconKind.Tune -> {
                line(cx - s * .38f, cy - s * .25f, cx + s * .38f, cy - s * .25f)
                line(cx - s * .38f, cy, cx + s * .38f, cy)
                line(cx - s * .38f, cy + s * .25f, cx + s * .38f, cy + s * .25f)
                drawCircle(color, s * .115f, Offset(cx - s * .12f, cy - s * .25f))
                drawCircle(color, s * .115f, Offset(cx + s * .19f, cy))
                drawCircle(color, s * .115f, Offset(cx - s * .22f, cy + s * .25f))
            }
            IconKind.Radio -> {
                drawCircle(color, s * .095f, Offset(cx, cy))
                drawCircle(color, s * .25f, Offset(cx, cy), style = stroke)
                drawCircle(color, s * .42f, Offset(cx, cy), style = stroke)
            }
            IconKind.Heart, IconKind.HeartFilled -> {
                val path = Path().apply {
                    moveTo(cx, cy + s * .36f)
                    cubicTo(cx - s * .12f, cy + s * .25f, cx - s * .42f, cy + s * .03f, cx - s * .42f, cy - s * .17f)
                    cubicTo(cx - s * .42f, cy - s * .43f, cx - s * .08f, cy - s * .47f, cx, cy - s * .24f)
                    cubicTo(cx + s * .08f, cy - s * .47f, cx + s * .42f, cy - s * .43f, cx + s * .42f, cy - s * .17f)
                    cubicTo(cx + s * .42f, cy + s * .03f, cx + s * .12f, cy + s * .25f, cx, cy + s * .36f)
                    close()
                }
                if (kind == IconKind.HeartFilled) drawPath(path, color) else drawPath(path, color, style = stroke)
            }
            IconKind.Queue -> {
                val dot = s * .085f
                for (index in 0..2) {
                    val y = cy - s * .25f + index * s * .25f
                    drawCircle(color, dot, Offset(cx - s * .34f, y))
                    drawRoundRect(
                        color,
                        Offset(cx - s * .13f, y - weight / 2f),
                        androidx.compose.ui.geometry.Size(s * .48f, weight),
                        androidx.compose.ui.geometry.CornerRadius(weight / 2f)
                    )
                }
            }
            IconKind.Shuffle -> {
                val path = Path().apply {
                    moveTo(cx - s * .38f, cy - s * .24f)
                    cubicTo(cx - s * .05f, cy - s * .24f, cx + s * .03f, cy + s * .24f, cx + s * .31f, cy + s * .24f)
                    moveTo(cx + s * .15f, cy + s * .08f)
                    lineTo(cx + s * .34f, cy + s * .24f)
                    lineTo(cx + s * .15f, cy + s * .40f)
                    moveTo(cx - s * .38f, cy + s * .24f)
                    cubicTo(cx - s * .05f, cy + s * .24f, cx + s * .03f, cy - s * .24f, cx + s * .31f, cy - s * .24f)
                    moveTo(cx + s * .15f, cy - s * .40f)
                    lineTo(cx + s * .34f, cy - s * .24f)
                    lineTo(cx + s * .15f, cy - s * .08f)
                }
                drawPath(path, color, style = stroke)
            }
            IconKind.Previous -> {
                drawRoundRect(
                    color,
                    Offset(cx - s * .40f, cy - s * .32f),
                    androidx.compose.ui.geometry.Size(s * .09f, s * .64f),
                    androidx.compose.ui.geometry.CornerRadius(s * .045f)
                )
                triangle(cx - s * .25f, cy - s * .31f, cx + s * .32f, cy + s * .31f, -1)
            }
            IconKind.Next -> {
                triangle(cx - s * .32f, cy - s * .31f, cx + s * .25f, cy + s * .31f, 1)
                drawRoundRect(
                    color,
                    Offset(cx + s * .31f, cy - s * .32f),
                    androidx.compose.ui.geometry.Size(s * .09f, s * .64f),
                    androidx.compose.ui.geometry.CornerRadius(s * .045f)
                )
            }
            IconKind.Play -> triangle(cx - s * .25f, cy - s * .36f, cx + s * .37f, cy + s * .36f, 1)
            IconKind.Pause -> {
                drawRoundRect(
                    color,
                    Offset(cx - s * .27f, cy - s * .36f),
                    androidx.compose.ui.geometry.Size(s * .17f, s * .72f),
                    androidx.compose.ui.geometry.CornerRadius(s * .06f)
                )
                drawRoundRect(
                    color,
                    Offset(cx + s * .10f, cy - s * .36f),
                    androidx.compose.ui.geometry.Size(s * .17f, s * .72f),
                    androidx.compose.ui.geometry.CornerRadius(s * .06f)
                )
            }
            IconKind.Repeat, IconKind.RepeatOne -> {
                val path = Path().apply {
                    moveTo(cx - s * .31f, cy - s * .07f)
                    cubicTo(cx - s * .31f, cy - s * .25f, cx - s * .18f, cy - s * .35f, cx, cy - s * .35f)
                    lineTo(cx + s * .28f, cy - s * .35f)
                    lineTo(cx + s * .13f, cy - s * .50f)
                    moveTo(cx + s * .28f, cy - s * .35f)
                    lineTo(cx + s * .13f, cy - s * .20f)
                    moveTo(cx + s * .31f, cy + s * .07f)
                    cubicTo(cx + s * .31f, cy + s * .25f, cx + s * .18f, cy + s * .35f, cx, cy + s * .35f)
                    lineTo(cx - s * .28f, cy + s * .35f)
                    lineTo(cx - s * .13f, cy + s * .20f)
                    moveTo(cx - s * .28f, cy + s * .35f)
                    lineTo(cx - s * .13f, cy + s * .50f)
                }
                drawPath(path, color, style = stroke)
                if (kind == IconKind.RepeatOne) {
                    line(cx, cy - s * .15f, cx, cy + s * .14f, weight * .82f)
                }
            }
            IconKind.ChevronDown -> {
                val path = Path().apply {
                    moveTo(cx - s * .25f, cy - s * .10f)
                    lineTo(cx, cy + s * .16f)
                    lineTo(cx + s * .25f, cy - s * .10f)
                }
                drawPath(path, color, style = stroke)
            }
            IconKind.ChevronLeft -> {
                val path = Path().apply {
                    moveTo(cx + s * .10f, cy - s * .25f)
                    lineTo(cx - s * .16f, cy)
                    lineTo(cx + s * .10f, cy + s * .25f)
                }
                drawPath(path, color, style = stroke)
            }
            IconKind.ChevronRight -> {
                val path = Path().apply {
                    moveTo(cx - s * .10f, cy - s * .25f)
                    lineTo(cx + s * .16f, cy)
                    lineTo(cx - s * .10f, cy + s * .25f)
                }
                drawPath(path, color, style = stroke)
            }
            IconKind.Plus -> {
                line(cx - s * .30f, cy, cx + s * .30f, cy, weight * 1.2f)
                line(cx, cy - s * .30f, cx, cy + s * .30f, weight * 1.2f)
            }
            IconKind.Check -> {
                val path = Path().apply {
                    moveTo(cx - s * .34f, cy + s * .02f)
                    lineTo(cx - s * .10f, cy + s * .27f)
                    lineTo(cx + s * .36f, cy - s * .28f)
                }
                drawPath(path, color, style = stroke)
            }
            IconKind.Close -> {
                line(cx - s * .27f, cy - s * .27f, cx + s * .27f, cy + s * .27f, weight * 1.2f)
                line(cx + s * .27f, cy - s * .27f, cx - s * .27f, cy + s * .27f, weight * 1.2f)
            }
        }
    }
}


