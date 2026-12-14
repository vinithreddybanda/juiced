package com.vinithreddybanda.juiced.feature.player
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.maxrave.common.Config
import com.maxrave.domain.data.model.streams.YouTubeWatchEndpoint
import com.maxrave.domain.mediaservice.handler.MediaPlayerHandler
import com.maxrave.domain.mediaservice.handler.PlaylistType
import com.maxrave.domain.mediaservice.handler.QueueData
import com.maxrave.domain.repository.SongRepository
import com.maxrave.domain.repository.StreamRepository
import com.maxrave.domain.utils.Resource
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

data class PlayerRadioUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class PlayerViewModel(
    val player: MediaPlayerHandler,
    private val songRepository: SongRepository,
    private val streamRepository: StreamRepository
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
