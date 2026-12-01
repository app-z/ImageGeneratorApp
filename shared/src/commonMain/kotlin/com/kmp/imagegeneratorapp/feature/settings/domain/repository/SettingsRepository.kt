package com.kmp.imagegeneratorapp.feature.settings.domain.repository

import kotlinx.coroutines.flow.StateFlow

/**
 * Настройки приложения, задаваемые пользователем на экране Settings.
 *
 * Значения хранятся в общем singleton-хранилище и применяются к генерации
 * изображений немедленно (см. `ApiKeyProvider` и `ImageGenerationApi`).
 */
interface SettingsRepository {

    /** API-ключ Cloud.ru ([com.kmp.imagegeneratorapp.core.config.ApiKeyProvider.cloudRuApiKey]). */
    val cloudRuApiKeyFlow: StateFlow<String>

    /** Название модели генерации изображений ([com.kmp.imagegeneratorapp.core.config.AppConfig.IMAGE_MODEL]). */
    val imageModel: StateFlow<String>

    /** Задать API-ключ Cloud.ru. */
    fun setCloudRuApiKey(value: String)

    /** Задать название модели IMAGE_MODEL. */
    fun setImageModel(value: String)
}
