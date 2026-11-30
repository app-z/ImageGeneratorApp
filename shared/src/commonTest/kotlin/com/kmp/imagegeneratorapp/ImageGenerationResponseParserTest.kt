package com.kmp.imagegeneratorapp

import com.kmp.imagegeneratorapp.feature.imagegeneration.data.remote.dto.ChatCompletionResponseDto
import com.kmp.imagegeneratorapp.feature.imagegeneration.data.remote.dto.ImageGenerationResponseParser
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ImageGenerationResponseParserTest {

    private val json = Json { ignoreUnknownKeys = true; isLenient = true }

    // base64("hello") = "aGVsbG8="
    private val b64Hello = "aGVsbG8="

    @Test
    fun parsesOpenRouterStyleImages() {
        val raw = """
            {
              "choices": [{
                "message": {
                  "role": "assistant",
                  "content": "Here is your image",
                  "images": [{"type":"image_url","image_url":{"url":"data:image/png;base64,$b64Hello"}}]
                }
              }]
            }
        """.trimIndent()
        val response = json.decodeFromString<ChatCompletionResponseDto>(raw)
        val images = ImageGenerationResponseParser.extractImages(response)
        assertEquals(1, images.size)
        assertTrue(images[0].reference.startsWith("data:image/png;base64,"))
        assertEquals("image/png", images[0].mimeType)
        assertEquals("Here is your image", ImageGenerationResponseParser.extractText(response))
    }

    @Test
    fun parsesContentArrayImageUrlParts() {
        val raw = """
            {
              "choices": [{
                "message": {
                  "role": "assistant",
                  "content": [
                    {"type":"text","text":"done"},
                    {"type":"image_url","image_url":{"url":"data:image/jpeg;base64,$b64Hello"}}
                  ]
                }
              }]
            }
        """.trimIndent()
        val response = json.decodeFromString<ChatCompletionResponseDto>(raw)
        val images = ImageGenerationResponseParser.extractImages(response)
        assertEquals(1, images.size)
        assertEquals("image/jpeg", images[0].mimeType)
        assertEquals("done", ImageGenerationResponseParser.extractText(response))
    }

    @Test
    fun parsesGeminiInlineData() {
        val raw = """
            {
              "choices": [{
                "message": {
                  "role": "assistant",
                  "content": [
                    {"inlineData":{"mimeType":"image/png","data":"$b64Hello"}}
                  ]
                }
              }]
            }
        """.trimIndent()
        val response = json.decodeFromString<ChatCompletionResponseDto>(raw)
        val images = ImageGenerationResponseParser.extractImages(response)
        assertEquals(1, images.size)
        assertEquals(b64Hello, images[0].reference)
        assertEquals("image/png", images[0].mimeType)
    }

    @Test
    fun parsesMarkdownDataUriInStringContent() {
        val raw = """
            {
              "choices": [{
                "message": {
                  "role": "assistant",
                  "content": "Sure!\n\n![image](data:image/png;base64,$b64Hello)"
                }
              }]
            }
        """.trimIndent()
        val response = json.decodeFromString<ChatCompletionResponseDto>(raw)
        val images = ImageGenerationResponseParser.extractImages(response)
        assertEquals(1, images.size)
        assertTrue(images[0].reference.contains(b64Hello))
    }

    @Test
    fun parsesHttpImageLink() {
        val raw = """
            {
              "choices": [{
                "message": {"role":"assistant","content":"![x](https://example.com/a.png)"}
              }]
            }
        """.trimIndent()
        val response = json.decodeFromString<ChatCompletionResponseDto>(raw)
        val images = ImageGenerationResponseParser.extractImages(response)
        assertEquals(1, images.size)
        assertEquals("https://example.com/a.png", images[0].reference)
    }
}
