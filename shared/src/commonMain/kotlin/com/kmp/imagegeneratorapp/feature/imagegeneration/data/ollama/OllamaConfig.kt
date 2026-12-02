package com.kmp.imagegeneratorapp.feature.imagegeneration.data.ollama

import kotlinx.serialization.json.Json

/**
 * Конфигурация отдельного бэкенда Ollama (локальный Mac).
 *
 * Этот файл НЕ трогает существующий код Gemini/Cloud.ru. Ollama-бэкенд
 * использует собственный набор DTO, парсер, источник данных и репозиторий,
 * поэтому Android-клиент может одновременно поддерживать два бэкенда:
 *  - Gemini (облачный, [com.kmp.imagegeneratorapp.feature.imagegeneration.data.remote.api.ImageGenerationApi]);
 *  - Ollama (локальный Mac, [OllamaImageGenerationDataSource]).
 */
object OllamaConfig {

    /**
     * Базовый URL OpenAI-совместимого API Ollama.
     *
     * Локальный Mac: `http://localhost:11434/v1`.
     *
     * Важно для Android: `localhost` на устройстве/эмуляторе — это сам Android,
     * а не Mac. Используйте:
     *  - Android-эмулятор: `http://10.0.2.2:11434/v1` (алиас хоста);
     *  - физическое устройство в той же сети: `http://<IP-Mac>:11434/v1`
     *    (Mac должен слушать сеть: `OLLAMA_HOST=0.0.0.0 ollama serve`,
     *    либо в приложении Ollama включить доступ по сети).
     */
    const val DEFAULT_BASE_URL: String = "http://localhost:11434/v1"

    /** Модель генерации изображений Ollama. `x/...` — экспериментальные image-модели. */
    const val DEFAULT_MODEL: String = "x/flux2-klein"

    /** Путь OpenAI-совместимого эндпоинта генерации изображений. */
    const val IMAGES_GENERATIONS_PATH: String = "images/generations"

    /** `response_format`: запрашиваем сырой base64 вместо URL. */
    const val RESPONSE_FORMAT_B64_JSON: String = "b64_json"

    /** MIME-тип по умолчанию (FLUX.2 Klein отдаёт PNG). */
    const val DEFAULT_MIME_TYPE: String = "image/png"

    /** Ollama локально игнорирует API-ключ; для Ollama Cloud передайте Bearer-ключ. */
    val DEFAULT_API_KEY: String? = null
}

/** Толерантный [Json] для парсинга ответов Ollama (неизвестные поля игнорируются). */
val OllamaJson: Json = Json {
    ignoreUnknownKeys = true
    isLenient = true
    coerceInputValues = true
    explicitNulls = false
    encodeDefaults = true
}
