package com.kmp.imagegeneratorapp.core.platform

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.russhwolf.settings.Settings
import com.russhwolf.settings.SharedPreferencesSettings

/**
 * Зашифрованное персистентное хранилище настроек для Android.
 *
 * `EncryptedSharedPreferences` (androidx.security.crypto): ключи и значения шифруются
 * (AES256-SIV / AES256-GCM), мастер-ключ хранится в Android Keystore.
 */
@Suppress("DEPRECATION") // androidx.security.crypto 1.1.0: EncryptedSharedPreferences помечен deprecated, но остаётся зашифрованным хранилищем.
fun createEncryptedSettings(appContext: Context, name: String): Settings {
    val masterKey = MasterKey.Builder(appContext)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()

    val preferences = EncryptedSharedPreferences.create(
        appContext,
        name,
        masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM,
    )

    return SharedPreferencesSettings(preferences)
}
