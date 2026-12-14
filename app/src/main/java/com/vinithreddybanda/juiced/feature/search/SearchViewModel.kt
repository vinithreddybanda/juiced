package com.vinithreddybanda.juiced.feature.search
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.maxrave.domain.data.model.searchResult.songs.SongsResult
import com.maxrave.domain.data.model.streams.YouTubeWatchEndpoint
import com.maxrave.domain.data.model.searchResult.artists.ArtistsResult
import com.maxrave.domain.data.model.searchResult.albums.AlbumsResult
import com.maxrave.domain.data.model.searchResult.playlists.PlaylistsResult
import com.maxrave.domain.mediaservice.handler.MediaPlayerHandler
import com.maxrave.domain.repository.AlbumRepository
import com.maxrave.domain.repository.ArtistRepository
import com.maxrave.domain.repository.HomeRepository
import com.maxrave.domain.repository.LocalPlaylistRepository
import com.maxrave.domain.repository.PlaylistRepository
import com.maxrave.domain.repository.SearchRepository
import com.maxrave.domain.repository.SongRepository
import com.maxrave.domain.utils.Resource
import com.maxrave.domain.utils.toTrack
import com.maxrave.domain.utils.toSongEntity
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class SearchUiState(
    val songs: List<SongsResult> = emptyList(),
    val artists: List<ArtistsResult> = emptyList(),
    val albums: List<AlbumsResult> = emptyList(),
    val playlists: List<PlaylistsResult> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class SearchViewModel(
    private val searchRepository: SearchRepository,
    val player: MediaPlayerHandler,
    private val songRepository: SongRepository,
    private val homeRepository: HomeRepository,
    private val albumRepository: AlbumRepository,
    private val artistRepository: ArtistRepository,
    private val playlistRepository: PlaylistRepository,
    private val localPlaylistRepository: LocalPlaylistRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(SearchUiState())
    val uiState = _uiState.asStateFlow()
    val localPlaylists = localPlaylistRepository.getAllLocalPlaylists()
    private var searchJob: Job? = null

    fun getRadioFromEndpoint(endpoint: YouTubeWatchEndpoint) = songRepository.getRadioFromEndpoint(endpoint)
    fun getAlbumData(browseId: String) = albumRepository.getAlbumData(browseId)
    fun getArtistData(browseId: String) = artistRepository.getArtistData(browseId)
    fun getArtistById(channelId: String) = artistRepository.getArtistById(channelId)
    fun getBrowsePage(browseId: String, params: String?, type: String) =
        homeRepository.getBrowsePage(browseId, params, type)
    fun getFullPlaylistData(playlistId: String, type: String) =
        playlistRepository.getFullPlaylistData(playlistId, type)
    fun getPlaylistData(playlistId: String, type: String) =
        playlistRepository.getPlaylistData(playlistId, type)

    fun followArtist(channelId: String, followed: Boolean) {
        viewModelScope.launch {
            artistRepository.updateFollowedStatus(channelId, if (followed) 1 else 0)
        }
    }

    fun addTrackToPlaylist(playlistId: Long, song: SongsResult, playlistTitle: String, onComplete: () -> Unit) {
        viewModelScope.launch {
            localPlaylistRepository.addTrackToLocalPlaylist(
                id = playlistId,
                song = song.toTrack().toSongEntity(),
                successMessage = "Added to $playlistTitle",
                updatedYtMessage = "Playlist updated",
                errorMessage = "Could not add track"
            ).collect { }
            onComplete()
        }
    }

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
