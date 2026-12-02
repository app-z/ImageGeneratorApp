package com.kmp.imagegeneratorapp.feature.generate.presentation.generate

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kmp.imagegeneratorapp.feature.gallery.domain.usecase.AddGeneratedImageUseCase
import com.kmp.imagegeneratorapp.feature.generate.presentation.generate.GenerateContract.GenerateEffect
import com.kmp.imagegeneratorapp.feature.generate.presentation.generate.GenerateContract.GenerateEvent
import com.kmp.imagegeneratorapp.feature.generate.presentation.generate.GenerateContract.GenerateUiState
import com.kmp.imagegeneratorapp.feature.imagegeneration.domain.model.GenerationResultStore
import com.kmp.imagegeneratorapp.feature.imagegeneration.domain.model.ImageSource
import com.kmp.imagegeneratorapp.feature.imagegeneration.domain.model.ImageGenerationRequest
import com.kmp.imagegeneratorapp.feature.imagegeneration.domain.usecase.GenerateImageUseCase
import com.kmp.imagegeneratorapp.feature.notifications.domain.model.NotificationItem
import com.kmp.imagegeneratorapp.feature.notifications.domain.model.NotificationType
import com.kmp.imagegeneratorapp.feature.notifications.domain.usecase.PostNotificationUseCase
import com.kmp.imagegeneratorapp.feature.settings.domain.repository.SettingsRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class GenerateViewModel(
    private val generateImageUseCase: GenerateImageUseCase,
    private val resultStore: GenerationResultStore,
    private val addGeneratedImageUseCase: AddGeneratedImageUseCase,
    private val postNotificationUseCase: PostNotificationUseCase,
    settingsRepository: SettingsRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(
        GenerateUiState(apiKeyMissing = apiKeyMissing(settingsRepository.imageSource.value, settingsRepository.cloudRuApiKeyFlow.value))
    )
    val state: StateFlow<GenerateUiState> = _state.asStateFlow()

    private val _effects = Channel<GenerateEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    init {
        // Ключ может быть задан в Settings во время работы приложения;
        // предупреждение о ключе Cloud.ru актуально только для источника Gemini.
        viewModelScope.launch {
            combine(
                settingsRepository.cloudRuApiKeyFlow,
                settingsRepository.imageSource,
            ) { key, source -> apiKeyMissing(source, key) }
                .collect { missing -> _state.update { it.copy(apiKeyMissing = missing) } }
        }
    }

    fun onEvent(event: GenerateEvent) {
        when (event) {
            is GenerateEvent.PromptChanged -> _state.update { it.copy(prompt = event.value, error = null) }
            is GenerateEvent.ArtStyleSelected -> _state.update { it.copy(artStyle = event.style) }
            is GenerateEvent.AspectRatioSelected -> _state.update { it.copy(aspectRatio = event.ratio) }
            GenerateEvent.GenerateClicked -> generate()
            GenerateEvent.NotificationClicked -> emit(GenerateEffect.NavigateToNotifications)
            GenerateEvent.DiscoverClicked -> emit(GenerateEffect.NavigateToDiscover)
            GenerateEvent.AddClicked -> _state.update { it.copy(prompt = "", error = null) }
            GenerateEvent.ErrorDismissed -> _state.update { it.copy(error = null) }
        }
    }

    private fun generate() {
        val current = _state.value
        if (!current.canGenerate) return
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            val result = generateImageUseCase(
                ImageGenerationRequest(
                    prompt = current.prompt.trim(),
                    artStyle = current.artStyle,
                    aspectRatio = current.aspectRatio,
                )
            )
            result
                .onSuccess { image ->
                    resultStore.set(image)
                    addGeneratedImageUseCase(image)
                    postNotificationUseCase(
                        NotificationItem(
                            id = "gen_${image.bytes.size}_${image.prompt.hashCode()}",
                            title = "Image Generated",
                            message = "Your image is ready",
                            type = NotificationType.IMAGE_GENERATED,
                        )
                    )
                    _state.update { it.copy(isLoading = false) }
                    _effects.trySend(GenerateEffect.NavigateToResult)
                }
                .onFailure { error ->
                    val message = error.message ?: "Failed to generate image"
                    _state.update { it.copy(isLoading = false, error = message) }
                    _effects.trySend(GenerateEffect.ShowError(message))
                }
        }
    }

    private fun emit(effect: GenerateEffect) {
        viewModelScope.launch { _effects.trySend(effect) }
    }
}

private fun apiKeyMissing(source: ImageSource, key: String): Boolean =
    source == ImageSource.GEMINI && key.isBlank()
