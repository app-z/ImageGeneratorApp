package com.kmp.imagegeneratorapp.core.di

import com.kmp.imagegeneratorapp.BuildKonfig
import com.kmp.imagegeneratorapp.core.config.ApiKeyProvider
import com.kmp.imagegeneratorapp.core.config.AppConfig
import com.kmp.imagegeneratorapp.core.config.DefaultApiKeyProvider
import com.kmp.imagegeneratorapp.core.config.platformCloudRuApiKey
import com.kmp.imagegeneratorapp.feature.discover.di.discoverModule
import com.kmp.imagegeneratorapp.feature.generate.di.generateModule
import com.kmp.imagegeneratorapp.feature.imagegeneration.di.imageGenerationModule
import com.kmp.imagegeneratorapp.feature.notifications.di.notificationsModule
import com.kmp.imagegeneratorapp.feature.onboarding.di.onboardingModule
import com.kmp.imagegeneratorapp.feature.result.di.resultModule
import org.koin.dsl.bind
import org.koin.dsl.module

/** Общий Koin appModule; собирает модули фич (см. skill kmp-feature, шаг 4). */
val appModule = module {
    // --- Core ---
    single {
        DefaultApiKeyProvider(
            cloudRuApiKey = AppConfig.CLOUD_RU_API_KEY
                .ifBlank { BuildKonfig.CLOUD_RU_API_KEY }              // ключ из local.properties
                .ifBlank { platformCloudRuApiKey().orEmpty() }         // runtime env как фолбэк
        )
    } bind ApiKeyProvider::class

    includes(
        imageGenerationModule,
        onboardingModule,
        generateModule,
        resultModule,
        notificationsModule,
        discoverModule,
    )
}
