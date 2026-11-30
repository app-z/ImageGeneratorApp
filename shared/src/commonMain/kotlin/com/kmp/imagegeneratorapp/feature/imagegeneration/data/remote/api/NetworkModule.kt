package com.kmp.imagegeneratorapp.feature.imagegeneration.data.remote.api

import io.ktor.client.HttpClient
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

/** Ktor HttpClient для commonMain; движок выбирается по платформе (okhttp/darwin). */
fun createCloudRuHttpClient(json: Json = DefaultJson): HttpClient = HttpClient {
    expectSuccess = false
    install(ContentNegotiation) { json(json) }
    install(Logging) {
        logger = object : Logger {
            override fun log(message: String) {
                // Не логируем заголовки/ключи. Только краткие сообщения.
                println("[Ktor] ${message.take(300)}")
            }
        }
        level = LogLevel.INFO
        sanitizeHeader { header -> header.equals("Authorization", ignoreCase = true) }
    }
}

val DefaultJson = Json {
    ignoreUnknownKeys = true
    isLenient = true
    coerceInputValues = true
    explicitNulls = false
    encodeDefaults = true
}
