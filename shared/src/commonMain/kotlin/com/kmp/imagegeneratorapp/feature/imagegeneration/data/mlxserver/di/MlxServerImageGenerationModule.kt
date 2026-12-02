package com.kmp.imagegeneratorapp.feature.imagegeneration.data.mlxserver.di

import com.kmp.imagegeneratorapp.feature.imagegeneration.data.mlxserver.MlxServerConfig
import com.kmp.imagegeneratorapp.feature.imagegeneration.data.mlxserver.MlxServerImageGenerationDataSource
import com.kmp.imagegeneratorapp.feature.imagegeneration.data.mlxserver.MlxServerImageRepository
import com.kmp.imagegeneratorapp.feature.imagegeneration.data.mlxserver.createMlxServerHttpClient
import com.kmp.imagegeneratorapp.feature.imagegeneration.domain.repository.ImageRepository
import com.kmp.imagegeneratorapp.feature.settings.domain.repository.SettingsRepository
import org.koin.core.qualifier.named
import org.koin.dsl.module

/** Koin-квалификатор отдельного **mlx-server** бэкенда. */
val MLX_SERVER_BACKEND = named("mlx-server")

/**
 * Отдельный Koin-модуль **mlx-server**.
 *
 * НЕ модифицирует Gemini `imageGenerationModule` и Ollama `ollamaImageGenerationModule`.
 * Можно подключить все три бэкенда одновременно:
 *
 * ```kotlin
 * includes(imageGenerationModule, ollamaImageGenerationModule, mlxServerImageGenerationModule())
 * ```
 *
 * Gemini: `get<ImageRepository>()`; Ollama: `get<ImageRepository>(OLLAMA_BACKEND)`;
 * mlx-server: `get<ImageRepository>(MLX_SERVER_BACKEND)`.
 */
fun mlxServerImageGenerationModule(
    baseUrl: String = MlxServerConfig.DEFAULT_BASE_URL,
    model: String = MlxServerConfig.DEFAULT_MODEL,
) = module {
    single(qualifier = MLX_SERVER_BACKEND) { createMlxServerHttpClient() }

    single(qualifier = MLX_SERVER_BACKEND) {
        MlxServerImageGenerationDataSource(
            client = get(qualifier = MLX_SERVER_BACKEND),
            baseUrl = baseUrl,
            model = model,
            // baseUrl из Settings (mlxServerBaseUrl) читается на момент запроса;
            // если Settings недоступен/пусто — используется [baseUrl].
            baseUrlProvider = { getOrNull<SettingsRepository>()?.mlxServerBaseUrl?.value },
        )
    }

    single<ImageRepository>(qualifier = MLX_SERVER_BACKEND) {
        MlxServerImageRepository(
            dataSource = get(qualifier = MLX_SERVER_BACKEND),
            model = model,
        )
    }
}
