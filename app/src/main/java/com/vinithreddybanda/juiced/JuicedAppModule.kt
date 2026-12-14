package com.vinithreddybanda.juiced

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
