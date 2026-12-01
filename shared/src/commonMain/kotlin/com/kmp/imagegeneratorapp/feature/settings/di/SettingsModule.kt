package com.kmp.imagegeneratorapp.feature.settings.di

import com.kmp.imagegeneratorapp.BuildKonfig
import com.kmp.imagegeneratorapp.core.config.ApiKeyProvider
import com.kmp.imagegeneratorapp.core.config.AppConfig
import com.kmp.imagegeneratorapp.core.config.platformCloudRuApiKey
import com.kmp.imagegeneratorapp.feature.settings.data.repository.SettingsRepositoryImpl
import com.kmp.imagegeneratorapp.feature.settings.domain.repository.SettingsRepository
import com.kmp.imagegeneratorapp.feature.settings.presentation.settings.SettingsViewModel
import com.russhwolf.settings.MapSettings
import com.russhwolf.settings.Settings
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

/** Koin-модуль фичи settings (см. skill kmp-feature, шаг 4). */
val settingsModule = module {
    // Общее runtime-хранилище настроек + поставщик API-ключа для сетевого слоя.
    single<SettingsRepositoryImpl> {
        SettingsRepositoryImpl(
            // Зашифрованное персистентное хранилище, предоставляемое платформенным модулем Koin
            // (Android `EncryptedSharedPreferences`, iOS Keychain); in-memory `MapSettings` как fallback.
            settings = getOrNull<Settings>() ?: MapSettings(),
            // Начальное значение cloudRuApiKey, если ничего не сохранено (см. также экран Settings):
            // 1. значение в коде (AppConfig);
            // 2. ключ из local.properties (BuildKonfig CLOUD_RU_API_KEY);
            // 3. runtime env CLOUD_RU_API_KEY как фолбэк.
            initialCloudRuApiKey = AppConfig.CLOUD_RU_API_KEY
                .ifBlank { BuildKonfig.CLOUD_RU_API_KEY }
                .ifBlank { platformCloudRuApiKey().orEmpty() },
            initialImageModel = AppConfig.IMAGE_MODEL,
        )
    }
    single<SettingsRepository> { get<SettingsRepositoryImpl>() }
    single<ApiKeyProvider> { get<SettingsRepositoryImpl>() }

    viewModelOf(::SettingsViewModel)
}
