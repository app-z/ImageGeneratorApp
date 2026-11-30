package com.kmp.imagegeneratorapp.feature.discover.presentation.discover

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kmp.imagegeneratorapp.feature.discover.domain.usecase.GetDiscoverItemsUseCase
import com.kmp.imagegeneratorapp.feature.discover.presentation.discover.DiscoverContract.DiscoverEffect
import com.kmp.imagegeneratorapp.feature.discover.presentation.discover.DiscoverContract.DiscoverEvent
import com.kmp.imagegeneratorapp.feature.discover.presentation.discover.DiscoverContract.DiscoverUiState
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class DiscoverViewModel(
    private val getDiscoverItemsUseCase: GetDiscoverItemsUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(DiscoverUiState(isLoading = true))
    val state: StateFlow<DiscoverUiState> = _state.asStateFlow()

    private val _effects = MutableSharedFlow<DiscoverEffect>(extraBufferCapacity = 16)
    val effects: SharedFlow<DiscoverEffect> = _effects.asSharedFlow()

    init { load() }

    private fun load() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            getDiscoverItemsUseCase()
                .onSuccess { items -> _state.update { it.copy(isLoading = false, items = items) } }
                .onFailure { e -> _state.update { it.copy(isLoading = false, error = e.message ?: "Failed to load") } }
        }
    }

    fun onEvent(event: DiscoverEvent) {
        when (event) {
            is DiscoverEvent.FilterSelected -> _state.update { it.copy(selectedFilter = event.filter) }
            is DiscoverEvent.TryClicked -> emit(DiscoverEffect.NavigateToHomeWithPrompt(event.item.prompt))
            DiscoverEvent.NotificationClicked -> emit(DiscoverEffect.NavigateToNotifications)
            DiscoverEvent.DiscoverClicked -> emit(DiscoverEffect.NavigateToDiscover)
        }
    }

    private fun emit(effect: DiscoverEffect) {
        viewModelScope.launch { _effects.emit(effect) }
    }
}
