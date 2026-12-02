package com.kmp.imagegeneratorapp.feature.imagegeneration.data.mlxserver

import com.kmp.imagegeneratorapp.feature.imagegeneration.data.mlxserver.dto.MlxServerImageGenerationRequestDto
import com.kmp.imagegeneratorapp.feature.imagegeneration.data.mlxserver.dto.MlxServerImageGenerationResponseDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

/** Отдельный Ktor [HttpClient] для mlx-server (не клиент Gemini и не клиент Ollama). */
fun createMlxServerHttpClient(json: Json = MlxServerJson): HttpClient = HttpClient {
    expectSuccess = false
    install(HttpTimeout) {
        // Увеличьте общее время ожидания, до 5 минут (300 000 мс)
        requestTimeoutMillis = 300_000
        // Увеличьте время ожидания между пакетами, до 2 минут
        socketTimeoutMillis = 120_000
    }
    install(ContentNegotiation) { json(json) }
    install(Logging) {
        logger = object : Logger {
            override fun log(message: String) {
                println("[Ktor/mlx-server] ${message.take(300)}")
            }
        }
        level = LogLevel.INFO
        sanitizeHeader { header -> header.equals(HttpHeaders.Authorization, ignoreCase = true) }
    }
}

/**
 * Источник данных (data source) **mlx-server**.
 *
 * Эндпоинт: `POST {baseUrl}/v1/images/generations`, по умолчанию `http://127.0.0.1:8000/v1`.
 * baseUrl можно переопределить из Settings (`mlxServerBaseUrl`) через [baseUrlProvider]; читается на момент запроса.
 * Тело: только `model` + `prompt`. Ответ `{"created":...,"data":[{"b64_json":"..."}]}`.
 *
 * Ничего из Gemini/Ollama не переиспользует и не модифицирует.
 *
 * @throws MlxServerImageGenerationException при HTTP-ошибке или ошибке в теле ответа.
 */
class MlxServerImageGenerationDataSource(
    private val client: HttpClient,
    private val baseUrl: String = MlxServerConfig.DEFAULT_BASE_URL,
    private val model: String = MlxServerConfig.DEFAULT_MODEL,
    /**
     * Динамический источник baseUrl (например, настройка `mlxServerBaseUrl` из Settings),
     * читается **на момент запроса**. Непустое значение имеет приоритет над [baseUrl].
     */
    private val baseUrlProvider: (() -> String?)? = null,
) {

    private val imagesUrl: String
        get() {
            val effectiveBaseUrl = baseUrlProvider?.invoke()?.takeIf { it.isNotBlank() }?.trim() ?: baseUrl.trim()
            return "${effectiveBaseUrl.trimEnd('/')}/${MlxServerConfig.IMAGES_GENERATIONS_PATH}"
        }

    /** `POST /v1/images/generations`. */
    suspend fun generateImage(request: MlxServerImageGenerationRequestDto): MlxServerImageGenerationResponseDto {
        val effective = if (request.model.isBlank()) request.copy(model = model) else request

        // Сериализуем тело сами, чтобы не зависеть от плагина ContentNegotiation.
        val requestBody = MlxServerJson.encodeToString(MlxServerImageGenerationRequestDto.serializer(), effective)

        val response = client.post(imagesUrl) {
            contentType(ContentType.Application.Json)
            setBody(requestBody)
        }

        if (!response.status.isSuccess()) {
            val errorBody = response.bodyAsText()
            val message = MlxServerImageGenerationParser.errorMessageFromBody(errorBody)
                ?: errorBody.take(500).ifBlank { "HTTP ${response.status.value}" }
            throw MlxServerImageGenerationException(response.status.value, "mlx-server error ${response.status.value}: $message")
        }

        val raw = response.bodyAsText()
        val parsed = try {
            MlxServerImageGenerationParser.parse(raw)
        } catch (e: Exception) {
            throw MlxServerImageGenerationException(
                response.status.value,
                "mlx-server: не удалось разобрать ответ /v1/images/generations: ${e.message}. Body: ${raw.take(500)}",
            )
        }

        MlxServerImageGenerationParser.errorMessage(parsed)?.let { message ->
            throw MlxServerImageGenerationException(response.status.value, "mlx-server error: $message")
        }

        return parsed
    }

    /** Скачать изображение по http(s)-ссылке, если сервер отдал `url`, а не base64. */
    suspend fun downloadImage(url: String): ByteArray {
        val response = client.get(url)
        if (!response.status.isSuccess()) {
            throw MlxServerImageGenerationException(response.status.value, "Failed to download image: $url")
        }
        return response.body()
    }
}

class MlxServerImageGenerationException(val statusCode: Int, override val message: String) : Exception(message)
