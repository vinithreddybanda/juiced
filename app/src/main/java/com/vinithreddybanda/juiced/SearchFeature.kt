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


internal fun SearchPage(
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
                    JuicedText(
                        detailTitle.orEmpty(),
                        maxLines = 2,
                        style = TextStyle(color = Color.White, fontSize = 27.sp, lineHeight = 31.sp, fontWeight = FontWeight.Bold, letterSpacing = (-.7).sp)
                    )
                    if (detailSubtitle.isNotBlank()) {
                        Spacer(Modifier.height(5.dp))
                        JuicedText(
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
                    JuicedText("Albums", style = TextStyle(color = colors.text, fontSize = 19.sp, fontWeight = FontWeight.Bold))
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
                                JuicedText(item.title, maxLines = 2, style = TextStyle(color = colors.text, fontSize = 12.sp, lineHeight = 15.sp, fontWeight = FontWeight.Bold))
                                JuicedText(item.description.orEmpty(), maxLines = 1, style = TextStyle(color = colors.secondaryText, fontSize = 10.sp))
                            }
                        }
                    }
                    Spacer(Modifier.height(19.dp))
                }
                if (detailSingles.isNotEmpty()) {
                    JuicedText("Singles & EPs", style = TextStyle(color = colors.text, fontSize = 19.sp, fontWeight = FontWeight.Bold))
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
                                JuicedText(item.title, maxLines = 2, style = TextStyle(color = colors.text, fontSize = 12.sp, lineHeight = 15.sp, fontWeight = FontWeight.Bold))
                                JuicedText(item.description.orEmpty(), maxLines = 1, style = TextStyle(color = colors.secondaryText, fontSize = 10.sp))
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
                        JuicedText(
                            if (detailArtistFollowed) "Following" else "Follow artist",
                            style = TextStyle(color = colors.text, fontSize = 13.sp, fontWeight = FontWeight.Bold)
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
                    JuicedText(
                        if (detailArtistChannelId != null) "Songs" else "Tracks",
                        style = TextStyle(color = colors.text, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                    )
                    Spacer(Modifier.weight(1f))
                    JuicedText(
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
                            JuicedText(track.title, maxLines = 1, style = TextStyle(color = colors.text, fontSize = 13.sp, fontWeight = FontWeight.Bold))
                            Spacer(Modifier.height(3.dp))
                            JuicedText(track.artists.orEmpty().joinToString { it.name }, maxLines = 1, style = TextStyle(color = colors.secondaryText, fontSize = 11.sp))
                        }
                        IconGlyph(IconKind.Play, palette.accent, Modifier.size(15.dp))
                    }
                }
            } else if (detailIsLoading) {
                JuicedText("Loading tracks…", style = TextStyle(color = colors.secondaryText, fontSize = 13.sp))
            } else {
                LibraryEmptyState("No tracks available", errorMessage ?: "This catalogue entry did not return any playable tracks.", colors) {
                    detailTitle?.let { onQueryChanged(it); category = "Songs"; detailTitle = null }
                }
            }
        } else {
            JuicedText("Search", style = TextStyle(color = colors.text, fontSize = 34.sp, lineHeight = 40.sp, fontWeight = FontWeight.Bold, letterSpacing = (-1.6).sp))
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
                        textStyle = juicedBoldStyle(TextStyle(color = colors.text, fontSize = 15.sp)),
                        decorationBox = { inner ->
                            if (query.isEmpty()) JuicedText("Songs, artists, albums or playlists…", style = TextStyle(color = colors.secondaryText, fontSize = 14.sp))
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
                        JuicedText(
                            item,
                            style = TextStyle(color = if (category == item) colors.text else colors.secondaryText, fontSize = 12.sp, fontWeight = if (category == item) FontWeight.Bold else FontWeight.Bold)
                        )
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            when {
                isLoading -> JuicedText("Searching YouTube Music…", style = TextStyle(color = colors.secondaryText, fontSize = 13.sp))
                errorMessage != null && songs.isEmpty() && artists.isEmpty() && albums.isEmpty() && playlists.isEmpty() -> JuicedText(errorMessage ?: "Search failed", style = TextStyle(color = colors.secondaryText, fontSize = 13.sp))
                query.trim().length < 2 -> JuicedText("Search the catalogue by track, artist, album or playlist.", style = TextStyle(color = colors.secondaryText, fontSize = 13.sp))
                else -> when (category) {
                    "Songs" -> {
                        if (songs.isEmpty()) JuicedText("No songs found.", style = TextStyle(color = colors.secondaryText, fontSize = 13.sp))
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
                                    JuicedText(
                                        song.title ?: "Unknown track",
                                        maxLines = 1,
                                        style = TextStyle(color = colors.text, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                    )
                                    Spacer(Modifier.height(3.dp))
                                    JuicedText(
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
                        if (artists.isEmpty()) JuicedText("No artists found.", style = TextStyle(color = colors.secondaryText, fontSize = 13.sp))
                        artists.take(30).forEach { artist ->
                            Row(
                                Modifier.fillMaxWidth().clip(RoundedCornerShape(15.dp)).clickable { openArtist(artist) }
                                    .padding(vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AsyncImage(model = artist.thumbnails.lastOrNull()?.url, contentDescription = artist.artist, modifier = Modifier.size(52.dp).clip(CircleShape))
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    JuicedText(artist.artist, maxLines = 1, style = TextStyle(color = colors.text, fontSize = 14.sp, fontWeight = FontWeight.Bold))
                                    JuicedText("Artist", style = TextStyle(color = colors.secondaryText, fontSize = 11.sp))
                                }
                                IconGlyph(IconKind.ChevronRight, colors.secondaryText, Modifier.size(17.dp))
                            }
                        }
                    }
                    "Albums" -> {
                        if (albums.isEmpty()) JuicedText("No albums found.", style = TextStyle(color = colors.secondaryText, fontSize = 13.sp))
                        albums.take(30).forEach { album ->
                            Row(
                                Modifier.fillMaxWidth().clip(RoundedCornerShape(15.dp)).clickable { openAlbum(album) }
                                    .padding(vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AsyncImage(model = album.thumbnails.lastOrNull()?.url, contentDescription = album.title, modifier = Modifier.size(52.dp).clip(RoundedCornerShape(11.dp)))
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    JuicedText(album.title, maxLines = 1, style = TextStyle(color = colors.text, fontSize = 14.sp, fontWeight = FontWeight.Bold))
                                    JuicedText(listOf(album.artists.joinToString { it.name }, album.year).filter { it.isNotBlank() }.joinToString(" · "), maxLines = 1, style = TextStyle(color = colors.secondaryText, fontSize = 11.sp))
                                }
                                IconGlyph(IconKind.ChevronRight, colors.secondaryText, Modifier.size(17.dp))
                            }
                        }
                    }
                    else -> {
                        if (playlists.isEmpty()) JuicedText("No playlists found.", style = TextStyle(color = colors.secondaryText, fontSize = 13.sp))
                        playlists.take(30).forEach { playlist ->
                            Row(
                                Modifier.fillMaxWidth().clip(RoundedCornerShape(15.dp)).clickable { openPlaylist(playlist) }
                                    .padding(vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AsyncImage(model = playlist.thumbnails.lastOrNull()?.url, contentDescription = playlist.title, modifier = Modifier.size(52.dp).clip(RoundedCornerShape(11.dp)))
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    JuicedText(playlist.title, maxLines = 1, style = TextStyle(color = colors.text, fontSize = 14.sp, fontWeight = FontWeight.Bold))
                                    JuicedText(listOf(playlist.author, playlist.itemCount).filter { it.isNotBlank() }.joinToString(" · "), maxLines = 1, style = TextStyle(color = colors.secondaryText, fontSize = 11.sp))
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
                        JuicedText(
                            "Add to playlist",
                            style = TextStyle(color = colors.text, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                        )
                        Spacer(Modifier.height(5.dp))
                        JuicedText(songForPlaylist?.title ?: "", maxLines = 1, style = TextStyle(color = colors.secondaryText, fontSize = 12.sp))
                        Spacer(Modifier.height(13.dp))
                        if (localPlaylists.isEmpty()) {
                            JuicedText("Create a playlist in Library first.", style = TextStyle(color = colors.secondaryText, fontSize = 13.sp))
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
                                    JuicedText(
                                        playlist.title,
                                        modifier = Modifier.weight(1f),
                                        maxLines = 1,
                                        style = TextStyle(color = colors.text, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                    )
                                    IconGlyph(IconKind.Plus, palette.accent, Modifier.size(18.dp))
                                }
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        JuicedText(
                            "Cancel",
                            modifier = Modifier.align(Alignment.End).sizeIn(minWidth = 48.dp, minHeight = 48.dp).clip(RoundedCornerShape(10.dp))
                                .clickable { songForPlaylist = null }.padding(9.dp),
                            style = TextStyle(color = colors.secondaryText, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }
        }
    }
}



@Composable
