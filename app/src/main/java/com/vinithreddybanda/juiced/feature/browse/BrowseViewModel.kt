package com.vinithreddybanda.juiced.feature.browse
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.maxrave.domain.data.model.mood.MoodSection
import com.maxrave.domain.data.model.mood.moodmoments.MoodsMomentObject
import com.maxrave.domain.mediaservice.handler.MediaPlayerHandler
import com.maxrave.domain.repository.HomeRepository
import com.maxrave.domain.repository.PlaylistRepository
import com.maxrave.domain.repository.SongRepository
import com.maxrave.domain.utils.Resource
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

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
