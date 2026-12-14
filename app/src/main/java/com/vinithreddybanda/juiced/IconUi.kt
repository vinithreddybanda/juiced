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


internal enum class IconKind {
    Home, Browse, Search, Library, Tune, Radio,
    Heart, HeartFilled, Queue, Shuffle, Previous, Next, Play, Pause,
    Repeat, RepeatOne, ChevronDown, ChevronLeft, ChevronRight, Plus, Check, Close
}

internal fun IconKind.sfSymbolName(): String = when (this) {
    IconKind.Home -> "house.fill"
    IconKind.Browse -> "square.grid.2x2.fill"
    IconKind.Search -> "magnifyingglass"
    IconKind.Library -> "books.vertical.fill"
    IconKind.Tune -> "slider.horizontal.3"
    IconKind.Radio -> "dot.radiowaves.left.and.right"
    IconKind.Heart -> "heart"
    IconKind.HeartFilled -> "heart.fill"
    IconKind.Queue -> "list.bullet"
    IconKind.Shuffle -> "shuffle"
    IconKind.Previous -> "backward.end.fill"
    IconKind.Next -> "forward.end.fill"
    IconKind.Play -> "play.fill"
    IconKind.Pause -> "pause.fill"
    IconKind.Repeat -> "repeat"
    IconKind.RepeatOne -> "repeat.1"
    IconKind.ChevronDown -> "chevron.down"
    IconKind.ChevronLeft -> "chevron.left"
    IconKind.ChevronRight -> "chevron.right"
    IconKind.Plus -> "plus"
    IconKind.Check -> "checkmark"
    IconKind.Close -> "xmark"
}

@Composable
internal fun IconGlyph(
    kind: IconKind,
    color: Color,
    modifier: Modifier = Modifier
) {
    val symbol = remember(kind) { SfSymbol[kind.sfSymbolName()] }
    SfSymbolIcon(
        symbol = symbol,
        modifier = modifier,
        size = 20.dp,
        weight = SfWeight.Bold,
        mode = SfRenderingMode.Monochrome,
        tint = color,
        contentDescription = null
    )
}

