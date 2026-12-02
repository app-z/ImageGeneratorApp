package com.kmp.imagegeneratorapp

import com.kmp.imagegeneratorapp.feature.imagegeneration.data.ollama.OllamaImageGenerationParser
import com.kmp.imagegeneratorapp.feature.imagegeneration.data.ollama.dto.OllamaImageReferenceKind
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class OllamaImageGenerationParserTest {

    // base64("hello") = "aGVsbG8="
    private val b64Hello = "aGVsbG8="

    @Test
    fun parsesB64JsonData() {
        val raw = """
            {"created": 1713833628, "data": [{"b64_json": "$b64Hello", "revised_prompt": "a cube"}], "unknown": 1}
        """.trimIndent()
        val response = OllamaImageGenerationParser.parse(raw)
        val images = OllamaImageGenerationParser.extractImages(response)
        assertEquals(1, images.size)
        assertEquals(b64Hello, images[0].reference)
        assertEquals(OllamaImageReferenceKind.BASE64, images[0].kind)
        assertEquals("image/png", images[0].mimeType)
        assertEquals("a cube", response.data[0].revisedPrompt)
    }

    @Test
    fun parsesUrlData() {
        val raw = """{"data":[{"url":"https://example.com/a.png"}]}"""
        val images = OllamaImageGenerationParser.extractImages(OllamaImageGenerationParser.parse(raw))
        assertEquals(1, images.size)
        assertEquals("https://example.com/a.png", images[0].reference)
        assertEquals(OllamaImageReferenceKind.URL, images[0].kind)
    }

    @Test
    fun parsesTopLevelImagesFallback() {
        val raw = """{"images":["$b64Hello"]}"""
        val images = OllamaImageGenerationParser.extractImages(OllamaImageGenerationParser.parse(raw))
        assertEquals(1, images.size)
        assertEquals(b64Hello, images[0].reference)
    }

    @Test
    fun firstImageReturnsNullWhenEmpty() {
        assertEquals(null, OllamaImageGenerationParser.firstImage(OllamaImageGenerationParser.parse("{}")))
    }

    @Test
    fun readsErrorObjectAndString() {
        val obj = OllamaImageGenerationParser.parse("""{"error":{"message":"model not found"}}""")
        assertEquals("model not found", OllamaImageGenerationParser.errorMessage(obj))
        val str = OllamaImageGenerationParser.parse("""{"error":"image generation models are not currently supported"}""")
        assertEquals("image generation models are not currently supported", OllamaImageGenerationParser.errorMessage(str))
    }

    @Test
    fun errorMessageFromBodyHandlesNonJson() {
        assertEquals("404 page not found", OllamaImageGenerationParser.errorMessageFromBody("404 page not found"))
        assertEquals("x", OllamaImageGenerationParser.errorMessageFromBody("""{"error":"x"}"""))
        assertTrue(OllamaImageGenerationParser.errorMessageFromBody("") == null)
    }
}
