package com.vinithreddybanda.juiced.feature.library
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.maxrave.domain.data.entities.LocalPlaylistEntity
import com.maxrave.domain.data.entities.SongEntity
import com.maxrave.domain.mediaservice.handler.MediaPlayerHandler
import com.maxrave.domain.repository.AlbumRepository
import com.maxrave.domain.repository.ArtistRepository
import com.maxrave.domain.repository.LocalPlaylistRepository
import com.maxrave.domain.repository.SongRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class LibraryViewModel(
    val player: MediaPlayerHandler,
    private val songRepository: SongRepository,
    private val playlistRepository: LocalPlaylistRepository,
    private val albumRepository: AlbumRepository,
    private val artistRepository: ArtistRepository
) : ViewModel() {
    val likedSongs = songRepository.getLikedSongs()
    val mostPlayedSongs = songRepository.getMostPlayedSongs()
    val downloadedSongs = songRepository.getDownloadedSongs()
    val playlists = playlistRepository.getAllLocalPlaylists()
    val albums = albumRepository.getLikedAlbums()
    val artists = artistRepository.getFollowedArtists()

    private val _playlistTracks = MutableStateFlow<List<SongEntity>>(emptyList())
    val playlistTracks = _playlistTracks.asStateFlow()

    fun createPlaylist(title: String, onCreated: () -> Unit) {
        if (title.isBlank()) return
        viewModelScope.launch {
            playlistRepository.insertLocalPlaylist(
                LocalPlaylistEntity(title = title.trim()),
                successMessage = "Playlist created"
            ).collect { onCreated() }
        }
    }

    fun loadPlaylistTracks(playlist: LocalPlaylistEntity?) {
        viewModelScope.launch {
            _playlistTracks.value = playlist?.let { playlistRepository.getFullPlaylistTracks(it.id) }.orEmpty()
        }
    }
}
