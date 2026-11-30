package com.kmp.imagegeneratorapp.feature.generate.presentation.generate

import com.kmp.imagegeneratorapp.feature.imagegeneration.domain.model.ArtStyle
import com.kmp.imagegeneratorapp.feature.imagegeneration.domain.model.AspectRatio

/** Контракт экрана генерации ("GeniPic"). */
object GenerateContract {

    data class GenerateUiState(
        val isLoading: Boolean = false,
        val prompt: String = "",
        val artStyle: ArtStyle = ArtStyle.NO_STYLE,
        val aspectRatio: AspectRatio = AspectRatio.DEFAULT,
        val error: String? = null,
        /** true, если API-ключ Cloud.ru не задан — генерация будет неуспешной. */
        val apiKeyMissing: Boolean = false,
    ) {
        val canGenerate: Boolean get() = !isLoading && prompt.isNotBlank()
    }

    sealed interface GenerateEvent {
        data class PromptChanged(val value: String) : GenerateEvent
        data class ArtStyleSelected(val style: ArtStyle) : GenerateEvent
        data class AspectRatioSelected(val ratio: AspectRatio) : GenerateEvent
        data object GenerateClicked : GenerateEvent
        data object NotificationClicked : GenerateEvent
        data object DiscoverClicked : GenerateEvent
        data object AddClicked : GenerateEvent
        data object ErrorDismissed : GenerateEvent
    }

    sealed interface GenerateEffect {
        data object NavigateToResult : GenerateEffect
        data object NavigateToNotifications : GenerateEffect
        data object NavigateToDiscover : GenerateEffect
        data class ShowError(val message: String) : GenerateEffect
    }
}
