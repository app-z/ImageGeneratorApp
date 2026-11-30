package com.kmp.imagegeneratorapp.feature.result.presentation.result

import com.kmp.imagegeneratorapp.feature.imagegeneration.domain.model.GeneratedImage

/** Контракт экрана результата ("Result"). */
object ResultContract {

    data class ResultUiState(
        val isLoading: Boolean = false,
        val image: GeneratedImage? = null,
        val isDownloading: Boolean = false,
        val error: String? = null,
    )

    sealed interface ResultEvent {
        data object DownloadClicked : ResultEvent
        data object ShareClicked : ResultEvent
        data object BackClicked : ResultEvent
        data object NotificationClicked : ResultEvent
        data object DiscoverClicked : ResultEvent
        data object ErrorDismissed : ResultEvent
    }

    sealed interface ResultEffect {
        data class ShowMessage(val message: String) : ResultEffect
        data class ShareImage(val bytes: ByteArray, val fileName: String, val mimeType: String) : ResultEffect
        data object NavigateBack : ResultEffect
        data object NavigateToNotifications : ResultEffect
        data object NavigateToDiscover : ResultEffect
    }
}
