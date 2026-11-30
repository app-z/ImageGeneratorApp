package com.kmp.imagegeneratorapp.feature.result.presentation.result

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kmp.imagegeneratorapp.core.platform.ImageSaver
import com.kmp.imagegeneratorapp.feature.imagegeneration.domain.model.GeneratedImage
import com.kmp.imagegeneratorapp.feature.imagegeneration.domain.model.GenerationResultStore
import com.kmp.imagegeneratorapp.feature.notifications.domain.model.NotificationItem
import com.kmp.imagegeneratorapp.feature.notifications.domain.model.NotificationType
import com.kmp.imagegeneratorapp.feature.notifications.domain.usecase.PostNotificationUseCase
import com.kmp.imagegeneratorapp.feature.result.presentation.result.ResultContract.ResultEffect
import com.kmp.imagegeneratorapp.feature.result.presentation.result.ResultContract.ResultEvent
import com.kmp.imagegeneratorapp.feature.result.presentation.result.ResultContract.ResultUiState
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ResultViewModel(
    resultStore: GenerationResultStore,
    private val imageSaver: ImageSaver,
    private val postNotificationUseCase: PostNotificationUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(ResultUiState(image = resultStore.current.value))
    val state: StateFlow<ResultUiState> = _state.asStateFlow()

    private val _effects = MutableSharedFlow<ResultEffect>(extraBufferCapacity = 16)
    val effects: SharedFlow<ResultEffect> = _effects.asSharedFlow()

    init {
        viewModelScope.launch {
            resultStore.current.collect { image ->
                _state.update { it.copy(image = image) }
            }
        }
    }

    fun onEvent(event: ResultEvent) {
        when (event) {
            ResultEvent.DownloadClicked -> download()
            ResultEvent.ShareClicked -> share()
            ResultEvent.BackClicked -> emit(ResultEffect.NavigateBack)
            ResultEvent.NotificationClicked -> emit(ResultEffect.NavigateToNotifications)
            ResultEvent.DiscoverClicked -> emit(ResultEffect.NavigateToDiscover)
            ResultEvent.ErrorDismissed -> _state.update { it.copy(error = null) }
        }
    }

    private fun download() {
        val image = _state.value.image ?: return
        viewModelScope.launch {
            _state.update { it.copy(isDownloading = true, error = null) }
            val fileName = image.fileName
            imageSaver.saveToGallery(image.bytes, fileName, image.mimeType)
                .onSuccess {
                    _state.update { it.copy(isDownloading = false) }
                    // Уведомление как в макете: "Image Downloaded — Your image has been downloaded to your gallery"
                    postNotificationUseCase(
                        NotificationItem(
                            id = "download_${image.bytes.size}_${image.prompt.hashCode()}",
                            title = "Image Downloaded",
                            message = "Your image has been downloaded to your gallery",
                            type = NotificationType.IMAGE_DOWNLOADED,
                        )
                    )
                    _effects.emit(ResultEffect.ShowMessage("Image downloaded to your gallery"))
                }
                .onFailure { error ->
                    _state.update { it.copy(isDownloading = false, error = error.message ?: "Download failed") }
                    _effects.emit(ResultEffect.ShowMessage("Download failed: ${error.message ?: "unknown error"}"))
                }
        }
    }

    private fun share() {
        val image = _state.value.image ?: return
        emit(
            ResultEffect.ShareImage(
                bytes = image.bytes,
                fileName = image.fileName,
                mimeType = image.mimeType,
            )
        )
    }

    private fun emit(effect: ResultEffect) {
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
