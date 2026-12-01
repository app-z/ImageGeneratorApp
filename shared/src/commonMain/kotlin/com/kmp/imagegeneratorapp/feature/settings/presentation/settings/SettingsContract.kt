package com.kmp.imagegeneratorapp.feature.settings.presentation.settings

import com.kmp.imagegeneratorapp.core.config.AppConfig

/** Контракт экрана "Settings". */
object SettingsContract {

    data class SettingsUiState(
        /** API-ключ Cloud.ru. */
        val cloudRuApiKey: String = "",
        /** Название модели генерации изображений (IMAGE_MODEL). */
        val imageModel: String = AppConfig.IMAGE_MODEL,
        val error: String? = null,
    )

    sealed interface SettingsEvent {
        data class CloudRuApiKeyChanged(val value: String) : SettingsEvent
        data class ImageModelChanged(val value: String) : SettingsEvent
        data object BackClicked : SettingsEvent
    }

    sealed interface SettingsEffect {
        data object NavigateBack : SettingsEffect
    }
}
