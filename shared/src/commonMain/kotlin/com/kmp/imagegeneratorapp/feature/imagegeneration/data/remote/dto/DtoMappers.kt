package com.kmp.imagegeneratorapp.feature.imagegeneration.data.remote.dto

/** Extension-мапперы DTO -> domain-представление (см. skill kmp-ktor-network). */

/** Изображение из ответа модели -> ссылка на данные. */
fun OutputImageDto.toDomain(): ExtractedImage? {
    imageUrl?.url?.takeIf { it.isNotBlank() }?.let { url ->
        return ExtractedImage(url, imageUrl.mimeType ?: mimeType ?: ImageGenerationResponseParser.mimeFromDataUri(url))
    }
    url?.takeIf { it.isNotBlank() }?.let { url ->
        return ExtractedImage(url, mimeType ?: ImageGenerationResponseParser.mimeFromDataUri(url))
    }
    b64Json?.takeIf { it.isNotBlank() }?.let { return ExtractedImage(it, mimeType) }
    return null
}

/** Ответ чата -> текстовая часть (без изображений). */
fun ChatCompletionResponseDto.toDomainText(): String? = ImageGenerationResponseParser.extractText(this)

/** Ответ чата -> список изображений. */
fun ChatCompletionResponseDto.toDomainImages(): List<ExtractedImage> = ImageGenerationResponseParser.extractImages(this)
