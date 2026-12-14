package com.vinithreddybanda.juiced.di

import com.vinithreddybanda.juiced.app.AppShellViewModel
import com.vinithreddybanda.juiced.feature.home.HomeViewModel
import com.vinithreddybanda.juiced.feature.browse.BrowseViewModel
import com.vinithreddybanda.juiced.feature.search.SearchViewModel
import com.vinithreddybanda.juiced.feature.library.LibraryViewModel
import com.vinithreddybanda.juiced.feature.player.PlayerViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val juicedViewModelModule = module {
    viewModel { AppShellViewModel(get()) }
    viewModel { HomeViewModel(get(), get(), get(), get()) }
    viewModel { BrowseViewModel(get(), get(), get(), get()) }
    viewModel { SearchViewModel(get(), get(), get(), get(), get(), get(), get(), get()) }
    viewModel { LibraryViewModel(get(), get(), get(), get(), get()) }
    viewModel { PlayerViewModel(get(), get(), get()) }
}
