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


internal suspend fun startYouTubeQueue(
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
internal fun HomePage(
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
                JuicedText(
                    if (selectedShelfTitle == null) "Listen Now" else selectedShelfTitle.orEmpty(),
                    style = TextStyle(color = colors.text, fontSize = 31.sp, lineHeight = 36.sp, fontWeight = FontWeight.Bold, letterSpacing = (-1.25).sp)
                )
                if (selectedShelfTitle == null) {
                    JuicedText("Your music, picked up where you left off.", style = TextStyle(color = colors.secondaryText, fontSize = 12.sp))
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
                selectedShelfLoading -> JuicedText("Loading collection…", style = TextStyle(color = colors.secondaryText, fontSize = 13.sp))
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
                            JuicedText(item.title, maxLines = 1, style = TextStyle(color = colors.text, fontSize = 14.sp, fontWeight = FontWeight.Bold))
                            JuicedText(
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
                    JuicedText("Your rotation", style = TextStyle(color = colors.text, fontSize = 20.sp, fontWeight = FontWeight.Bold, letterSpacing = (-.4).sp))
                    Spacer(Modifier.weight(1f))
                    JuicedText("Based on listening", style = TextStyle(color = colors.secondaryText, fontSize = 10.sp))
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
                            JuicedText(song.title, maxLines = 2, style = TextStyle(color = colors.text, fontSize = 12.sp, lineHeight = 15.sp, fontWeight = FontWeight.Bold))
                            JuicedText(song.artistName.orEmpty().joinToString(), maxLines = 1, style = TextStyle(color = colors.secondaryText, fontSize = 10.sp))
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
                                JuicedText(
                                    shelf.title,
                                    modifier = Modifier.weight(1f),
                                    style = TextStyle(color = colors.text, fontSize = 20.sp, fontWeight = FontWeight.Bold, letterSpacing = (-.4).sp)
                                )
                                shelf.moreEndpoint?.let { endpoint ->
                                    JuicedText(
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
                                        style = TextStyle(color = colors.text, fontSize = 12.sp, fontWeight = FontWeight.Bold)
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
                                        JuicedText(item.title, maxLines = 2, style = TextStyle(color = colors.text, fontSize = 12.sp, lineHeight = 15.sp, fontWeight = FontWeight.Bold))
                                        Spacer(Modifier.height(3.dp))
                                        JuicedText(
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
                        JuicedText(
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
                isLoading -> JuicedText("Finding your music…", style = TextStyle(color = colors.secondaryText, fontSize = 13.sp))
                else -> LibraryEmptyState(
                    "Your listening space",
                    loadError ?: "Your Home feed is unavailable right now. Search for a track and start listening.",
                    colors
                ) { onSearchClick("") }
            }
        }
    }
}


internal data class ChartCountry(val code: String, val name: String)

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
internal fun ChartsSection(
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
                JuicedText("Charts", style = TextStyle(color = colors.text, fontSize = 22.sp, fontWeight = FontWeight.Bold))
                JuicedText(
                    chartCountries.firstOrNull { it.code == region }?.name ?: "Global",
                    style = TextStyle(color = colors.secondaryText, fontSize = 12.sp)
                )
            }
            JuicedText("Change country  ›", style = TextStyle(color = colors.secondaryText, fontSize = 12.sp, fontWeight = FontWeight.Bold))
        }
        when {
            loading -> JuicedText("Loading charts…", style = TextStyle(color = colors.secondaryText, fontSize = 12.sp))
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
                            JuicedText(
                                category.title,
                                modifier = Modifier.clip(RoundedCornerShape(18.dp))
                                    .background(if (selected) colors.text.copy(alpha = 0.12f) else colors.sheet)
                                    .clickable { selectedCategoryTitle = category.title }
                                    .padding(horizontal = 14.dp, vertical = 9.dp),
                                style = TextStyle(
                                    color = colors.text,
                                    fontSize = 12.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Bold
                                )
                            )
                        }
                    }
                }

                activeSongShelves.forEach { shelf ->
                    if (shelf.tracks.isNotEmpty()) {
                        JuicedText(shelf.title, style = TextStyle(color = colors.text, fontSize = 19.sp, fontWeight = FontWeight.Bold))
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
                                JuicedText((index + 1).toString(), modifier = Modifier.width(25.dp), style = TextStyle(color = colors.secondaryText, fontSize = 12.sp))
                                AsyncImage(
                                    model = track.thumbnails?.lastOrNull()?.url,
                                    contentDescription = track.title,
                                    modifier = Modifier.size(46.dp).clip(RoundedCornerShape(9.dp)),
                                    contentScale = androidx.compose.ui.layout.ContentScale.Crop
                                )
                                Spacer(Modifier.width(10.dp))
                                Column(Modifier.weight(1f)) {
                                    JuicedText(track.title, maxLines = 1, style = TextStyle(color = colors.text, fontSize = 13.sp, fontWeight = FontWeight.Bold))
                                    JuicedText(track.artists.orEmpty().joinToString { it.name }, maxLines = 1, style = TextStyle(color = colors.secondaryText, fontSize = 11.sp))
                                }
                                JuicedText(track.duration.orEmpty(), style = TextStyle(color = colors.secondaryText, fontSize = 10.sp))
                            }
                        }
                        Spacer(Modifier.height(20.dp))
                    }
                }
                activePlaylists.forEach { shelf ->
                    if (shelf.playlists.isNotEmpty()) {
                        JuicedText(shelf.title, style = TextStyle(color = colors.text, fontSize = 19.sp, fontWeight = FontWeight.Bold))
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
                                    JuicedText(item.title, maxLines = 2, style = TextStyle(color = colors.text, fontSize = 12.sp, fontWeight = FontWeight.Bold))
                                    JuicedText(item.author, maxLines = 1, style = TextStyle(color = colors.secondaryText, fontSize = 10.sp))
                                }
                            }
                        }
                        Spacer(Modifier.height(20.dp))
                    }
                }
                val artists = activeArtists
                if (artists.isNotEmpty()) {
                    JuicedText("Top Artists", style = TextStyle(color = colors.text, fontSize = 19.sp, fontWeight = FontWeight.Bold))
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
                                JuicedText(artist.title, maxLines = 2, style = TextStyle(color = colors.text, fontSize = 11.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center))
                            }
                        }
                    }
                    Spacer(Modifier.height(20.dp))
                }
                activePodcasts?.let { podcasts ->
                    if (podcasts.shows.isNotEmpty()) {
                        JuicedText(podcasts.title, style = TextStyle(color = colors.text, fontSize = 19.sp, fontWeight = FontWeight.Bold))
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
                                    JuicedText(show.title, maxLines = 2, style = TextStyle(color = colors.text, fontSize = 12.sp, fontWeight = FontWeight.Bold))
                                }
                            }
                        }
                    }
                }
            }
            else -> JuicedText(error ?: "Charts are unavailable right now.", style = TextStyle(color = colors.secondaryText, fontSize = 12.sp))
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
                JuicedText("Chart country", style = TextStyle(color = colors.text, fontSize = 20.sp, fontWeight = FontWeight.Bold))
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
                            JuicedText(country.name, modifier = Modifier.weight(1f), style = TextStyle(color = colors.text, fontSize = 14.sp))
                            if (region == country.code) JuicedText("✓", style = TextStyle(color = colors.text, fontWeight = FontWeight.Bold))
                        }
                    }
                }
            }
        }
    }
}

internal fun HomeContent.toTrackOrNull(): Track? {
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
