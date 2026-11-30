package com.kmp.imagegeneratorapp.feature.imagegeneration.di

import com.kmp.imagegeneratorapp.feature.imagegeneration.data.remote.api.ImageGenerationApi
import com.kmp.imagegeneratorapp.feature.imagegeneration.data.remote.api.createCloudRuHttpClient
import com.kmp.imagegeneratorapp.feature.imagegeneration.data.repository.ImageRepositoryImpl
import com.kmp.imagegeneratorapp.feature.imagegeneration.domain.model.GenerationResultStore
import com.kmp.imagegeneratorapp.feature.imagegeneration.domain.repository.ImageRepository
import com.kmp.imagegeneratorapp.feature.imagegeneration.domain.usecase.GenerateImageUseCase
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

/** Koin-модуль фичи image-generation (см. skill kmp-feature, шаг 4). */
val imageGenerationModule = module {
    single { createCloudRuHttpClient() }
    single { ImageGenerationApi(client = get(), apiKeyProvider = get()) }
    single<ImageRepository> { ImageRepositoryImpl(api = get()) }
    factoryOf(::GenerateImageUseCase)
    singleOf(::GenerationResultStore)
}
