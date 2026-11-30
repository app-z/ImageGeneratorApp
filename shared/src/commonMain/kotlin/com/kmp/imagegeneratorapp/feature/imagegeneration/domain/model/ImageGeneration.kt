package com.kmp.imagegeneratorapp.feature.imagegeneration.domain.model

/** Параметры запроса на генерацию изображения. */
data class ImageGenerationRequest(
    /** Пользовательский промпт. */
    val prompt: String,
    val artStyle: ArtStyle = ArtStyle.NO_STYLE,
    val aspectRatio: AspectRatio = AspectRatio.DEFAULT,
)

/**
 * Сгенерированное изображение.
 * @param bytes сырые байты изображения (обычно PNG/JPEG).
 * @param mimeType MIME-тип изображения.
 * @param prompt исходный пользовательский промпт.
 * @param fullPrompt полный промпт, отправленный модели.
 * @param model идентификатор модели.
 */
data class GeneratedImage(
    val bytes: ByteArray,
    val mimeType: String = "image/png",
    val prompt: String,
    val fullPrompt: String,
    val artStyle: ArtStyle,
    val aspectRatio: AspectRatio,
    val model: String,
    /** Текстовый ответ модели, если он есть. */
    val text: String? = null,
) {
    val suggestedFileName: String
        get() = "genipic_${prompt.take(24).filter { it.isLetterOrDigit() || it == ' ' }.trim().replace(' ', '_').ifBlank { "image" }}"

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other == null || this::class != other::class) return false
        other as GeneratedImage
        if (!bytes.contentEquals(other.bytes)) return false
        if (mimeType != other.mimeType) return false
        if (prompt != other.prompt) return false
        if (fullPrompt != other.fullPrompt) return false
        if (artStyle != other.artStyle) return false
        if (aspectRatio != other.aspectRatio) return false
        if (model != other.model) return false
        if (text != other.text) return false
        return true
    }

    override fun hashCode(): Int {
        var result = bytes.contentHashCode()
        result = 31 * result + mimeType.hashCode()
        result = 31 * result + prompt.hashCode()
        result = 31 * result + fullPrompt.hashCode()
        result = 31 * result + artStyle.hashCode()
        result = 31 * result + aspectRatio.hashCode()
        result = 31 * result + model.hashCode()
        result = 31 * result + (text?.hashCode() ?: 0)
        return result
    }
}
