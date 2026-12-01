package com.kmp.imagegeneratorapp.feature.gallery.domain.repository

import com.kmp.imagegeneratorapp.feature.gallery.domain.model.GalleryItem
import com.kmp.imagegeneratorapp.feature.imagegeneration.domain.model.GeneratedImage
import kotlinx.coroutines.flow.Flow

/** Хранилище списка сгенерированных изображений. */
interface GalleryRepository {
    /** Сгенерированные изображения, новые сверху. */
    val items: Flow<List<GalleryItem>>

    /** Добавить новое сгенерированное изображение. */
    fun add(image: GeneratedImage)
}
