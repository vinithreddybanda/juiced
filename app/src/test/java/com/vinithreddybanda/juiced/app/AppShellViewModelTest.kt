package com.vinithreddybanda.juiced.app

import com.vinithreddybanda.juiced.ThemeMode
import org.junit.Assert.assertEquals
import org.junit.Test

class AppShellViewModelTest {
    @Test
    fun selectedTabUpdatesUiState() {
        val viewModel = AppShellViewModel()

        viewModel.selectTab(3)

        assertEquals(3, viewModel.uiState.value.selectedTab)
    }

    @Test
    fun themeModeUpdatesUiState() {
        val viewModel = AppShellViewModel()

        viewModel.setThemeMode(ThemeMode.Light)

        assertEquals(ThemeMode.Light, viewModel.uiState.value.themeMode)
    }
}
