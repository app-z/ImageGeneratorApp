package com.kmp.imagegeneratorapp.feature.gallery.domain.model

import com.kmp.imagegeneratorapp.feature.imagegeneration.domain.model.GeneratedImage

/** Элемент списка сгенерированных изображений. */
data class GalleryItem(
    val id: String,
    val image: GeneratedImage,
)
