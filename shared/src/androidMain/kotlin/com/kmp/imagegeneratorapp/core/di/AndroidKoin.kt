package com.kmp.imagegeneratorapp.core.di

import android.content.Context
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

fun initKoinAndroid(appContext: Context) {
    startKoin {
        androidContext(appContext)
        modules(appModule + androidKoinModule(appContext))
    }
}
