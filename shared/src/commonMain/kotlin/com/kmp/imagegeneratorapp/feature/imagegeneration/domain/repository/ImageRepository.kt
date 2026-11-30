package com.kmp.imagegeneratorapp.feature.imagegeneration.domain.repository

import com.kmp.imagegeneratorapp.feature.imagegeneration.domain.model.GeneratedImage
import com.kmp.imagegeneratorapp.feature.imagegeneration.domain.model.ImageGenerationRequest

/** Репозиторий генерации изображений (Clean Architecture, domain-слой). */
interface ImageRepository {
    /**
     * Сгенерировать изображение. Сетевые ошибки и ошибки API
     * НЕ выбрасываются наружу — возвращается [Result.failure].
     */
    suspend fun generateImage(request: ImageGenerationRequest): Result<GeneratedImage>
}
