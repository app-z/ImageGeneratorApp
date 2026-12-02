package com.kmp.imagegeneratorapp.feature.imagegeneration.data.mlxserver

import com.kmp.imagegeneratorapp.feature.imagegeneration.data.mlxserver.dto.MlxServerImage
import com.kmp.imagegeneratorapp.feature.imagegeneration.data.mlxserver.dto.MlxServerImageGenerationRequestDto
import com.kmp.imagegeneratorapp.feature.imagegeneration.data.mlxserver.dto.MlxServerImageReferenceKind
import com.kmp.imagegeneratorapp.feature.imagegeneration.domain.model.GeneratedImage
import com.kmp.imagegeneratorapp.feature.imagegeneration.domain.model.ImageGenerationRequest
import com.kmp.imagegeneratorapp.feature.imagegeneration.domain.repository.ImageRepository
import kotlinx.coroutines.CancellationException
import kotlin.io.encoding.Base64
import kotlin.io.encoding.ExperimentalEncodingApi

/**
 * Отдельный репозиторий генерации изображений поверх **mlx-server**.
 *
 * Реализует тот же domain-контракт [ImageRepository], что Gemini и Ollama,
 * НО не использует их код. Можно держать все бэкенды одновременно.
 *
 * Бэкенд: `POST {baseUrl}/v1/images/generations`, модель [model] (`AbstractFramework/z-image-turbo-4bit`).
 */
class MlxServerImageRepository(
    private val dataSource: MlxServerImageGenerationDataSource,
    private val model: String = MlxServerConfig.DEFAULT_MODEL,
) : ImageRepository {

    override suspend fun generateImage(request: ImageGenerationRequest): Result<GeneratedImage> = try {
        val fullPrompt = buildFullPrompt(request)

        val response = dataSource.generateImage(MlxServerImageGenerationRequestDto(model = model, prompt = fullPrompt))

        val image = MlxServerImageGenerationParser.firstImage(response)
            ?: return Result.failure(IllegalStateException("mlx-server did not return an image for model '$model'."))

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

    internal fun buildFullPrompt(request: ImageGenerationRequest): String = buildString {
        append("Generate an image. ")
        append(request.prompt.trim())
        request.artStyle.promptSuffix?.let { append(" Art style: ").append(it).append('.') }
        append(" Aspect ratio: ").append(request.aspectRatio.label).append('.')
    }

    @OptIn(ExperimentalEncodingApi::class)
    private suspend fun resolveImageBytes(image: MlxServerImage): Pair<ByteArray, String> {
        val ref = image.reference.trim()
        val declaredMime = image.mimeType?.takeIf { it.isNotBlank() }
        return when (image.kind) {
            MlxServerImageReferenceKind.DATA_URI -> run {
                val commaIndex = ref.indexOf(',')
                require(commaIndex > 0) { "Malformed data URI" }
                val header = ref.substring(0, commaIndex)
                val mime = header.substringAfter("data:").substringBefore(';').takeIf { it.isNotBlank() }
                    ?: declaredMime ?: MlxServerConfig.DEFAULT_MIME_TYPE
                base64Decoder.decode(ref.substring(commaIndex + 1).filter { !it.isWhitespace() }) to mime
            }
            MlxServerImageReferenceKind.URL ->
                dataSource.downloadImage(ref) to (declaredMime ?: guessMimeType(ref))
            MlxServerImageReferenceKind.BASE64 ->
                base64Decoder.decode(ref.filter { !it.isWhitespace() }) to (declaredMime ?: MlxServerConfig.DEFAULT_MIME_TYPE)
        }
    }

    private fun guessMimeType(url: String): String = when {
        url.contains(".jpg", true) || url.contains(".jpeg", true) -> "image/jpeg"
        url.contains(".webp", true) -> "image/webp"
        url.contains(".gif", true) -> "image/gif"
        else -> MlxServerConfig.DEFAULT_MIME_TYPE
    }

    companion object {
        @OptIn(ExperimentalEncodingApi::class)
        private val base64Decoder = Base64.Default.withPadding(Base64.PaddingOption.PRESENT_OPTIONAL)
    }
}
