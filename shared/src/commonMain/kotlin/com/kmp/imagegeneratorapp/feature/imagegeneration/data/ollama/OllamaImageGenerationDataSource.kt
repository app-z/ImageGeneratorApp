package com.kmp.imagegeneratorapp.feature.imagegeneration.data.ollama

import com.kmp.imagegeneratorapp.feature.imagegeneration.data.ollama.dto.OllamaImageGenerationRequestDto
import com.kmp.imagegeneratorapp.feature.imagegeneration.data.ollama.dto.OllamaImageGenerationResponseDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

/**
 * Создать отдельный Ktor [HttpClient] для Ollama (commonMain; движок по платформе okhttp/darwin).
 * НЕ переиспользует клиент Gemini/Cloud.ru; ключи API передаются в [OllamaImageGenerationDataSource].
 */
fun createOllamaHttpClient(json: Json = OllamaJson): HttpClient = HttpClient {
    expectSuccess = false
    install(ContentNegotiation) { json(json) }
    install(Logging) {
        logger = object : Logger {
            override fun log(message: String) {
                // Не логируем заголовки/ключи. Только краткие сообщения.
                println("[Ktor/Ollama] ${message.take(300)}")
            }
        }
        level = LogLevel.INFO
        sanitizeHeader { header -> header.equals(HttpHeaders.Authorization, ignoreCase = true) }
    }
}

/**
 * Источник данных (data source) генерации изображений Ollama.
 *
 * Эндпоинт: `POST {baseUrl}/v1/images/generations` (OpenAI-совместимый Images API).
 *
 * На локальном Mac: `baseUrl = "http://localhost:11434/v1"` (или `http://<IP-Mac>:11434/v1`
 * для Android-устройства; эмулятор — `http://10.0.2.2:11434/v1`; см. [OllamaConfig]).
 * Ollama локально игнорирует API-ключ; [apiKey] нужен только для Ollama Cloud.
 *
 * Существующий код Gemini не изменяется; этот класс полностью изолирован.
 *
 * @throws OllamaImageGenerationException при HTTP-ошибке или ошибке в теле ответа.
 */
class OllamaImageGenerationDataSource(
    private val client: HttpClient,
    private val baseUrl: String = OllamaConfig.DEFAULT_BASE_URL,
    private val model: String = OllamaConfig.DEFAULT_MODEL,
    private val apiKey: String? = OllamaConfig.DEFAULT_API_KEY,
) {

    private val imagesUrl: String
        get() = "${baseUrl.trimEnd('/')}/${OllamaConfig.IMAGES_GENERATIONS_PATH}"

    /**
     * `POST /v1/images/generations`.
     *
     * @param request тело запроса; если `request.model` пустое, подставляется [model].
     */
    suspend fun generateImage(request: OllamaImageGenerationRequestDto): OllamaImageGenerationResponseDto {
        val effectiveRequest = if (request.model.isBlank()) request.copy(model = model) else request

        // Сериализуем тело сами, чтобы не зависеть от плагина ContentNegotiation.
        val requestBody = OllamaJson.encodeToString(OllamaImageGenerationRequestDto.serializer(), effectiveRequest)

        val response = client.post(imagesUrl) {
            contentType(ContentType.Application.Json)
            applyAuth()
            setBody(requestBody)
        }

        if (!response.status.isSuccess()) {
            val errorBody = response.bodyAsText()
            val message = OllamaImageGenerationParser.errorMessageFromBody(errorBody)
                ?: errorBody.take(500).ifBlank { "HTTP ${response.status.value}" }
            throw OllamaImageGenerationException(
                statusCode = response.status.value,
                message = "Ollama error ${response.status.value}: $message",
            )
        }

        // Читаем сырой текст и парсим толерантно (не зависим от ContentNegotiation).
        val raw = response.bodyAsText()
        val parsed = try {
            OllamaImageGenerationParser.parse(raw)
        } catch (e: Exception) {
            throw OllamaImageGenerationException(
                statusCode = response.status.value,
                message = "Ollama: не удалось разобрать ответ /v1/images/generations: ${e.message}. Body: ${raw.take(500)}",
            )
        }

        // Ошибка может прийти с HTTP 200 в поле `error`.
        OllamaImageGenerationParser.errorMessage(parsed)?.let { message ->
            throw OllamaImageGenerationException(
                statusCode = response.status.value,
                message = "Ollama error: $message",
            )
        }

        return parsed
    }

    /** Скачать изображение по http(s)-ссылке (если `response_format="url"`, а не base64). */
    suspend fun downloadImage(url: String): ByteArray {
        val response = client.get(url) { applyAuth() }
        if (!response.status.isSuccess()) {
            throw OllamaImageGenerationException(response.status.value, "Failed to download image: $url")
        }
        return response.body()
    }

    private fun HttpRequestBuilder.applyAuth() {
        if (!apiKey.isNullOrBlank()) header(HttpHeaders.Authorization, "Bearer $apiKey")
    }
}

/** Ошибка сетевого слоя Ollama. */
class OllamaImageGenerationException(val statusCode: Int, override val message: String) : Exception(message)
