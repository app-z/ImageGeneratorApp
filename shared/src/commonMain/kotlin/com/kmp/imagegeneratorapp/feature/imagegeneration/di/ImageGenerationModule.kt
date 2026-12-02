package com.kmp.imagegeneratorapp.feature.imagegeneration.di

import com.kmp.imagegeneratorapp.feature.imagegeneration.data.remote.api.ImageGenerationApi
import com.kmp.imagegeneratorapp.feature.settings.domain.repository.SettingsRepository
import com.kmp.imagegeneratorapp.feature.imagegeneration.data.remote.api.createCloudRuHttpClient
import com.kmp.imagegeneratorapp.feature.imagegeneration.data.repository.ImageRepositoryImpl
import com.kmp.imagegeneratorapp.feature.imagegeneration.domain.model.GenerationResultStore
import com.kmp.imagegeneratorapp.feature.imagegeneration.domain.repository.ImageRepository
import com.kmp.imagegeneratorapp.feature.imagegeneration.domain.usecase.GenerateImageUseCase
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.core.qualifier.named
import org.koin.dsl.bind
import org.koin.dsl.module

/** Koin-квалификатор существующего Gemini-бэкенда (код Gemini не изменён). */
val GEMINI_BACKEND = named("gemini")

/** Koin-модуль фичи image-generation (см. skill kmp-feature, шаг 4). */
val imageGenerationModule = module {
    single { createCloudRuHttpClient() }
    single {
        val settingsRepository = get<SettingsRepository>()
        ImageGenerationApi(
            client = get(),
            apiKeyProvider = get(),
            // Имя модели (IMAGE_MODEL) читается на момент запроса из настроек.
            modelProvider = { settingsRepository.imageModel.value },
        )
    }
    // Gemini-бэкенд: класс ImageRepositoryImpl НЕ изменён, регистрируется под квалификатором.
    // Неквалифицированный ImageRepository предоставляет imageSourceModule (ImageSourceRouter).
    single<ImageRepositoryImpl> { ImageRepositoryImpl(api = get()) }
    single<ImageRepository>(GEMINI_BACKEND) { get<ImageRepositoryImpl>() }
    factoryOf(::GenerateImageUseCase)
    singleOf(::GenerationResultStore)
}
