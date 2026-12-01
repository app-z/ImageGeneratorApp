package com.kmp.imagegeneratorapp.feature.gallery.data.repository

import com.kmp.imagegeneratorapp.feature.gallery.domain.model.GalleryItem
import com.kmp.imagegeneratorapp.feature.gallery.domain.repository.GalleryRepository
import com.kmp.imagegeneratorapp.feature.imagegeneration.domain.model.GeneratedImage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/** In-memory реализация (без персистентности). */
class GalleryRepositoryImpl : GalleryRepository {

    private val _items = MutableStateFlow<List<GalleryItem>>(emptyList())
    override val items: Flow<List<GalleryItem>> = _items.asStateFlow()

    private var nextId = 0L

    override fun add(image: GeneratedImage) {
        val item = GalleryItem(id = "gallery_${nextId++}", image = image)
        // Новые сверху
        _items.value = listOf(item) + _items.value
    }
}
