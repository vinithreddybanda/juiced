package com.vinithreddybanda.juiced

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import com.maxrave.domain.mediaservice.handler.MediaPlayerHandler
import com.maxrave.domain.mediaservice.handler.QueueData
import com.maxrave.domain.mediaservice.handler.PlaylistType
import com.maxrave.domain.data.model.streams.YouTubeWatchEndpoint
import com.maxrave.common.Config
import com.maxrave.domain.repository.AlbumRepository
import com.maxrave.domain.repository.ArtistRepository
import com.maxrave.domain.repository.HomeRepository
import com.maxrave.domain.repository.LocalPlaylistRepository
import com.maxrave.domain.repository.PlaylistRepository
import com.maxrave.domain.repository.SearchRepository
import com.maxrave.domain.repository.SongRepository
import com.maxrave.domain.repository.StreamRepository
import com.maxrave.domain.data.model.searchResult.songs.SongsResult
import com.maxrave.domain.data.model.searchResult.artists.ArtistsResult
import com.maxrave.domain.data.model.searchResult.albums.AlbumsResult
import com.maxrave.domain.data.model.searchResult.playlists.PlaylistsResult
import com.maxrave.domain.data.model.home.HomeItem
import com.maxrave.domain.data.model.mood.MoodSection
import com.maxrave.domain.data.model.mood.moodmoments.MoodsMomentObject
import com.maxrave.domain.data.entities.LocalPlaylistEntity
import com.maxrave.domain.data.entities.SongEntity
import com.maxrave.domain.utils.Resource
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.isActive
import kotlinx.coroutines.flow.first
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

data class AppShellUiState(
    val selectedTab: Int = 0,
    val themeMode: ThemeMode = ThemeMode.Dark
)

class AppShellViewModel(
    val player: MediaPlayerHandler
) : ViewModel() {
    private val _uiState = MutableStateFlow(AppShellUiState())
    val uiState = _uiState.asStateFlow()

    fun selectTab(tab: Int) {
        _uiState.value = _uiState.value.copy(selectedTab = tab)
    }

    fun setThemeMode(mode: ThemeMode) {
        _uiState.value = _uiState.value.copy(themeMode = mode)
    }
}

data class HomeUiState(
    val shelves: List<HomeItem> = emptyList(),
    val continuation: String? = null,
    val isLoading: Boolean = true,
    val isLoadingMore: Boolean = false,
    val errorMessage: String? = null
)

class HomeViewModel(
    val player: MediaPlayerHandler,
    val homeRepository: HomeRepository,
    val songRepository: SongRepository,
    val dataStoreManager: com.maxrave.domain.manager.DataStoreManager
) : ViewModel() {
    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState = _uiState.asStateFlow()
    val mostPlayedSongs = songRepository.getMostPlayedSongs()
    private var homeJob: Job? = null
    private var releasesJob: Job? = null

    fun loadHome() {
        if (homeJob?.isActive == true) return
        homeJob = viewModelScope.launch {
            homeRepository.getHomeData(viewString = "View all", songString = "Song").collect { response ->
                when (response) {
                    is Resource.Success -> _uiState.value = _uiState.value.copy(
                        shelves = response.data?.second.orEmpty(),
                        continuation = response.data?.first,
                        isLoading = false,
                        errorMessage = null
                    )
                    is Resource.Error -> _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = response.message
                    )
                }
            }
        }
        releasesJob = viewModelScope.launch {
            homeRepository.getNewRelease("New releases", "Music videos").collect { response ->
                if (response is Resource.Success) {
                    val incoming = response.data.orEmpty()
                    if (incoming.isNotEmpty()) {
                        val current = _uiState.value.shelves
                        _uiState.value = _uiState.value.copy(
                            shelves = incoming + current.filterNot { existing -> incoming.any { it.title == existing.title } }
                        )
                    }
                }
            }
        }
    }

    fun loadMore() {
        val token = _uiState.value.continuation ?: return
        if (_uiState.value.isLoadingMore) return
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoadingMore = true)
            try {
                when (val response = homeRepository.getHomeDataContinue(token, "View all", "Song").first()) {
                    is Resource.Success -> response.data?.let { page ->
                        _uiState.value = _uiState.value.copy(
                            shelves = _uiState.value.shelves + page.second,
                            continuation = page.first
                        )
                    }
                    is Resource.Error -> _uiState.value = _uiState.value.copy(errorMessage = response.message)
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _uiState.value = _uiState.value.copy(errorMessage = exception.message ?: "Could not load more music.")
            } finally {
                _uiState.value = _uiState.value.copy(isLoadingMore = false)
            }
        }
    }
}

