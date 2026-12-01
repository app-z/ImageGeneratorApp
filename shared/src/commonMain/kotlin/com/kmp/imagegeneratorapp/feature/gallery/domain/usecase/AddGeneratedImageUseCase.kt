package com.kmp.imagegeneratorapp.feature.gallery.domain.usecase

import com.kmp.imagegeneratorapp.feature.gallery.domain.repository.GalleryRepository
import com.kmp.imagegeneratorapp.feature.imagegeneration.domain.model.GeneratedImage

class AddGeneratedImageUseCase(private val repository: GalleryRepository) {
    operator fun invoke(image: GeneratedImage) = repository.add(image)
}
