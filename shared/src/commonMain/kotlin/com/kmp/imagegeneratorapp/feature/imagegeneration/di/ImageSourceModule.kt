package com.kmp.imagegeneratorapp.feature.imagegeneration.di

import com.kmp.imagegeneratorapp.feature.imagegeneration.data.mlxserver.di.MLX_SERVER_BACKEND
import com.kmp.imagegeneratorapp.feature.imagegeneration.data.ollama.di.OLLAMA_BACKEND
import com.kmp.imagegeneratorapp.feature.imagegeneration.data.repository.ImageSourceRouter
import com.kmp.imagegeneratorapp.feature.imagegeneration.domain.repository.ImageRepository
import com.kmp.imagegeneratorapp.feature.settings.domain.repository.SettingsRepository
import org.koin.dsl.module

/**
 * Подключает переключатель источников: неквалифицированный [ImageRepository] = [ImageSourceRouter].
 *
 * Бэкенды не изменяются:
 *  - Gemini [GEMINI_BACKEND] (`ImageRepositoryImpl`, код Gemini не тронут);
 *  - Ollama [OLLAMA_BACKEND] (`OllamaImageRepository`, `x/flux2-klein`);
 *  - mlx-server [MLX_SERVER_BACKEND] (`MlxServerImageRepository`, `AbstractFramework/z-image-turbo-4bit`).
 *
 * Источник выбирается на экране Settings и читается на момент запроса.
 */
val imageSourceModule = module {
    single<ImageRepository> {
        ImageSourceRouter(
            settingsRepository = get<SettingsRepository>(),
            gemini = get<ImageRepository>(GEMINI_BACKEND),
            ollama = get<ImageRepository>(OLLAMA_BACKEND),
            mlxServer = get<ImageRepository>(MLX_SERVER_BACKEND),
        )
    }
}
