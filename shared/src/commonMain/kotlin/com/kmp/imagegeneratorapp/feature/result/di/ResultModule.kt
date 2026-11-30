package com.kmp.imagegeneratorapp.feature.result.di

import com.kmp.imagegeneratorapp.feature.result.presentation.result.ResultViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val resultModule = module {
    viewModelOf(::ResultViewModel)
}
