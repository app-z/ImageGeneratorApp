package com.kmp.imagegeneratorapp.feature.discover.di

import com.kmp.imagegeneratorapp.feature.discover.data.repository.LocalDiscoverRepository
import com.kmp.imagegeneratorapp.feature.discover.domain.repository.DiscoverRepository
import com.kmp.imagegeneratorapp.feature.discover.domain.usecase.GetDiscoverItemsUseCase
import com.kmp.imagegeneratorapp.feature.discover.presentation.discover.DiscoverViewModel
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module

val discoverModule = module {
    singleOf(::LocalDiscoverRepository) bind DiscoverRepository::class
    factoryOf(::GetDiscoverItemsUseCase)
    viewModelOf(::DiscoverViewModel)
}