data class BrowseUiState(
    val sections: List<MoodSection> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val selectedMood: MoodsMomentObject? = null,
    val isLoadingMood: Boolean = false
)

class BrowseViewModel(
    val homeRepository: HomeRepository,
    val playlistRepository: PlaylistRepository,
    val player: MediaPlayerHandler,
    val songRepository: SongRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(BrowseUiState())
    val uiState = _uiState.asStateFlow()
    private var sectionsJob: Job? = null
    private var moodJob: Job? = null

    fun loadSections() {
        if (sectionsJob?.isActive == true) return
        sectionsJob = viewModelScope.launch {
            homeRepository.getMoodAndMomentsData().collect { response ->
                when (response) {
                    is Resource.Success -> _uiState.value = _uiState.value.copy(
                        sections = response.data?.sections.orEmpty(),
                        isLoading = false,
                        errorMessage = null
                    )
                    is Resource.Error -> _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = response.message
                    )
                }
            }
        }
    }

    fun loadMood(params: String) {
        moodJob?.cancel()
        moodJob = viewModelScope.launch {
            _uiState.value = _uiState.value.copy(selectedMood = null, isLoadingMood = true)
            homeRepository.getMoodData(params).collect { response ->
                when (response) {
                    is Resource.Success -> _uiState.value = _uiState.value.copy(
                        selectedMood = response.data,
                        isLoadingMood = false,
                        errorMessage = null
                    )
                    is Resource.Error -> _uiState.value = _uiState.value.copy(
                        isLoadingMood = false,
                        errorMessage = response.message
                    )
                }
            }
        }
    }

    fun clearMood() {
        moodJob?.cancel()
        _uiState.value = _uiState.value.copy(selectedMood = null, isLoadingMood = false)
    }
}

