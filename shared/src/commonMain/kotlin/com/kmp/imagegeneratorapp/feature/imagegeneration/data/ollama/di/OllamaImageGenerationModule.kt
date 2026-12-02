package com.kmp.imagegeneratorapp.feature.imagegeneration.data.ollama.di

import com.kmp.imagegeneratorapp.feature.imagegeneration.data.ollama.OllamaConfig
import com.kmp.imagegeneratorapp.feature.imagegeneration.data.ollama.OllamaImageGenerationDataSource
import com.kmp.imagegeneratorapp.feature.imagegeneration.data.ollama.OllamaImageRepository
import com.kmp.imagegeneratorapp.feature.imagegeneration.data.ollama.createOllamaHttpClient
import com.kmp.imagegeneratorapp.feature.imagegeneration.domain.repository.ImageRepository
import org.koin.core.qualifier.named
import org.koin.dsl.module

/** Koin-квалификатор отдельного Ollama-бэкенда. Gemini-бэкенд остаётся без имени. */
val OLLAMA_BACKEND = named("ollama")

/**
 * Отдельный Koin-модуль Ollama-бэкенда.
 *
 * НЕ модифицирует [com.kmp.imagegeneratorapp.feature.imagegeneration.di.imageGenerationModule] (Gemini).
 * Подключите его ДОПОЛНИТЕЛЬНО к `imageGenerationModule`, чтобы поддерживать два бэкенда одновременно:
 *
 * ```kotlin
 * includes(imageGenerationModule, ollamaImageGenerationModule)
 * ```
 *
 * Gemini: `get<ImageRepository>()`.
 * Ollama: `get<ImageRepository>(OLLAMA_BACKEND)`.
 *
 * @param baseUrl базовый URL Ollama, по умолчанию [OllamaConfig.DEFAULT_BASE_URL] (`http://localhost:11434/v1`).
 *   На Android до Mac используйте `http://<IP-Mac>:11434/v1` или `http://10.0.2.2:11434/v1` (эмулятор).
 * @param model модель Ollama, по умолчанию [OllamaConfig.DEFAULT_MODEL] (`x/flux2-klein`).
 * @param apiKey опциональный Bearer-ключ (локальный Ollama игнорирует; для Ollama Cloud).
 */
fun ollamaImageGenerationModule(
    baseUrl: String = OllamaConfig.DEFAULT_BASE_URL,
    model: String = OllamaConfig.DEFAULT_MODEL,
    apiKey: String? = OllamaConfig.DEFAULT_API_KEY,
) = module {
    single(qualifier = OLLAMA_BACKEND) { createOllamaHttpClient() }

    single(qualifier = OLLAMA_BACKEND) {
        OllamaImageGenerationDataSource(
            client = get(qualifier = OLLAMA_BACKEND),
            baseUrl = baseUrl,
            model = model,
            apiKey = apiKey,
        )
    }

    single<ImageRepository>(qualifier = OLLAMA_BACKEND) {
        OllamaImageRepository(
            dataSource = get(qualifier = OLLAMA_BACKEND),
            model = model,
        )
    }
}
