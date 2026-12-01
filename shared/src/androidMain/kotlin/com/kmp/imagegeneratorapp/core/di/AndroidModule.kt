package com.kmp.imagegeneratorapp.core.di

import android.content.Context
import com.kmp.imagegeneratorapp.core.platform.ImageSaver
import com.kmp.imagegeneratorapp.core.platform.ImageSharer
import com.kmp.imagegeneratorapp.core.platform.createEncryptedSettings
import com.russhwolf.settings.Settings
import org.koin.dsl.module

/** Платформенный Koin-модуль Android. */
fun androidKoinModule(appContext: Context) = module {
    single<Context> { appContext.applicationContext }
    single { ImageSaver(get()) }
    single { ImageSharer(get()) }
    // Зашифрованное персистентное хранилище настроек (EncryptedSharedPreferences).
    single<Settings> { createEncryptedSettings(appContext.applicationContext, name = "genipic_secure_settings") }
}
