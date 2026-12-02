package com.kmp.imagegeneratorapp.feature.imagegeneration.data.mlxserver

import kotlinx.serialization.json.Json

/**
 * Конфигурация отдельного бэкенда **mlx-server** (локальный MLX-сервер, OpenAI-совместимый).
 *
 * Этот источник НЕ трогает существующий код Gemini/Cloud.ru и НЕ переиспользует
 * Ollama-код. Отдельный набор DTO, парсер, data source, репозиторий и Koin-модуль.
 *
 * Пример (проверено локально, HTTP 200):
 * ```
 * curl -X POST http://127.0.0.1:8000/v1/images/generations \
 *   -H "Content-Type: application/json" \
 *   -d '{"prompt":"a cute cat","model":"AbstractFramework/z-image-turbo-4bit"}'
 * ```
 * Ответ:
 * ```json
 * {"created":149761,"data":[{"b64_json":"iVBORw0KGgo..."}]}
 * ```
 */
object MlxServerConfig {

    /** Порт mlx-server по умолчанию. */
    const val DEFAULT_PORT: Int = 8000

    /** Базовый URL OpenAI-совместимого API mlx-server. */
    const val DEFAULT_BASE_URL: String = "http://127.0.0.1:$DEFAULT_PORT/v1"

    /** Модель генерации изображений. */
    const val DEFAULT_MODEL: String = "AbstractFramework/z-image-turbo-4bit"

    /** Путь эндпоинта генерации изображений. */
    const val IMAGES_GENERATIONS_PATH: String = "images/generations"

    /** MIME-тип по умолчанию (mlx-server отдаёт PNG; base64 начинается с `iVBORw0KGgo`). */
    const val DEFAULT_MIME_TYPE: String = "image/png"
}

/** Толерантный [Json] для парсинга ответов mlx-server. */
val MlxServerJson: Json = Json {
    ignoreUnknownKeys = true
    isLenient = true
    coerceInputValues = true
    explicitNulls = false
    encodeDefaults = true
}
