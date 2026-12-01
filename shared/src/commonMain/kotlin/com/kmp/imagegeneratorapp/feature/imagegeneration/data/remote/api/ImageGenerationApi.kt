package com.kmp.imagegeneratorapp.feature.imagegeneration.data.remote.api

import com.kmp.imagegeneratorapp.core.config.ApiKeyProvider
import com.kmp.imagegeneratorapp.core.config.AppConfig
import com.kmp.imagegeneratorapp.feature.imagegeneration.data.remote.dto.ChatCompletionRequestDto
import com.kmp.imagegeneratorapp.feature.imagegeneration.data.remote.dto.ChatCompletionResponseDto
import com.kmp.imagegeneratorapp.feature.imagegeneration.data.remote.dto.ChatMessageDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import io.ktor.http.isSuccess

/** Сетевой клиент генерации изображений Cloud.ru (OpenAI-совместимый API). */
class ImageGenerationApi(
    private val client: HttpClient,
    private val apiKeyProvider: ApiKeyProvider,
    private val baseUrl: String = AppConfig.CLOUD_RU_BASE_URL,
    private val model: String = AppConfig.IMAGE_MODEL,
    /** Текущее имя модели; по умолчанию фиксированное [model], в приложении — значение из настроек. */
    private val modelProvider: () -> String = { model },
) {
    /** POST /chat/completions. @throws ImageGenerationApiException */
    suspend fun generateImage(fullPrompt: String): ChatCompletionResponseDto {

        val response = client.post("$baseUrl/chat/completions") {
            contentType(ContentType.Application.Json)
            header(HttpHeaders.Authorization, "Bearer ${apiKeyProvider.cloudRuApiKey}")
            setBody(
                ChatCompletionRequestDto(
                    model = modelProvider(),
                    messages = listOf(ChatMessageDto(role = "user", content = fullPrompt)),
                )
            )
        }
        if (!response.status.isSuccess()) {
            val errorBody = response.bodyAsText()
            throw ImageGenerationApiException(
                statusCode = response.status.value,
                message = "Cloud.ru error ${response.status.value}: ${errorBody.take(500)}",
            )
        }
        return response.body()
    }

    /** Скачать изображение по http(s)-ссылке (если модель вернула URL, а не base64). */
    suspend fun downloadImage(url: String): ByteArray {
        val response = client.get(url)
        if (!response.status.isSuccess()) {
            throw ImageGenerationApiException(response.status.value, "Failed to download image: $url")
        }
        return response.body()
    }
}

class ImageGenerationApiException(val statusCode: Int, override val message: String) : Exception(message)
