package com.kmp.imagegeneratorapp.core.di

import com.kmp.imagegeneratorapp.feature.discover.di.discoverModule
import com.kmp.imagegeneratorapp.feature.gallery.di.galleryModule
import com.kmp.imagegeneratorapp.feature.generate.di.generateModule
import com.kmp.imagegeneratorapp.feature.imagegeneration.data.mlxserver.di.mlxServerImageGenerationModule
import com.kmp.imagegeneratorapp.feature.imagegeneration.data.ollama.di.ollamaImageGenerationModule
import com.kmp.imagegeneratorapp.feature.imagegeneration.di.imageGenerationModule
import com.kmp.imagegeneratorapp.feature.imagegeneration.di.imageSourceModule
import com.kmp.imagegeneratorapp.feature.notifications.di.notificationsModule
import com.kmp.imagegeneratorapp.feature.onboarding.di.onboardingModule
import com.kmp.imagegeneratorapp.feature.result.di.resultModule
import com.kmp.imagegeneratorapp.feature.settings.di.settingsModule
import org.koin.dsl.module

/** Общий Koin appModule; собирает модули фич (см. skill kmp-feature, шаг 4). */
val appModule = module {
    includes(
        imageGenerationModule,
        // Дополнительные изолированные бэкенды (код Gemini не изменён) + переключатель источника.
        ollamaImageGenerationModule(),
        mlxServerImageGenerationModule(),
        imageSourceModule,
        onboardingModule,
        generateModule,
        resultModule,
        notificationsModule,
        discoverModule,
        galleryModule,
        settingsModule,
    )
}
