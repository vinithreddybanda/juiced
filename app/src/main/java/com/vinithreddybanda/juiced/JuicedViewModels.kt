package com.vinithreddybanda.juiced

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import com.maxrave.domain.mediaservice.handler.MediaPlayerHandler
import com.maxrave.domain.repository.AlbumRepository
import com.maxrave.domain.repository.ArtistRepository
import com.maxrave.domain.repository.HomeRepository
import com.maxrave.domain.repository.LocalPlaylistRepository
import com.maxrave.domain.repository.PlaylistRepository
import com.maxrave.domain.repository.SearchRepository
import com.maxrave.domain.repository.SongRepository
import com.maxrave.domain.repository.StreamRepository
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

class HomeViewModel(
    val player: MediaPlayerHandler,
    val homeRepository: HomeRepository,
    val songRepository: SongRepository,
    val dataStoreManager: com.maxrave.domain.manager.DataStoreManager
) : ViewModel()

class BrowseViewModel(
    val homeRepository: HomeRepository,
    val playlistRepository: PlaylistRepository,
    val player: MediaPlayerHandler,
    val songRepository: SongRepository
) : ViewModel()

class SearchViewModel(
    val searchRepository: SearchRepository,
    val player: MediaPlayerHandler,
    val songRepository: SongRepository,
    val homeRepository: HomeRepository,
    val albumRepository: AlbumRepository,
    val artistRepository: ArtistRepository,
    val playlistRepository: PlaylistRepository,
    val localPlaylistRepository: LocalPlaylistRepository
) : ViewModel()

class LibraryViewModel(
    val player: MediaPlayerHandler,
    val songRepository: SongRepository,
    val playlistRepository: LocalPlaylistRepository,
    val albumRepository: AlbumRepository,
    val artistRepository: ArtistRepository
) : ViewModel()

class PlayerViewModel(
    val player: MediaPlayerHandler,
    val songRepository: SongRepository,
    val streamRepository: StreamRepository
) : ViewModel()

val juicedViewModelModule = module {
    viewModel { AppShellViewModel(get()) }
    viewModel { HomeViewModel(get(), get(), get(), get()) }
    viewModel { BrowseViewModel(get(), get(), get(), get()) }
    viewModel { SearchViewModel(get(), get(), get(), get(), get(), get(), get(), get()) }
    viewModel { LibraryViewModel(get(), get(), get(), get(), get()) }
    viewModel { PlayerViewModel(get(), get(), get()) }
}
