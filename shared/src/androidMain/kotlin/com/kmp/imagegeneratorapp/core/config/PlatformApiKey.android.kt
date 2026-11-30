package com.kmp.imagegeneratorapp.core.config

/** Android: ключ можно передать через переменную окружения CLOUD_RU_API_KEY. */
actual fun platformCloudRuApiKey(): String? =
    System.getenv("CLOUD_RU_API_KEY")?.takeIf { it.isNotBlank() }
