package com.kmp.imagegeneratorapp.feature.settings.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kmp.imagegeneratorapp.feature.settings.domain.repository.SettingsRepository
import com.kmp.imagegeneratorapp.feature.settings.presentation.settings.SettingsContract.SettingsEffect
import com.kmp.imagegeneratorapp.feature.settings.presentation.settings.SettingsContract.SettingsEvent
import com.kmp.imagegeneratorapp.feature.settings.presentation.settings.SettingsContract.SettingsUiState
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** ViewModel экрана "Settings". Изменения полей применяются немедленно. */
class SettingsViewModel(
    private val repository: SettingsRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(
        SettingsUiState(
            cloudRuApiKey = repository.cloudRuApiKeyFlow.value,
            imageModel = repository.imageModel.value,
            imageSource = repository.imageSource.value,
            mlxServerBaseUrl = repository.mlxServerBaseUrl.value,
        )
    )
    val state: StateFlow<SettingsUiState> = _state.asStateFlow()

    private val _effects = MutableSharedFlow<SettingsEffect>(extraBufferCapacity = 16)
    val effects: SharedFlow<SettingsEffect> = _effects.asSharedFlow()

    init {
        viewModelScope.launch {
            repository.cloudRuApiKeyFlow.collect { value ->
                _state.update { it.copy(cloudRuApiKey = value) }
            }
        }
        viewModelScope.launch {
            repository.imageModel.collect { value ->
                _state.update { it.copy(imageModel = value) }
            }
        }
        viewModelScope.launch {
            repository.imageSource.collect { value ->
                _state.update { it.copy(imageSource = value) }
            }
        }
        viewModelScope.launch {
            repository.mlxServerBaseUrl.collect { value ->
                _state.update { it.copy(mlxServerBaseUrl = value) }
            }
        }
    }

    fun onEvent(event: SettingsEvent) {
        when (event) {
            is SettingsEvent.CloudRuApiKeyChanged -> repository.setCloudRuApiKey(event.value)
            is SettingsEvent.ImageModelChanged -> repository.setImageModel(event.value)
            is SettingsEvent.ImageSourceChanged -> repository.setImageSource(event.value)
            is SettingsEvent.MlxServerBaseUrlChanged -> repository.setMlxServerBaseUrl(event.value)
            SettingsEvent.BackClicked -> emit(SettingsEffect.NavigateBack)
        }
    }

    private fun emit(effect: SettingsEffect) {
        viewModelScope.launch { _effects.emit(effect) }
    }
}
