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


internal fun LibraryPage(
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
                JuicedText(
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
                        JuicedText("Play playlist", style = TextStyle(color = colors.text, fontSize = 14.sp, fontWeight = FontWeight.Bold))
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
                        JuicedText(
                            item,
                            style = TextStyle(
                                color = if (section == item) colors.text else colors.secondaryText,
                                fontSize = 12.sp,
                                fontWeight = if (section == item) FontWeight.Bold else FontWeight.Bold
                            )
                        )
                    }
                }
            }
            Spacer(Modifier.height(19.dp))
            when (section) {
                "Songs" -> {
                    JuicedText("Liked songs", style = TextStyle(color = colors.text, fontSize = 19.sp, fontWeight = FontWeight.Bold))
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
                    JuicedText("Most played", style = TextStyle(color = colors.text, fontSize = 19.sp, fontWeight = FontWeight.Bold))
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
                        JuicedText("Your playlists", modifier = Modifier.weight(1f), style = TextStyle(color = colors.text, fontSize = 19.sp, fontWeight = FontWeight.Bold))
                        Row(
                            Modifier.clip(RoundedCornerShape(10.dp))
                                .clickable { showCreatePlaylist = true }
                                .sizeIn(minHeight = 48.dp)
                                .padding(horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconGlyph(IconKind.Plus, palette.accent, Modifier.size(17.dp))
                            Spacer(Modifier.width(5.dp))
                            JuicedText("Create", style = TextStyle(color = palette.accent, fontSize = 13.sp, fontWeight = FontWeight.Bold))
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
                                    JuicedText(playlist.title, maxLines = 1, style = TextStyle(color = colors.text, fontSize = 14.sp, fontWeight = FontWeight.Bold))
                                    Spacer(Modifier.height(3.dp))
                                    JuicedText("${playlist.tracks?.size ?: 0} songs", style = TextStyle(color = colors.secondaryText, fontSize = 11.sp))
                                }
                                IconGlyph(IconKind.ChevronRight, colors.secondaryText, Modifier.size(17.dp))
                            }
                        }
                    }
                }
                "Albums" -> {
                    JuicedText("Saved albums", style = TextStyle(color = colors.text, fontSize = 19.sp, fontWeight = FontWeight.Bold))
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
                                    JuicedText(album.title, maxLines = 1, style = TextStyle(color = colors.text, fontSize = 14.sp, fontWeight = FontWeight.Bold))
                                    JuicedText(album.artistName.orEmpty().joinToString(), maxLines = 1, style = TextStyle(color = colors.secondaryText, fontSize = 11.sp))
                                }
                                IconGlyph(IconKind.ChevronRight, colors.secondaryText, Modifier.size(17.dp))
                            }
                        }
                    }
                }
                "Artists" -> {
                    JuicedText("Followed artists", style = TextStyle(color = colors.text, fontSize = 19.sp, fontWeight = FontWeight.Bold))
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
                                JuicedText(artist.name, modifier = Modifier.weight(1f), maxLines = 1, style = TextStyle(color = colors.text, fontSize = 14.sp, fontWeight = FontWeight.Bold))
                                IconGlyph(IconKind.ChevronRight, colors.secondaryText, Modifier.size(17.dp))
                            }
                        }
                    }
                }
                else -> {
                    JuicedText("Downloaded", style = TextStyle(color = colors.text, fontSize = 19.sp, fontWeight = FontWeight.Bold))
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
                    JuicedText("New playlist", style = TextStyle(color = colors.text, fontSize = 20.sp, fontWeight = FontWeight.Bold))
                    Spacer(Modifier.height(12.dp))
                    GlassSurface(colors, Modifier.fillMaxWidth().height(50.dp), radius = 14.dp, contentPadding = 12.dp) {
                        BasicTextField(
                            value = playlistName,
                            onValueChange = { playlistName = it },
                            singleLine = true,
                            textStyle = juicedBoldStyle(TextStyle(color = colors.text, fontSize = 14.sp)),
                            decorationBox = { inner ->
                                if (playlistName.isEmpty()) JuicedText("Playlist name", style = TextStyle(color = colors.secondaryText, fontSize = 14.sp))
                                inner()
                            }
                        )
                    }
                    Spacer(Modifier.height(16.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        JuicedText(
                            "Cancel",
                            modifier = Modifier.weight(1f).clip(RoundedCornerShape(12.dp)).clickable { showCreatePlaylist = false }.sizeIn(minHeight = 48.dp).padding(12.dp),
                            style = TextStyle(color = colors.secondaryText, fontSize = 13.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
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
                                JuicedText("Create", style = TextStyle(color = colors.text, fontSize = 13.sp, fontWeight = FontWeight.Bold))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun LibrarySongRow(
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
            JuicedText(song.title, maxLines = 1, style = TextStyle(color = colors.text, fontSize = 13.sp, fontWeight = FontWeight.Bold))
            Spacer(Modifier.height(3.dp))
            JuicedText(song.artistName.orEmpty().joinToString(), maxLines = 1, style = TextStyle(color = colors.secondaryText, fontSize = 11.sp))
        }
        IconGlyph(IconKind.Play, palette.accent, Modifier.size(15.dp))
    }
}

@Composable
internal fun LibraryEmptyState(
    title: String,
    message: String,
    colors: JuicedColors,
    action: () -> Unit
) {
    GlassSurface(colors, Modifier.fillMaxWidth(), radius = 20.dp, contentPadding = 17.dp) {
        Column {
            JuicedText(title, style = TextStyle(color = colors.text, fontSize = 15.sp, fontWeight = FontWeight.Bold))
            Spacer(Modifier.height(5.dp))
            JuicedText(message, style = TextStyle(color = colors.secondaryText, fontSize = 12.sp, lineHeight = 18.sp))
            Spacer(Modifier.height(10.dp))
            JuicedText(
                "Explore music",
                modifier = Modifier.clickable(onClick = action).sizeIn(minHeight = 48.dp).padding(vertical = 5.dp),
                style = TextStyle(color = colors.text, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            )
        }
    }
}

@Composable
