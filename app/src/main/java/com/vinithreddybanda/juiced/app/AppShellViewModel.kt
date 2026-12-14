package com.vinithreddybanda.juiced.app

import com.vinithreddybanda.juiced.ThemeMode
import androidx.lifecycle.ViewModel
import com.maxrave.domain.mediaservice.handler.MediaPlayerHandler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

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
