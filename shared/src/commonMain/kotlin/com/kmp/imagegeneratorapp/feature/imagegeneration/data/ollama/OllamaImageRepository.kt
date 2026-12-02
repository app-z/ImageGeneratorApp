package com.kmp.imagegeneratorapp.feature.imagegeneration.data.ollama

import com.kmp.imagegeneratorapp.feature.imagegeneration.data.ollama.dto.OllamaImage
import com.kmp.imagegeneratorapp.feature.imagegeneration.data.ollama.dto.OllamaImageGenerationRequestDto
import com.kmp.imagegeneratorapp.feature.imagegeneration.data.ollama.dto.OllamaImageReferenceKind
import com.kmp.imagegeneratorapp.feature.imagegeneration.domain.model.AspectRatio
import com.kmp.imagegeneratorapp.feature.imagegeneration.domain.model.GeneratedImage
import com.kmp.imagegeneratorapp.feature.imagegeneration.domain.model.ImageGenerationRequest
import com.kmp.imagegeneratorapp.feature.imagegeneration.domain.repository.ImageRepository
import kotlinx.coroutines.CancellationException
import kotlin.io.encoding.Base64
import kotlin.io.encoding.ExperimentalEncodingApi

/**
 * Отдельный репозиторий генерации изображений поверх Ollama (локальный Mac).
 *
 * Реализует тот же domain-контракт [ImageRepository], что и Gemini-бэкенд
 * [com.kmp.imagegeneratorapp.feature.imagegeneration.data.repository.ImageRepositoryImpl],
 * НО не использует его код и не модифицирует его. Android-клиент может держать
 * оба бэкенда одновременно (два экземпляра [ImageRepository]).
 *
 * Бэкенд: `POST {baseUrl}/v1/images/generations`, модель [model] (`x/flux2-klein`).
 */
class OllamaImageRepository(
    private val dataSource: OllamaImageGenerationDataSource,
    private val model: String = OllamaConfig.DEFAULT_MODEL,
) : ImageRepository {

    override suspend fun generateImage(request: ImageGenerationRequest): Result<GeneratedImage> = try {
        val fullPrompt = buildFullPrompt(request)

        val response = dataSource.generateImage(
            OllamaImageGenerationRequestDto(
                model = model,
                prompt = fullPrompt,
                n = 1,
                responseFormat = OllamaConfig.RESPONSE_FORMAT_B64_JSON,
            )
        )

        val image = OllamaImageGenerationParser.firstImage(response)
            ?: return Result.failure(
                IllegalStateException("Ollama did not return an image for model '$model'.")
            )

        val (bytes, mimeType) = resolveImageBytes(image)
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
                text = null,
            )
        )
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    /** Собрать полный промпт: пользовательский текст + стиль + соотношение сторон (как у Gemini, но независимо). */
    internal fun buildFullPrompt(request: ImageGenerationRequest): String = buildString {
        append("Generate an image. ")
        append(request.prompt.trim())
        request.artStyle.promptSuffix?.let { suffix ->
            append(" Art style: ").append(suffix).append('.')
        }
        append(" Aspect ratio: ").append(request.aspectRatio.label).append('.')
    }

    @OptIn(ExperimentalEncodingApi::class)
    private suspend fun resolveImageBytes(image: OllamaImage): Pair<ByteArray, String> {
        val ref = image.reference.trim()
        val declaredMime = image.mimeType?.takeIf { it.isNotBlank() }
        return when (image.kind) {
            // data:image/png;base64,....
            OllamaImageReferenceKind.DATA_URI -> run {
                val commaIndex = ref.indexOf(',')
                require(commaIndex > 0) { "Malformed data URI" }
                val header = ref.substring(0, commaIndex)
                val mime = header.substringAfter("data:").substringBefore(';').takeIf { it.isNotBlank() }
                    ?: declaredMime ?: OllamaConfig.DEFAULT_MIME_TYPE
                val payload = ref.substring(commaIndex + 1).filter { !it.isWhitespace() }
                base64Decoder.decode(payload) to mime
            }

            OllamaImageReferenceKind.URL -> {
                val downloaded = dataSource.downloadImage(ref)
                downloaded to (declaredMime ?: guessMimeType(ref))
            }

            OllamaImageReferenceKind.BASE64 ->
                base64Decoder.decode(ref.filter { !it.isWhitespace() }) to (declaredMime ?: OllamaConfig.DEFAULT_MIME_TYPE)
        }
    }

    private fun guessMimeType(url: String): String = when {
        url.contains(".jpg", true) || url.contains(".jpeg", true) -> "image/jpeg"
        url.contains(".webp", true) -> "image/webp"
        url.contains(".gif", true) -> "image/gif"
        else -> OllamaConfig.DEFAULT_MIME_TYPE
    }

    companion object {
        @OptIn(ExperimentalEncodingApi::class)
        private val base64Decoder = Base64.Default.withPadding(Base64.PaddingOption.PRESENT_OPTIONAL)
    }
}

/** Маппинг соотношения сторон -> `size` `"WxH"` (для серверов, поддерживающих `size`). */
fun AspectRatio.toImageSize(): String = when (this) {
    AspectRatio.RATIO_1_1 -> "1024x1024"
    AspectRatio.RATIO_16_9 -> "1280x720"
    AspectRatio.RATIO_9_16 -> "720x1280"
    AspectRatio.RATIO_3_2 -> "1200x800"
    AspectRatio.RATIO_4_3 -> "1024x768"
    AspectRatio.RATIO_4_6 -> "800x1200"
}
