package com.kmp.imagegeneratorapp.core.di

import com.kmp.imagegeneratorapp.core.platform.ImageSaver
import com.kmp.imagegeneratorapp.core.platform.ImageSharer
import com.russhwolf.settings.ExperimentalSettingsImplementation
import com.russhwolf.settings.KeychainSettings
import com.russhwolf.settings.Settings
import org.koin.dsl.module

/** Платформенный Koin-модуль iOS. */
val iosKoinModule = module {
    single { ImageSaver() }
    single { ImageSharer() }
    // Зашифрованное персистентное хранилище настроек (iOS Keychain).
    @OptIn(ExperimentalSettingsImplementation::class)
    single<Settings> { KeychainSettings(service = "com.kmp.imagegeneratorapp.settings") }
}
