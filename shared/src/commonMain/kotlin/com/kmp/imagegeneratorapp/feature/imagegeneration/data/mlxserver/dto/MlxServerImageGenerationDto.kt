package com.kmp.imagegeneratorapp.feature.imagegeneration.data.mlxserver.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

// ---------- Request ----------

/**
 * Тело запроса `POST /v1/images/generations` для mlx-server.
 *
 * Отдельный минимальный набор DTO; НЕ переиспользует Gemini-DTO или Ollama-DTO.
 * Серверу нужны только `model` + `prompt` (см. пример в [com.kmp.imagegeneratorapp.feature.imagegeneration.data.mlxserver.MlxServerConfig]).
 */
@Serializable
data class MlxServerImageGenerationRequestDto(
    val model: String = "AbstractFramework/z-image-turbo-4bit",
    val prompt: String = "",
)

// ---------- Response (толерантный парсинг: все поля необязательны) ----------

/**
 * Ответ `POST /v1/images/generations`.
 *
 * Проверенный формат mlx-server:
 * `{ "created": <int>, "data": [ { "b64_json": "iVBORw0KGgo..." } ] }`.
 *
 * Толерантность: неизвестные поля игнорируются; `data[].url`, запасные `data`/`image`;
 * `error` как объект (FastAPI/OpenAI `{"error":{"message":...}}` / `{"detail":...}`) или строка;
 * верхнеуровневый `images` как запасной вариант base64.
 */
@Serializable
data class MlxServerImageGenerationResponseDto(
    /** Время создания (как отдаёт mlx-server). */
    val created: Long? = null,
    /** Сгенерированные изображения. */
    val data: List<MlxServerImageDataDto> = emptyList(),
    /** Ошибка API: объект или строка. */
    val error: JsonElement? = null,
    /** FastAPI-стиль ошибки (`{"detail":"..."}`). */
    val detail: JsonElement? = null,
    /** Запасной вариант: массив base64. */
    val images: List<String> = emptyList(),
)

/** Одно изображение в `data[]`. */
@Serializable
data class MlxServerImageDataDto(
    /** Сырой base64 PNG (без `data:`-префикса). */
    @SerialName("b64_json") val b64Json: String? = null,
    /** http(s)-ссылка или data-URI, если сервер отдаёт ссылку. */
    val url: String? = null,
    /** MIME-тип, если сообщается. */
    @SerialName("mime_type") val mimeType: String? = null,
    /** Запасной base64/ссылка в поле `data`. */
    val data: String? = null,
    /** Запасной base64/ссылка в поле `image`. */
    val image: String? = null,
    /** Уточнённый промпт, если есть. */
    @SerialName("revised_prompt") val revisedPrompt: String? = null,
)

// ---------- Domain-представление data-слоя ----------

enum class MlxServerImageReferenceKind { BASE64, DATA_URI, URL }

data class MlxServerImage(
    val reference: String,
    val mimeType: String? = null,
    val kind: MlxServerImageReferenceKind,
)

/** Маппер DTO -> data-представление. */
fun MlxServerImageDataDto.toDomain(defaultMimeType: String? = null): MlxServerImage? {
    b64Json?.trim()?.takeIf { it.isNotEmpty() }?.let {
        return MlxServerImage(it, mimeType ?: defaultMimeType, MlxServerImageReferenceKind.BASE64)
    }
    data?.trim()?.takeIf { it.isNotEmpty() }?.let { d ->
        val kind = when {
            d.startsWith("data:", ignoreCase = true) -> MlxServerImageReferenceKind.DATA_URI
            d.startsWith("http://", ignoreCase = true) || d.startsWith("https://", ignoreCase = true) -> MlxServerImageReferenceKind.URL
            else -> MlxServerImageReferenceKind.BASE64
        }
        return MlxServerImage(d, mimeType ?: defaultMimeType, kind)
    }
    url?.trim()?.takeIf { it.isNotEmpty() }?.let { u ->
        val kind = when {
            u.startsWith("data:", ignoreCase = true) -> MlxServerImageReferenceKind.DATA_URI
            u.startsWith("http://", ignoreCase = true) || u.startsWith("https://", ignoreCase = true) -> MlxServerImageReferenceKind.URL
            else -> MlxServerImageReferenceKind.BASE64
        }
        return MlxServerImage(u, mimeType ?: defaultMimeType, kind)
    }
    image?.trim()?.takeIf { it.isNotEmpty() }?.let { img ->
        val kind = when {
            img.startsWith("data:", ignoreCase = true) -> MlxServerImageReferenceKind.DATA_URI
            img.startsWith("http://", ignoreCase = true) || img.startsWith("https://", ignoreCase = true) -> MlxServerImageReferenceKind.URL
            else -> MlxServerImageReferenceKind.BASE64
        }
        return MlxServerImage(img, mimeType ?: defaultMimeType, kind)
    }
    return null
}
