package com.kmp.imagegeneratorapp.feature.settings.domain.repository

import com.kmp.imagegeneratorapp.feature.imagegeneration.domain.model.ImageSource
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

    /** Выбранный источник генерации изображений (gemini / ollama / mlx). */
    val imageSource: StateFlow<ImageSource>

    /** Задать источник генерации изображений. */
    fun setImageSource(value: ImageSource)

    /**
     * Базовый URL OpenAI-совместимого API mlx-server
     * ([com.kmp.imagegeneratorapp.feature.imagegeneration.data.mlxserver.MlxServerImageGenerationDataSource]).
     * По умолчанию [com.kmp.imagegeneratorapp.feature.imagegeneration.data.mlxserver.MlxServerConfig.DEFAULT_BASE_URL].
     */
    val mlxServerBaseUrl: StateFlow<String>

    /** Задать базовый URL mlx-server. */
    fun setMlxServerBaseUrl(value: String)
}
