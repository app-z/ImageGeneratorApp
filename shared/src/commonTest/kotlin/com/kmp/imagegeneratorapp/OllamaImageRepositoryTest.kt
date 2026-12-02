package com.kmp.imagegeneratorapp

import com.kmp.imagegeneratorapp.feature.imagegeneration.data.ollama.OllamaImageGenerationDataSource
import com.kmp.imagegeneratorapp.feature.imagegeneration.data.ollama.OllamaImageRepository
import com.kmp.imagegeneratorapp.feature.imagegeneration.domain.model.ArtStyle
import com.kmp.imagegeneratorapp.feature.imagegeneration.domain.model.AspectRatio
import com.kmp.imagegeneratorapp.feature.imagegeneration.domain.model.ImageGenerationRequest
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import kotlin.io.encoding.Base64
import kotlin.io.encoding.ExperimentalEncodingApi
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

@OptIn(ExperimentalEncodingApi::class)
class OllamaImageRepositoryTest {

    // PNG-заглушка 1x1 (валидные base64-данные; содержимое пикселя не проверяется).
    private val fakePngBase64 = "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mP8z8BQDwAEhQGAhKmMIQAAAABJRU5ErkJggg=="

    private fun repoReturning(body: String, capture: MutableList<String> = mutableListOf()): OllamaImageRepository {
        val engine = MockEngine { request ->
            capture += request.url.toString()
            capture += request.body.toString()
            respond(body, headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()))
        }
        val client = HttpClient(engine) { expectSuccess = false }
        val dataSource = OllamaImageGenerationDataSource(
            client = client,
            baseUrl = "http://localhost:11434/v1",
            model = "x/flux2-klein",
        )
        return OllamaImageRepository(dataSource, model = "x/flux2-klein")
    }

    @Test
    fun fullPromptIncludesStyleAndAspectRatio() {
        val repo = repoReturning("{}")
        val p = repo.buildFullPrompt(
            ImageGenerationRequest(prompt = "a cat", artStyle = ArtStyle.FANTASY, aspectRatio = AspectRatio.RATIO_16_9)
        )
        assertTrue(p.contains("a cat"))
        assertTrue(p.contains("Aspect ratio: 16:9"))
        assertTrue(p.contains("fantasy"))
    }

    @Test
    fun generateImagePostsToImagesGenerationsAndDecodesBase64() = runTest {
        val capture = mutableListOf<String>()
        val body = """{"created":1,"data":[{"b64_json":"$fakePngBase64"}]}"""
        val repo = repoReturning(body, capture)
        val result = repo.generateImage(ImageGenerationRequest(prompt = "test"))

        assertTrue(result.isSuccess, "expected success, got ${result.exceptionOrNull()}")
        val image = result.getOrNull()
        assertNotNull(image)
        assertEquals("image/png", image.mimeType)
        assertTrue(image.bytes.isNotEmpty())
        assertEquals(Base64.Default.decode(fakePngBase64).size, image.bytes.size)
        assertEquals("x/flux2-klein", image.model)

        // Эндпоинт: POST {baseUrl}/v1/images/generations
        assertEquals("http://localhost:11434/v1/images/generations", capture.first())
    }

    @Test
    fun generateImageFailsWhenNoImage() = runTest {
        val repo = repoReturning("""{"created":1,"data":[]}""")
        val result = repo.generateImage(ImageGenerationRequest(prompt = "test"))
        assertTrue(result.isFailure)
    }

    @Test
    fun generateImageFailsOnOllamaErrorField() = runTest {
        val repo = repoReturning("""{"error":"image generation models are not currently supported"}""")
        val result = repo.generateImage(ImageGenerationRequest(prompt = "test"))
        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull()?.message?.contains("not currently supported") == true)
    }
}
