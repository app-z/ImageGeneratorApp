package com.kmp.imagegeneratorapp.core.config

import platform.Foundation.NSProcessInfo

/** iOS: ключ можно передать через переменную окружения CLOUD_RU_API_KEY. */
actual fun platformCloudRuApiKey(): String? =
    NSProcessInfo.processInfo.environment["CLOUD_RU_API_KEY"] as String? ?: null
