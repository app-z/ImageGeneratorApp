package com.kmp.imagegeneratorapp.feature.gallery.presentation.gallery

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kmp.imagegeneratorapp.feature.gallery.domain.model.GalleryItem
import com.kmp.imagegeneratorapp.feature.gallery.domain.usecase.GetGalleryItemsUseCase
import com.kmp.imagegeneratorapp.feature.gallery.presentation.gallery.GalleryContract.GalleryEffect
import com.kmp.imagegeneratorapp.feature.gallery.presentation.gallery.GalleryContract.GalleryEvent
import com.kmp.imagegeneratorapp.feature.gallery.presentation.gallery.GalleryContract.GalleryUiState
import com.kmp.imagegeneratorapp.feature.imagegeneration.domain.model.GeneratedImage
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class GalleryViewModel(
    getGalleryItemsUseCase: GetGalleryItemsUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(GalleryUiState(isLoading = true))
    val state: StateFlow<GalleryUiState> = _state.asStateFlow()

    private val _effects = MutableSharedFlow<GalleryEffect>(extraBufferCapacity = 16)
    val effects: SharedFlow<GalleryEffect> = _effects.asSharedFlow()

    init {
        viewModelScope.launch {
            getGalleryItemsUseCase().collect { items ->
                _state.update { it.copy(isLoading = false, items = items, error = null) }
            }
        }
    }

    fun onEvent(event: GalleryEvent) {
        when (event) {
            is GalleryEvent.ShareClicked -> share(event.item)
            GalleryEvent.NotificationClicked -> emit(GalleryEffect.NavigateToNotifications)
            GalleryEvent.DiscoverClicked -> emit(GalleryEffect.NavigateToDiscover)
        }
    }

    private fun share(item: GalleryItem) {
        val image = item.image
        emit(
            GalleryEffect.ShareImage(
                bytes = image.bytes,
                fileName = image.fileName,
                mimeType = image.mimeType,
            )
        )
    }

    private fun emit(effect: GalleryEffect) {
        viewModelScope.launch { _effects.emit(effect) }
    }

    private val GeneratedImage.fileName: String
        get() {
            val ext = when {
                mimeType.contains("jpeg", true) -> "jpg"
                mimeType.contains("webp", true) -> "webp"
                mimeType.contains("gif", true) -> "gif"
                else -> "png"
            }
            return "$suggestedFileName.$ext"
        }
}
