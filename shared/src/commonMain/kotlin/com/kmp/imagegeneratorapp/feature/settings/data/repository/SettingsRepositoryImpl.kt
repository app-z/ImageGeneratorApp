package com.kmp.imagegeneratorapp.feature.settings.data.repository

import com.kmp.imagegeneratorapp.core.config.ApiKeyProvider
import com.kmp.imagegeneratorapp.core.config.AppConfig
import com.kmp.imagegeneratorapp.feature.settings.domain.repository.SettingsRepository
import com.russhwolf.settings.Settings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Реализация [SettingsRepository], одновременно являющаяся [ApiKeyProvider].
 *
 * Значения читаются из зашифрованного персистентного хранилища [settings]
 * (Android `EncryptedSharedPreferences`, iOS Keychain; `MapSettings` как fallback),
 * изменения сохраняются на диск немедленно и применяются к последующим запросам.
 */
class SettingsRepositoryImpl(
    private val settings: Settings,
    initialCloudRuApiKey: String,
    initialImageModel: String = AppConfig.IMAGE_MODEL,
) : SettingsRepository, ApiKeyProvider {

    private val _cloudRuApiKey = MutableStateFlow(
        // Сохранённое пользователем значение имеет приоритет над начальным (env/local.properties).
        settings.getString(KEY_CLOUD_RU_API_KEY, initialCloudRuApiKey)
    )
    override val cloudRuApiKeyFlow: StateFlow<String> = _cloudRuApiKey.asStateFlow()

    private val _imageModel = MutableStateFlow(
        settings.getString(KEY_IMAGE_MODEL, initialImageModel)
    )
    override val imageModel: StateFlow<String> = _imageModel.asStateFlow()

    /** API-ключ Cloud.ru (см. [ApiKeyProvider]); читается на момент запроса. */
    override val cloudRuApiKey: String
        get() = _cloudRuApiKey.value

    override fun setCloudRuApiKey(value: String) {
        _cloudRuApiKey.value = value
        settings.putString(KEY_CLOUD_RU_API_KEY, value)
    }

    override fun setImageModel(value: String) {
        _imageModel.value = value
        settings.putString(KEY_IMAGE_MODEL, value)
    }

    private companion object {
        /** Ключ персистентного хранилища для cloudRuApiKey. */
        const val KEY_CLOUD_RU_API_KEY = "cloudRuApiKey"

        /** Ключ персистентного хранилища для IMAGE_MODEL. */
        const val KEY_IMAGE_MODEL = "IMAGE_MODEL"
    }
}
