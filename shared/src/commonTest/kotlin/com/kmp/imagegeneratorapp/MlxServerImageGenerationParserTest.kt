package com.kmp.imagegeneratorapp

import com.kmp.imagegeneratorapp.feature.imagegeneration.data.mlxserver.MlxServerImageGenerationParser
import com.kmp.imagegeneratorapp.feature.imagegeneration.data.mlxserver.dto.MlxServerImageReferenceKind
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class MlxServerImageGenerationParserTest {

    private val b64Hello = "aGVsbG8="

    @Test
    fun parsesMlxServerB64Json() {
        val raw = """{"created":149761,"data":[{"b64_json":"$b64Hello"}]}"""
        val images = MlxServerImageGenerationParser.extractImages(MlxServerImageGenerationParser.parse(raw))
        assertEquals(1, images.size)
        assertEquals(b64Hello, images[0].reference)
        assertEquals(MlxServerImageReferenceKind.BASE64, images[0].kind)
        assertEquals("image/png", images[0].mimeType)
    }

    @Test
    fun toleratesUnknownFieldsAndEmpty() {
        assertEquals(null, MlxServerImageGenerationParser.firstImage(MlxServerImageGenerationParser.parse("{}")))
        val images = MlxServerImageGenerationParser.extractImages(
            MlxServerImageGenerationParser.parse("""{"created":1,"data":[{"b64_json":"$b64Hello","extra":123}],"foo":"bar"}""")
        )
        assertEquals(1, images.size)
    }

    @Test
    fun readsFastApiDetailError() {
        val r = MlxServerImageGenerationParser.parse("""{"detail":"Not Found"}""")
        assertEquals("Not Found", MlxServerImageGenerationParser.errorMessage(r))
        assertEquals("Not Found", MlxServerImageGenerationParser.errorMessageFromBody("""{"detail":"Not Found"}"""))
    }

    @Test
    fun errorMessageFromBodyHandlesPlainText() {
        assertEquals("404 page not found", MlxServerImageGenerationParser.errorMessageFromBody("404 page not found"))
        assertTrue(MlxServerImageGenerationParser.errorMessageFromBody("") == null)
    }
}
