package com.kmp.imagegeneratorapp.core.di

import android.content.Context
import com.kmp.imagegeneratorapp.core.platform.ImageSaver
import com.kmp.imagegeneratorapp.core.platform.ImageSharer
import org.koin.dsl.module

/** Платформенный Koin-модуль Android. */
fun androidKoinModule(appContext: Context) = module {
    single<Context> { appContext.applicationContext }
    single { ImageSaver(get()) }
    single { ImageSharer(get()) }
}
