package com.kmp.imagegeneratorapp.feature.gallery.presentation.gallery

import com.kmp.imagegeneratorapp.feature.gallery.domain.model.GalleryItem

/** Контракт экрана "Gallery" (список сгенерированных изображений). */
object GalleryContract {

    data class GalleryUiState(
        val isLoading: Boolean = false,
        val items: List<GalleryItem> = emptyList(),
        val error: String? = null,
    )

    sealed interface GalleryEvent {
        /** Поделиться изображением. */
        data class ShareClicked(val item: GalleryItem) : GalleryEvent
        data object NotificationClicked : GalleryEvent
        data object DiscoverClicked : GalleryEvent
    }

    sealed interface GalleryEffect {
        /** Системный шеринг изображения. */
        data class ShareImage(
            val bytes: ByteArray,
            val fileName: String,
            val mimeType: String,
        ) : GalleryEffect

        data object NavigateToNotifications : GalleryEffect
        data object NavigateToDiscover : GalleryEffect
    }
}