data class SearchUiState(
    val songs: List<SongsResult> = emptyList(),
    val artists: List<ArtistsResult> = emptyList(),
    val albums: List<AlbumsResult> = emptyList(),
    val playlists: List<PlaylistsResult> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class SearchViewModel(
    val searchRepository: SearchRepository,
    val player: MediaPlayerHandler,
    val songRepository: SongRepository,
    val homeRepository: HomeRepository,
    val albumRepository: AlbumRepository,
    val artistRepository: ArtistRepository,
    val playlistRepository: PlaylistRepository,
    val localPlaylistRepository: LocalPlaylistRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(SearchUiState())
    val uiState = _uiState.asStateFlow()
    private var searchJob: Job? = null

    fun search(query: String, category: String) {
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            val term = query.trim()
            _uiState.value = SearchUiState(isLoading = term.length >= 2)
            if (term.length < 2) return@launch

            try {
                delay(180)
                when (category) {
                    "Songs" -> searchRepository.getSearchDataSong(term).collect { response ->
                        when (response) {
                            is Resource.Success -> _uiState.value = _uiState.value.copy(songs = response.data.orEmpty(), isLoading = false)
                            is Resource.Error -> _uiState.value = _uiState.value.copy(songs = response.data.orEmpty(), errorMessage = response.message, isLoading = false)
                        }
                    }
                    "Artists" -> searchRepository.getSearchDataArtist(term).collect { response ->
                        when (response) {
                            is Resource.Success -> _uiState.value = _uiState.value.copy(artists = response.data.orEmpty(), isLoading = false)
                            is Resource.Error -> _uiState.value = _uiState.value.copy(artists = response.data.orEmpty(), errorMessage = response.message, isLoading = false)
                        }
                    }
                    "Albums" -> searchRepository.getSearchDataAlbum(term).collect { response ->
                        when (response) {
                            is Resource.Success -> _uiState.value = _uiState.value.copy(albums = response.data.orEmpty(), isLoading = false)
                            is Resource.Error -> _uiState.value = _uiState.value.copy(albums = response.data.orEmpty(), errorMessage = response.message, isLoading = false)
                        }
                    }
                    else -> searchRepository.getSearchDataPlaylist(term).collect { response ->
                        when (response) {
                            is Resource.Success -> _uiState.value = _uiState.value.copy(playlists = response.data.orEmpty(), isLoading = false)
                            is Resource.Error -> _uiState.value = _uiState.value.copy(playlists = response.data.orEmpty(), errorMessage = response.message, isLoading = false)
                        }
                    }
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _uiState.value = _uiState.value.copy(errorMessage = exception.message ?: "Search failed. Please try again.")
            } finally {
                if (currentCoroutineContext().isActive) {
                    _uiState.value = _uiState.value.copy(isLoading = false)
                }
            }
        }
    }
}

class LibraryViewModel(
    val player: MediaPlayerHandler,
    val songRepository: SongRepository,
    val playlistRepository: LocalPlaylistRepository,
    val albumRepository: AlbumRepository,
    val artistRepository: ArtistRepository
) : ViewModel() {
    val likedSongs = songRepository.getLikedSongs()
    val mostPlayedSongs = songRepository.getMostPlayedSongs()
    val downloadedSongs = songRepository.getDownloadedSongs()
    val playlists = playlistRepository.getAllLocalPlaylists()
    val albums = albumRepository.getLikedAlbums()
    val artists = artistRepository.getFollowedArtists()

    private val _playlistTracks = MutableStateFlow<List<SongEntity>>(emptyList())
    val playlistTracks = _playlistTracks.asStateFlow()

    fun loadPlaylistTracks(playlist: LocalPlaylistEntity?) {
        viewModelScope.launch {
            _playlistTracks.value = playlist?.let { playlistRepository.getFullPlaylistTracks(it.id) }.orEmpty()
        }
    }
}

data class PlayerRadioUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class PlayerViewModel(
    val player: MediaPlayerHandler,
    val songRepository: SongRepository,
    val streamRepository: StreamRepository
) : ViewModel() {
    private val _radioState = MutableStateFlow(PlayerRadioUiState())
    val radioState = _radioState.asStateFlow()

    suspend fun formatFlow(mediaId: String) = streamRepository.getFormatFlow(mediaId)

    fun clearRadioState() {
        _radioState.value = PlayerRadioUiState()
    }

    fun startRadio(videoId: String, title: String) {
        if (videoId.isBlank()) {
            _radioState.value = PlayerRadioUiState(errorMessage = "This track has no YouTube Music video ID.")
            return
        }
        viewModelScope.launch {
            _radioState.value = PlayerRadioUiState(isLoading = true)
            try {
                val endpoint = YouTubeWatchEndpoint(videoId = videoId, playlistId = "RDAMVM$videoId")
                val response = songRepository.getRadioFromEndpoint(endpoint).first()
                if (response is Resource.Success) {
                    val data = response.data
                    val tracks = data?.first.orEmpty()
                    if (tracks.isEmpty()) {
                        _radioState.value = PlayerRadioUiState(errorMessage = "YouTube Music returned no radio tracks.")
                        return@launch
                    }
                    player.reset()
                    player.setQueueData(
                        QueueData.Data(
                            listTracks = tracks,
                            firstPlayedTrack = tracks.first(),
                            playlistId = "RDAMVM$videoId",
                            playlistName = "$title Radio",
                            playlistType = PlaylistType.RADIO,
                            continuation = data?.second
                        )
                    )
                    player.loadMediaItem(tracks.first(), Config.RADIO_CLICK, 0)
                    _radioState.value = PlayerRadioUiState()
                } else {
                    _radioState.value = PlayerRadioUiState(errorMessage = response.message ?: "Could not start radio.")
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _radioState.value = PlayerRadioUiState(errorMessage = exception.message ?: "Could not start radio.")
            } finally {
                _radioState.value = _radioState.value.copy(isLoading = false)
            }
        }
    }
}

val juicedViewModelModule = module {
    viewModel { AppShellViewModel(get()) }
    viewModel { HomeViewModel(get(), get(), get(), get()) }
    viewModel { BrowseViewModel(get(), get(), get(), get()) }
    viewModel { SearchViewModel(get(), get(), get(), get(), get(), get(), get(), get()) }
    viewModel { LibraryViewModel(get(), get(), get(), get(), get()) }
    viewModel { PlayerViewModel(get(), get(), get()) }
}
