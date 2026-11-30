package com.kmp.imagegeneratorapp.core.di

import org.koin.core.context.startKoin

fun initKoinIos() {
    startKoin {
        modules(appModule + iosKoinModule)
    }
}
