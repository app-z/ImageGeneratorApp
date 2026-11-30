package com.kmp.imagegeneratorapp

import com.kmp.imagegeneratorapp.feature.imagegeneration.data.remote.api.ImageGenerationApi
import com.kmp.imagegeneratorapp.feature.imagegeneration.data.repository.ImageRepositoryImpl
import com.kmp.imagegeneratorapp.feature.imagegeneration.domain.model.ArtStyle
import com.kmp.imagegeneratorapp.feature.imagegeneration.domain.model.AspectRatio
import com.kmp.imagegeneratorapp.feature.imagegeneration.domain.model.ImageGenerationRequest
import com.kmp.imagegeneratorapp.core.config.DefaultApiKeyProvider
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.headersOf
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import kotlinx.coroutines.test.runTest
import kotlin.io.encoding.Base64
import kotlin.io.encoding.ExperimentalEncodingApi
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

@OptIn(ExperimentalEncodingApi::class)
class ImageRepositoryImplTest {

    // PNG-заглушка 1x1 (валидные base64-данные; содержимое пикселя не проверяется).
    private val fakePngBase64 = "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mP8z8BQDwAEhQGAhKmMIQAAAABJRU5ErkJggg=="

    private fun repoReturning(body: String): ImageRepositoryImpl {
        val engine = MockEngine { _ -> respond(body, headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())) }
        // ContentNegotiation нужен для response.body<DTO>().
        val clientWithNegotiation = HttpClient(engine) {
            expectSuccess = false
            install(ContentNegotiation) {
                json(Json { ignoreUnknownKeys = true })
            }
        }
        val api = ImageGenerationApi(clientWithNegotiation, DefaultApiKeyProvider("test-key"))
        return ImageRepositoryImpl(api, model = "google/gemini-3.1-flash-lite-image")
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
    fun generateImageDecodesBase64() = runTest {
        val body = """
            {"choices":[{"message":{"role":"assistant","content":"ok",
              "images":[{"type":"image_url","image_url":{"url":"data:image/png;base64,$fakePngBase64"}}]}}]}
        """.trimIndent()
        val repo = repoReturning(body)
        val result = repo.generateImage(ImageGenerationRequest(prompt = "test"))
        assertTrue(result.isSuccess, "expected success, got ${result.exceptionOrNull()}")
        val image = result.getOrNull()
        assertNotNull(image)
        assertEquals("image/png", image.mimeType)
        // base64 decode sanity
        assertTrue(image.bytes.isNotEmpty())
        assertEquals(Base64.Default.decode(fakePngBase64).size, image.bytes.size)
        assertEquals("google/gemini-3.1-flash-lite-image", image.model)
    }

    @Test
    fun generateImageFailsWhenNoImage() = runTest {
        val repo = repoReturning("""{"choices":[{"message":{"role":"assistant","content":"no image here"}}]}""")
        val result = repo.generateImage(ImageGenerationRequest(prompt = "test"))
        assertTrue(result.isFailure)
    }
}
