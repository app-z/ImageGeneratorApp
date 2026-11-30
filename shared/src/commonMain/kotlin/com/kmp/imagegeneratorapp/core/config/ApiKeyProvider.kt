package com.kmp.imagegeneratorapp.core.config

import com.kmp.imagegeneratorapp.BuildKonfig

/** Изоляция получения API-ключа от сетевого слоя (см. skill kmp-ktor-network). */
interface ApiKeyProvider {
    val cloudRuApiKey: String
        get() = BuildKonfig.CLOUD_RU_API_KEY
    val hasKey: Boolean
        get() = cloudRuApiKey.isNotBlank()
}

class DefaultApiKeyProvider(override val cloudRuApiKey: String) : ApiKeyProvider
