package com.kmp.imagegeneratorapp.feature.imagegeneration.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

// ---------- Request ----------

@Serializable
data class ChatCompletionRequestDto(
    val model: String = "",
    val messages: List<ChatMessageDto> = emptyList(),
)

@Serializable
data class ChatMessageDto(
    val role: String = "user",
    val content: String = "",
)

// ---------- Response (толерантный парсинг: все поля необязательны) ----------

@Serializable
data class ChatCompletionResponseDto(
    val id: String? = null,
    val model: String? = null,
    val choices: List<ChatCompletionChoiceDto> = emptyList(),
    val error: ApiErrorDto? = null,
)

@Serializable
data class ChatCompletionChoiceDto(
    val index: Int? = null,
    val message: ChatCompletionResponseMessageDto? = null,
    @SerialName("finish_reason") val finishReason: String? = null,
)

@Serializable
data class ChatCompletionResponseMessageDto(
    val role: String? = null,
    /** OpenAI: строка; мультимодальные модели: массив частей или null. */
    val content: JsonElement? = null,
    val refusal: String? = null,
    /** OpenRouter/Gemini-стиль: сгенерированные изображения. */
    val images: List<OutputImageDto> = emptyList(),
)

@Serializable
data class OutputImageDto(
    val type: String? = null,
    @SerialName("image_url") val imageUrl: ImageUrlDto? = null,
    val url: String? = null,
    @SerialName("b64_json") val b64Json: String? = null,
    @SerialName("mime_type") val mimeType: String? = null,
)

@Serializable
data class ImageUrlDto(
    val url: String? = null,
    @SerialName("mime_type") val mimeType: String? = null,
    val detail: String? = null,
)

@Serializable
data class ApiErrorDto(
    val message: String? = null,
    val type: String? = null,
    val code: JsonElement? = null,
    val param: String? = null,
)

/** Маппер в домен на уровне data-слоя. */
data class ExtractedImage(
    /** data-URI (`data:image/png;base64,...`), сырая base64-строка или http(s) URL. */
    val reference: String,
    val mimeType: String? = null,
)
