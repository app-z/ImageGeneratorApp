package com.kmp.imagegeneratorapp.feature.generate.di

import com.kmp.imagegeneratorapp.feature.generate.presentation.generate.GenerateViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val generateModule = module {
    viewModelOf(::GenerateViewModel)
}
