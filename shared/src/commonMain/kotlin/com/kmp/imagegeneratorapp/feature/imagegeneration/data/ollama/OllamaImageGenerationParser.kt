package com.kmp.imagegeneratorapp.feature.imagegeneration.data.ollama

import com.kmp.imagegeneratorapp.feature.imagegeneration.data.ollama.dto.OllamaImage
import com.kmp.imagegeneratorapp.feature.imagegeneration.data.ollama.dto.OllamaImageGenerationResponseDto
import com.kmp.imagegeneratorapp.feature.imagegeneration.data.ollama.dto.OllamaImageReferenceKind
import com.kmp.imagegeneratorapp.feature.imagegeneration.data.ollama.dto.toDomain
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull

/**
 * Простой толерантный парсер ответа Ollama `POST /v1/images/generations`.
 *
 * Отдельный от Gemini [com.kmp.imagegeneratorapp.feature.imagegeneration.data.remote.dto.ImageGenerationResponseParser];
 * существующий код Gemini не изменяется.
 *
 * Основной формат (OpenAI Images API):
 * ```json
 * { "created": 1713833628, "data": [ { "b64_json": "iVBORw0KGgo..." } ] }
 * ```
 *
 * Дополнительно понимает:
 *  - `data[].url` (data-URI или http(s)-ссылка);
 *  - `data[].data` / `data[].image` как запасной base64/ссылку;
 *  - верхнеуровневый `images: ["<base64>", ...]` (Ollama-нативный стиль);
 *  - `error` как объект `{"error":{"message":...}}` или строку `{"error":"..."}`.
 */
object OllamaImageGenerationParser {

    /** Декодировать сырую JSON-строку в DTO (толерантно к неизвестным полям). */
    fun parse(json: String, jsonDecoder: Json = OllamaJson): OllamaImageGenerationResponseDto =
        jsonDecoder.decodeFromString(OllamaImageGenerationResponseDto.serializer(), json)

    /** Извлечь все изображения из ответа. */
    fun extractImages(
        response: OllamaImageGenerationResponseDto,
        defaultMimeType: String? = OllamaConfig.DEFAULT_MIME_TYPE,
    ): List<OllamaImage> {
        val result = mutableListOf<OllamaImage>()

        // 1) стандартный `data[]`
        for (item in response.data) {
            item.toDomain(defaultMimeType = defaultMimeType)?.let { result += it }
        }

        // 2) запасной верхнеуровневый `images` (base64), если `data` пуст
        if (result.isEmpty()) {
            for (raw in response.images) {
                val trimmed = raw.trim()
                if (trimmed.isEmpty()) continue
                val kind = if (trimmed.startsWith("data:", ignoreCase = true)) {
                    OllamaImageReferenceKind.DATA_URI
                } else {
                    OllamaImageReferenceKind.BASE64
                }
                result += OllamaImage(reference = trimmed, mimeType = defaultMimeType, kind = kind)
            }
        }

        return result
    }

    /** Первое изображение или `null`. */
    fun firstImage(response: OllamaImageGenerationResponseDto): OllamaImage? = extractImages(response).firstOrNull()

    /** Сообщение об ошибке из ответа (поле `error` как объект или строка). */
    fun errorMessage(response: OllamaImageGenerationResponseDto): String? = errorMessage(response.error)

    /** Сообщение об ошибке из произвольного [JsonElement] `error`. */
    fun errorMessage(error: JsonElement?): String? = when (error) {
        null -> null
        is JsonPrimitive -> error.contentOrNull?.takeIf { it.isNotBlank() }
        is JsonObject -> (error["message"] as? JsonPrimitive)?.contentOrNull?.takeIf { it.isNotBlank() }
            ?: (error["error"] as? JsonPrimitive)?.contentOrNull?.takeIf { it.isNotBlank() }
            ?: error.toString()
        else -> error.toString()
    }

    /** Достать сообщение об ошибке из сырого (не обязательно валидного к нашей схеме) JSON-тела. */
    fun errorMessageFromBody(body: String, jsonDecoder: Json = OllamaJson): String? {
        val trimmed = body.trim()
        if (trimmed.isEmpty()) return null
        return try {
            val element = jsonDecoder.parseToJsonElement(trimmed)
            when (element) {
                is JsonObject -> errorMessage(element["error"]) ?: errorMessage(element)
                is JsonPrimitive -> element.contentOrNull?.takeIf { it.isNotBlank() }
                else -> trimmed.take(500)
            }
        } catch (_: Exception) {
            trimmed.take(500)
        }
    }
}
