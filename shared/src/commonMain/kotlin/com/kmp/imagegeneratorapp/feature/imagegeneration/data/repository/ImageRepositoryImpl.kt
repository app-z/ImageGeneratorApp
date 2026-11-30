package com.kmp.imagegeneratorapp.feature.imagegeneration.data.repository

import com.kmp.imagegeneratorapp.core.config.AppConfig
import com.kmp.imagegeneratorapp.feature.imagegeneration.data.remote.api.ImageGenerationApi
import com.kmp.imagegeneratorapp.feature.imagegeneration.data.remote.dto.ImageGenerationResponseParser
import com.kmp.imagegeneratorapp.feature.imagegeneration.domain.model.GeneratedImage
import com.kmp.imagegeneratorapp.feature.imagegeneration.domain.model.ImageGenerationRequest
import com.kmp.imagegeneratorapp.feature.imagegeneration.domain.repository.ImageRepository
import kotlinx.coroutines.CancellationException
import kotlin.io.encoding.Base64
import kotlin.io.encoding.ExperimentalEncodingApi

/** Реализация [ImageRepository] поверх Cloud.ru Foundation Models API. */
class ImageRepositoryImpl(
    private val api: ImageGenerationApi,
    private val model: String = AppConfig.IMAGE_MODEL,
) : ImageRepository {

    override suspend fun generateImage(request: ImageGenerationRequest): Result<GeneratedImage> = try {
        val fullPrompt = buildFullPrompt(request)
        val response = api.generateImage(fullPrompt)

        response.error?.message?.let { return Result.failure(IllegalStateException(it)) }

        val extracted = ImageGenerationResponseParser.extractImages(response).firstOrNull()
            ?: return Result.failure(
                IllegalStateException("Model did not return an image. Response text: ${ImageGenerationResponseParser.extractText(response)?.take(200)}")
            )

        val (bytes, mimeType) = resolveImageBytes(extracted.reference, extracted.mimeType)
        if (bytes.isEmpty()) return Result.failure(IllegalStateException("Decoded image is empty"))

        Result.success(
            GeneratedImage(
                bytes = bytes,
                mimeType = mimeType,
                prompt = request.prompt,
                fullPrompt = fullPrompt,
                artStyle = request.artStyle,
                aspectRatio = request.aspectRatio,
                model = model,
                text = ImageGenerationResponseParser.extractText(response),
            )
        )
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    /** Собрать полный промпт: пользовательский текст + стиль + соотношение сторон. */
    internal fun buildFullPrompt(request: ImageGenerationRequest): String = buildString {
        append("Generate an image. ")
        append(request.prompt.trim())
        request.artStyle.promptSuffix?.let { suffix ->
            append(" Art style: ").append(suffix).append('.')
        }
        append(" Aspect ratio: ").append(request.aspectRatio.label).append('.')
    }

    @OptIn(ExperimentalEncodingApi::class)
    private suspend fun resolveImageBytes(reference: String, mimeType: String?): Pair<ByteArray, String> {
        val ref = reference.trim()
        return when {
            // data:image/png;base64,....
            ref.startsWith("data:", ignoreCase = true) -> {
                val commaIndex = ref.indexOf(',')
                require(commaIndex > 0) { "Malformed data URI" }
                val header = ref.substring(0, commaIndex)
                val mime = header.substringAfter("data:").substringBefore(';').takeIf { it.isNotBlank() }
                    ?: mimeType ?: "image/png"
                val payload = ref.substring(commaIndex + 1).filter { !it.isWhitespace() }
                base64Decoder.decode(payload) to mime
            }
            // http(s)-ссылка
            ref.startsWith("http://", ignoreCase = true) || ref.startsWith("https://", ignoreCase = true) ->
                api.downloadImage(ref) to (mimeType ?: guessMimeType(ref))
            // сырая base64
            else -> base64Decoder.decode(ref.filter { !it.isWhitespace() }) to (mimeType ?: "image/png")
        }
    }

    private fun guessMimeType(url: String): String = when {
        url.contains(".jpg", true) || url.contains(".jpeg", true) -> "image/jpeg"
        url.contains(".webp", true) -> "image/webp"
        url.contains(".gif", true) -> "image/gif"
        else -> "image/png"
    }

    companion object {
        @OptIn(ExperimentalEncodingApi::class)
        private val base64Decoder = Base64.Default.withPadding(Base64.PaddingOption.PRESENT_OPTIONAL)
    }
}
