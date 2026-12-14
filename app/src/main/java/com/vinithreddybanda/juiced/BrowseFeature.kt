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


internal fun BrowsePage(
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
                JuicedText(
                    selectedTitle ?: "Browse",
                    style = TextStyle(color = colors.text, fontSize = 34.sp, lineHeight = 40.sp, fontWeight = FontWeight.Bold, letterSpacing = (-1.6).sp)
                )
            }
        }
        Spacer(Modifier.height(24.dp))

        if (selectedTitle == null) {
            when {
                isLoading -> JuicedText("Loading music categories…", style = TextStyle(color = colors.secondaryText, fontSize = 13.sp))
                sections.isEmpty() -> LibraryEmptyState(
                    "Browse is unavailable",
                    error ?: "Music categories could not be loaded right now.",
                    colors,
                    action = { onSearch("") }
                )
                else -> sections.forEach { section ->
                    JuicedText(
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
                                        JuicedText(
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
                isLoadingMood -> JuicedText("Finding this collection…", style = TextStyle(color = colors.secondaryText, fontSize = 13.sp))
                selectedMood == null -> LibraryEmptyState(
                    "Collection unavailable",
                    error ?: "This category could not be loaded.",
                    colors,
                    action = { onSearch(selectedTitle.orEmpty()) }
                )
                else -> selectedMood!!.items.forEach { group ->
                    JuicedText(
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
                                    JuicedText(item.title, maxLines = 2, style = TextStyle(color = colors.text, fontSize = 13.sp, fontWeight = FontWeight.Bold))
                                    Spacer(Modifier.height(4.dp))
                                    JuicedText(item.subtitle, maxLines = 1, style = TextStyle(color = colors.secondaryText, fontSize = 10.sp))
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
