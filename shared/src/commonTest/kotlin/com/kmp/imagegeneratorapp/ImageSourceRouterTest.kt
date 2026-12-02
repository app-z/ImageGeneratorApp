package com.kmp.imagegeneratorapp

import com.kmp.imagegeneratorapp.feature.imagegeneration.data.repository.ImageSourceRouter
import com.kmp.imagegeneratorapp.feature.imagegeneration.domain.model.ArtStyle
import com.kmp.imagegeneratorapp.feature.imagegeneration.domain.model.AspectRatio
import com.kmp.imagegeneratorapp.feature.imagegeneration.domain.model.GeneratedImage
import com.kmp.imagegeneratorapp.feature.imagegeneration.domain.model.ImageGenerationRequest
import com.kmp.imagegeneratorapp.feature.imagegeneration.domain.model.ImageSource
import com.kmp.imagegeneratorapp.feature.imagegeneration.domain.repository.ImageRepository
import com.kmp.imagegeneratorapp.feature.settings.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class ImageSourceRouterTest {

    private val request = ImageGenerationRequest(prompt = "x")

    private fun image(model: String) = GeneratedImage(
        bytes = byteArrayOf(1), prompt = "x", fullPrompt = "x",
        artStyle = ArtStyle.NO_STYLE, aspectRatio = AspectRatio.DEFAULT, model = model,
    )

    private fun repo(tag: String) = object : ImageRepository {
        override suspend fun generateImage(request: ImageGenerationRequest) = Result.success(image(tag))
    }

    private class FakeSettings(initial: ImageSource) : SettingsRepository {
        private val _imageSource = MutableStateFlow(initial)
        override val imageSource: StateFlow<ImageSource> = _imageSource
        override val cloudRuApiKeyFlow = MutableStateFlow("")
        override val imageModel = MutableStateFlow("m")
        override fun setCloudRuApiKey(value: String) {}
        override fun setImageModel(value: String) {}
        override fun setImageSource(value: ImageSource) { _imageSource.value = value }
        override val mlxServerBaseUrl = MutableStateFlow("")
        override fun setMlxServerBaseUrl(value: String) {}
    }

    @Test
    fun routesToSelectedSourceAndReadsItAtRequestTime() = runTest {
        val settings = FakeSettings(ImageSource.GEMINI)
        val router = ImageSourceRouter(
            settingsRepository = settings,
            gemini = repo("gemini"),
            ollama = repo("ollama"),
            mlxServer = repo("mlx"),
        )

        assertEquals("gemini", router.generateImage(request).getOrThrow().model)

        settings.setImageSource(ImageSource.OLLAMA)
        assertEquals("ollama", router.generateImage(request).getOrThrow().model)

        settings.setImageSource(ImageSource.MLX)
        assertEquals("mlx", router.generateImage(request).getOrThrow().model)
    }

    @Test
    fun imageSourceFromIdFallsBackToGemini() {
        assertEquals(ImageSource.GEMINI, ImageSource.fromId("gemini"))
        assertEquals(ImageSource.OLLAMA, ImageSource.fromId("ollama"))
        assertEquals(ImageSource.MLX, ImageSource.fromId("mlx"))
        assertEquals(ImageSource.DEFAULT, ImageSource.fromId(null))
        assertEquals(ImageSource.DEFAULT, ImageSource.fromId("nope"))
    }
}
