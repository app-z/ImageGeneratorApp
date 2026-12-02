package com.kmp.imagegeneratorapp.feature.settings.presentation.settings

import com.kmp.imagegeneratorapp.core.config.AppConfig
import com.kmp.imagegeneratorapp.feature.imagegeneration.data.mlxserver.MlxServerConfig
import com.kmp.imagegeneratorapp.feature.imagegeneration.domain.model.ImageSource

/** Контракт экрана "Settings". */
object SettingsContract {

    data class SettingsUiState(
        /** API-ключ Cloud.ru. */
        val cloudRuApiKey: String = "",
        /** Название модели генерации изображений (IMAGE_MODEL). */
        val imageModel: String = AppConfig.IMAGE_MODEL,
        /** Выбранный источник генерации (gemini / ollama / mlx). */
        val imageSource: ImageSource = ImageSource.DEFAULT,
        /** Базовый URL mlx-server (показывается только при выборе mlx). */
        val mlxServerBaseUrl: String = MlxServerConfig.DEFAULT_BASE_URL,
        val error: String? = null,
    )

    sealed interface SettingsEvent {
        data class CloudRuApiKeyChanged(val value: String) : SettingsEvent
        data class ImageModelChanged(val value: String) : SettingsEvent
        data class ImageSourceChanged(val value: ImageSource) : SettingsEvent
        data class MlxServerBaseUrlChanged(val value: String) : SettingsEvent
        data object BackClicked : SettingsEvent
    }

    sealed interface SettingsEffect {
        data object NavigateBack : SettingsEffect
    }
}
