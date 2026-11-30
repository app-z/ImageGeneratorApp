package com.kmp.imagegeneratorapp.core.di

import com.kmp.imagegeneratorapp.core.platform.ImageSaver
import com.kmp.imagegeneratorapp.core.platform.ImageSharer
import org.koin.dsl.module

/** Платформенный Koin-модуль iOS. */
val iosKoinModule = module {
    single { ImageSaver() }
    single { ImageSharer() }
}
