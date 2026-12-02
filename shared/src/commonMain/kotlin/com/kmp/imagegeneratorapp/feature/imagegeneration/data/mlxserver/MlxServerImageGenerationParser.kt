package com.kmp.imagegeneratorapp.feature.imagegeneration.data.mlxserver

import com.kmp.imagegeneratorapp.feature.imagegeneration.data.mlxserver.dto.MlxServerImage
import com.kmp.imagegeneratorapp.feature.imagegeneration.data.mlxserver.dto.MlxServerImageGenerationResponseDto
import com.kmp.imagegeneratorapp.feature.imagegeneration.data.mlxserver.dto.MlxServerImageReferenceKind
import com.kmp.imagegeneratorapp.feature.imagegeneration.data.mlxserver.dto.toDomain
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull

/**
 * Простой толерантный парсер ответа mlx-server `POST /v1/images/generations`.
 *
 * Отдельный от Gemini и от Ollama-парсера; существующий код не изменяется.
 *
 * Основной формат:
 * ```json
 * { "created": 149761, "data": [ { "b64_json": "iVBORw0KGgo..." } ] }
 * ```
 */
object MlxServerImageGenerationParser {

    fun parse(json: String, jsonDecoder: Json = MlxServerJson): MlxServerImageGenerationResponseDto =
        jsonDecoder.decodeFromString(MlxServerImageGenerationResponseDto.serializer(), json)

    fun extractImages(
        response: MlxServerImageGenerationResponseDto,
        defaultMimeType: String? = MlxServerConfig.DEFAULT_MIME_TYPE,
    ): List<MlxServerImage> {
        val result = mutableListOf<MlxServerImage>()
        for (item in response.data) item.toDomain(defaultMimeType)?.let { result += it }
        if (result.isEmpty()) {
            for (raw in response.images) {
                val t = raw.trim()
                if (t.isEmpty()) continue
                val kind = if (t.startsWith("data:", ignoreCase = true)) MlxServerImageReferenceKind.DATA_URI
                else MlxServerImageReferenceKind.BASE64
                result += MlxServerImage(t, defaultMimeType, kind)
            }
        }
        return result
    }

    fun firstImage(response: MlxServerImageGenerationResponseDto): MlxServerImage? = extractImages(response).firstOrNull()

    fun errorMessage(response: MlxServerImageGenerationResponseDto): String? =
        errorMessage(response.error) ?: errorMessage(response.detail)

    fun errorMessage(error: JsonElement?): String? = when (error) {
        null -> null
        is JsonPrimitive -> error.contentOrNull?.takeIf { it.isNotBlank() }
        is JsonObject -> (error["message"] as? JsonPrimitive)?.contentOrNull?.takeIf { it.isNotBlank() }
            ?: (error["detail"] as? JsonPrimitive)?.contentOrNull?.takeIf { it.isNotBlank() }
            ?: (error["error"] as? JsonPrimitive)?.contentOrNull?.takeIf { it.isNotBlank() }
            ?: error.toString()
        else -> error.toString()
    }

    fun errorMessageFromBody(body: String, jsonDecoder: Json = MlxServerJson): String? {
        val trimmed = body.trim()
        if (trimmed.isEmpty()) return null
        return try {
            when (val element = jsonDecoder.parseToJsonElement(trimmed)) {
                is JsonObject -> errorMessage(element["error"])
                    ?: errorMessage(element["detail"])
                    ?: errorMessage(element["message"])
                    ?: errorMessage(element)
                is JsonPrimitive -> element.contentOrNull?.takeIf { it.isNotBlank() }
                else -> trimmed.take(500)
            }
        } catch (_: Exception) {
            trimmed.take(500)
        }
    }
}
