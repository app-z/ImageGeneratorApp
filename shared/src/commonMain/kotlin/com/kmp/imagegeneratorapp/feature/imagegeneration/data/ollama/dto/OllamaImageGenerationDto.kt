package com.kmp.imagegeneratorapp.feature.imagegeneration.data.ollama.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

// ---------- Request ----------

/**
 * Тело запроса `POST /v1/images/generations` (OpenAI-совместимый Images API).
 *
 * Отдельный набор DTO для Ollama; НЕ переиспользует Gemini-DTO
 * [com.kmp.imagegeneratorapp.feature.imagegeneration.data.remote.dto.ChatCompletionRequestDto].
 * Все поля имеют значения по умолчанию, чтобы изменение контракта API не ломало сериализацию.
 *
 * @param model имя модели, для FLUX.2 Klein — `x/flux2-klein`.
 * @param prompt текстовый промпт.
 * @param n количество изображений (Ollama обычно отдаёт 1).
 * @param size размер `"WxH"`, например `"1024x1024"`; `null` — не передавать (модель выберет сама).
 * @param responseFormat `b64_json` (сырой base64) или `url`.
 */
@Serializable
data class OllamaImageGenerationRequestDto(
    val model: String = "x/flux2-klein",
    val prompt: String = "",
    val n: Int = 1,
    val size: String? = null,
    @SerialName("response_format") val responseFormat: String = "b64_json",
    val user: String? = null,
)

// ---------- Response (толерантный парсинг: все поля необязательны) ----------

/**
 * Ответ `POST /v1/images/generations`.
 *
 * Поддерживает OpenAI Images API:
 * `{ "created": <unix>, "data": [ { "b64_json": "...", "url": "...", "revised_prompt": "..." } ] }`.
 *
 * Толерантность:
 *  - неизвестные поля игнорируются ([com.kmp.imagegeneratorapp.feature.imagegeneration.data.ollama.OllamaJson]);
 *  - `error` может быть объектом (OpenAI-стиль `{"error":{"message":...}}`)
 *    или строкой (Ollama-нативный стиль `{"error":"..."}`);
 *  - дополнительно читается верхнеуровневый `images` (массив base64) как запасной вариант.
 */
@Serializable
data class OllamaImageGenerationResponseDto(
    /** Unix-время создания (секунды). */
    val created: Long? = null,
    /** Сгенерированные изображения. */
    val data: List<OllamaImageDataDto> = emptyList(),
    /** Ошибка API: объект или строка. */
    val error: JsonElement? = null,
    /** Ollama-нативный запасной вариант: список base64-изображений. */
    val images: List<String> = emptyList(),
)

/** Одно изображение в `data[]`. */
@Serializable
data class OllamaImageDataDto(
    /** Сырой base64 (без `data:`-префикса), когда `response_format="b64_json"`. */
    @SerialName("b64_json") val b64Json: String? = null,
    /** http(s)-ссылка или data-URI на изображение, когда `response_format="url"`. */
    val url: String? = null,
    /** Уточнённый промпт, если модель его вернула. */
    @SerialName("revised_prompt") val revisedPrompt: String? = null,
    /** MIME-тип, если сервер его сообщает. */
    @SerialName("mime_type") val mimeType: String? = null,
    /** Толерантный запасной вариант: base64 в поле `data`. */
    val data: String? = null,
    /** Толерантный запасной вариант: base64/ссылка в поле `image`. */
    val image: String? = null,
)

/** OpenAI-стиль объекта ошибки. */
@Serializable
data class OllamaApiErrorDto(
    val message: String? = null,
    val type: String? = null,
    val param: String? = null,
    val code: JsonElement? = null,
)

// ---------- Domain-представление data-слоя ----------

/** Тип ссылки на изображение. */
enum class OllamaImageReferenceKind {
    /** Сырая base64-строка. */
    BASE64,

    /** data-URI `data:image/png;base64,...`. */
    DATA_URI,

    /** http(s)-ссылка. */
    URL,
}

/**
 * Извлечённое изображение (data-слой). Не пересекается с Gemini-типами.
 * @param reference сырая base64, data-URI или http(s)-URL.
 * @param mimeType MIME-тип, если известен.
 * @param kind тип ссылки [reference].
 */
data class OllamaImage(
    val reference: String,
    val mimeType: String? = null,
    val kind: OllamaImageReferenceKind,
)

/** Маппер DTO -> data-представление (см. skill kmp-ktor-network). */
fun OllamaImageDataDto.toDomain(defaultMimeType: String? = null): OllamaImage? {
    // 1) b64_json
    b64Json?.trim()?.takeIf { it.isNotEmpty() }?.let { b64 ->
        return OllamaImage(reference = b64, mimeType = mimeType ?: defaultMimeType, kind = OllamaImageReferenceKind.BASE64)
    }
    // 2) data (запасной base64)
    data?.trim()?.takeIf { it.isNotEmpty() }?.let { d ->
        return if (d.startsWith("data:", ignoreCase = true)) {
            OllamaImage(reference = d, mimeType = mimeType ?: defaultMimeType, kind = OllamaImageReferenceKind.DATA_URI)
        } else {
            OllamaImage(reference = d, mimeType = mimeType ?: defaultMimeType, kind = OllamaImageReferenceKind.BASE64)
        }
    }
    // 3) url (data-URI или http(s))
    url?.trim()?.takeIf { it.isNotEmpty() }?.let { u ->
        val kind = when {
            u.startsWith("data:", ignoreCase = true) -> OllamaImageReferenceKind.DATA_URI
            u.startsWith("http://", ignoreCase = true) || u.startsWith("https://", ignoreCase = true) -> OllamaImageReferenceKind.URL
            else -> OllamaImageReferenceKind.BASE64
        }
        return OllamaImage(reference = u, mimeType = mimeType ?: defaultMimeType, kind = kind)
    }
    // 4) image (запасной вариант)
    image?.trim()?.takeIf { it.isNotEmpty() }?.let { img ->
        val kind = when {
            img.startsWith("data:", ignoreCase = true) -> OllamaImageReferenceKind.DATA_URI
            img.startsWith("http://", ignoreCase = true) || img.startsWith("https://", ignoreCase = true) -> OllamaImageReferenceKind.URL
            else -> OllamaImageReferenceKind.BASE64
        }
        return OllamaImage(reference = img, mimeType = mimeType ?: defaultMimeType, kind = kind)
    }
    return null
}
