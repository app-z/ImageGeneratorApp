package com.kmp.imagegeneratorapp.core.config

/**
 * Конфигурация приложения.
 *
 * Генерация изображений идёт через сервис Cloud.ru (Foundation Models),
 * модель [IMAGE_MODEL], API совместим с OpenAI (`/v1/chat/completions`).
 */
object AppConfig {
    /** Базовый URL Foundation Models API Cloud.ru. */
    const val CLOUD_RU_BASE_URL: String = "https://foundation-models.api.cloud.ru/v1"

    /** Модель генерации изображений. */
    const val IMAGE_MODEL: String = "google/gemini-3.1-flash-lite-image"

    /**
     * API-ключ Cloud.ru (Key Secret сервисного аккаунта).
     *
     * Приоритет (см. [com.kmp.imagegeneratorapp.core.di.appModule]):
     * 1. переменная окружения `CLOUD_RU_API_KEY`;
     * 2. это значение.
     *
     * Ключ НЕ должен коммититься в VCS. Для локальной разработки удобнее
     * переменная окружения или вписывание значения в свой форк.
     */
    const val CLOUD_RU_API_KEY: String = ""

    /** Имя приложения из макета. */
    const val APP_NAME: String = "GeniPic"
}

/** Получить ключ API с текущей платформы (переменная окружения и т.п.). */
expect fun platformCloudRuApiKey(): String?
