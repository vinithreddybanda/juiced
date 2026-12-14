package com.vinithreddybanda.juiced.feature.home
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.maxrave.domain.data.model.home.HomeItem
import com.maxrave.domain.mediaservice.handler.MediaPlayerHandler
import com.maxrave.domain.repository.HomeRepository
import com.maxrave.domain.repository.SongRepository
import com.maxrave.domain.utils.Resource
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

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
