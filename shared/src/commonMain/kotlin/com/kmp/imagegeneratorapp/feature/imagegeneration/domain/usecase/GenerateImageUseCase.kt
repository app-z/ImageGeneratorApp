package com.kmp.imagegeneratorapp.feature.imagegeneration.domain.usecase

import com.kmp.imagegeneratorapp.feature.imagegeneration.domain.model.GeneratedImage
import com.kmp.imagegeneratorapp.feature.imagegeneration.domain.model.ImageGenerationRequest
import com.kmp.imagegeneratorapp.feature.imagegeneration.domain.repository.ImageRepository

/** UseCase: сгенерировать изображение по промпту, стилю и соотношению сторон. */
class GenerateImageUseCase(private val repository: ImageRepository) {
    suspend operator fun invoke(request: ImageGenerationRequest): Result<GeneratedImage> {
        require(request.prompt.isNotBlank()) { "Prompt must not be blank" }
        return repository.generateImage(request)
    }
}
