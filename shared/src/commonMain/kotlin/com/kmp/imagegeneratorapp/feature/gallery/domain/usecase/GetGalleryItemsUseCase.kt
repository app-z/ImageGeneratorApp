package com.kmp.imagegeneratorapp.feature.gallery.domain.usecase

import com.kmp.imagegeneratorapp.feature.gallery.domain.model.GalleryItem
import com.kmp.imagegeneratorapp.feature.gallery.domain.repository.GalleryRepository
import kotlinx.coroutines.flow.Flow

class GetGalleryItemsUseCase(private val repository: GalleryRepository) {
    operator fun invoke(): Flow<List<GalleryItem>> = repository.items
}
