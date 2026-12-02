package com.kmp.imagegeneratorapp

import com.kmp.imagegeneratorapp.feature.imagegeneration.data.mlxserver.MlxServerImageGenerationDataSource
import com.kmp.imagegeneratorapp.feature.imagegeneration.data.mlxserver.MlxServerImageRepository
import com.kmp.imagegeneratorapp.feature.imagegeneration.domain.model.ImageGenerationRequest
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.headersOf
import io.ktor.http.content.TextContent
import kotlinx.coroutines.test.runTest
import kotlin.io.encoding.Base64
import kotlin.io.encoding.ExperimentalEncodingApi
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

@OptIn(ExperimentalEncodingApi::class)
class MlxServerImageRepositoryTest {

    private val fakePngBase64 = "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mP8z8BQDwAEhQGAhKmMIQAAAABJRU5ErkJggg=="

    private fun repoReturning(body: String, capture: MutableList<String> = mutableListOf()): MlxServerImageRepository {
        val engine = MockEngine { request ->
            capture += request.url.toString()
            (request.body as? TextContent)?.text?.let { capture += it }
            respond(body, headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()))
        }
        val client = HttpClient(engine) { expectSuccess = false }
        val dataSource = MlxServerImageGenerationDataSource(
            client = client,
            baseUrl = "http://127.0.0.1:8000/v1",
            model = "AbstractFramework/z-image-turbo-4bit",
        )
        return MlxServerImageRepository(dataSource, model = "AbstractFramework/z-image-turbo-4bit")
    }

    @Test
    fun generateImagePostsMinimalBodyToMlxServerAndDecodesPng() = runTest {
        val capture = mutableListOf<String>()
        val repo = repoReturning("""{"created":149761,"data":[{"b64_json":"$fakePngBase64"}]}""", capture)
        val result = repo.generateImage(ImageGenerationRequest(prompt = "a cute cat"))

        assertTrue(result.isSuccess, "expected success, got ${result.exceptionOrNull()}")
        val image = result.getOrNull()
        assertNotNull(image)
        assertEquals("image/png", image.mimeType)
        assertEquals(Base64.Default.decode(fakePngBase64).size, image.bytes.size)
        assertEquals("AbstractFramework/z-image-turbo-4bit", image.model)

        // POST {baseUrl}/v1/images/generations
        // тело: только model + prompt
        val body = capture.getOrNull(1) ?: ""
        assertTrue(body.contains("\"model\":\"AbstractFramework/z-image-turbo-4bit\""), body)
        assertTrue(body.contains("\"prompt\":"), body)
        assertTrue(!body.contains("response_format"), body)
    }

    @Test
    fun generateImageFailsWhenNoImage() = runTest {
        val repo = repoReturning("""{"created":1,"data":[]}""")
        assertTrue(repo.generateImage(ImageGenerationRequest(prompt = "test")).isFailure)
    }

    @Test
    fun generateImageFailsOnErrorBody() = runTest {
        val repo = repoReturning("""{"detail":"Not Found"}""")
        val result = repo.generateImage(ImageGenerationRequest(prompt = "test"))
        assertTrue(result.isFailure)
    }

    @Test
    fun baseUrlProviderIsReadAtRequestTimeAndOverridesBaseUrl() = runTest {
        var baseUrlFromSettings = "http://127.0.0.1:9000/v1"
        val capture = mutableListOf<String>()
        val engine = MockEngine { request ->
            capture += request.url.toString()
            respond(
                """{"created":1,"data":[{"b64_json":"$fakePngBase64"}]}""",
                headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()),
            )
        }
        val client = HttpClient(engine) { expectSuccess = false }
        val dataSource = MlxServerImageGenerationDataSource(
            client = client,
            baseUrl = "http://127.0.0.1:8000/v1",
            baseUrlProvider = { baseUrlFromSettings },
        )
        val repo = MlxServerImageRepository(dataSource)

        assertTrue(repo.generateImage(ImageGenerationRequest(prompt = "x")).isSuccess)
        assertEquals("http://127.0.0.1:9000/v1/images/generations", capture.first())

        // Изменение настройки применяется к следующему запросу.
        baseUrlFromSettings = "http://127.0.0.1:9999/v1/"
        assertTrue(repo.generateImage(ImageGenerationRequest(prompt = "x")).isSuccess)
        assertEquals("http://127.0.0.1:9999/v1/images/generations", capture.last())

        // Пустое значение из настроек -> откат к baseUrl.
        baseUrlFromSettings = " "
        assertTrue(repo.generateImage(ImageGenerationRequest(prompt = "x")).isSuccess)
        assertEquals("http://127.0.0.1:8000/v1/images/generations", capture.last())
    }
}
