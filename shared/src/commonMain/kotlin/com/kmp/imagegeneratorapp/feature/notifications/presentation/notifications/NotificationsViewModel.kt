package com.kmp.imagegeneratorapp.feature.notifications.presentation.notifications

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kmp.imagegeneratorapp.feature.notifications.domain.repository.NotificationRepository
import com.kmp.imagegeneratorapp.feature.notifications.domain.usecase.GetNotificationsUseCase
import com.kmp.imagegeneratorapp.feature.notifications.presentation.notifications.NotificationsContract.NotificationsEffect
import com.kmp.imagegeneratorapp.feature.notifications.presentation.notifications.NotificationsContract.NotificationsEvent
import com.kmp.imagegeneratorapp.feature.notifications.presentation.notifications.NotificationsContract.NotificationsUiState
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class NotificationsViewModel(
    getNotificationsUseCase: GetNotificationsUseCase,
    private val repository: NotificationRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(NotificationsUiState(isLoading = true))
    val state: StateFlow<NotificationsUiState> = _state.asStateFlow()

    private val _effects = MutableSharedFlow<NotificationsEffect>(extraBufferCapacity = 16)
    val effects: SharedFlow<NotificationsEffect> = _effects.asSharedFlow()

    init {
        viewModelScope.launch {
            getNotificationsUseCase().collect { items ->
                _state.update { it.copy(isLoading = false, notifications = items, error = null) }
            }
        }
    }

    fun onEvent(event: NotificationsEvent) {
        when (event) {
            NotificationsEvent.MarkAllRead -> repository.markAllRead()
            NotificationsEvent.NotificationClicked -> emit(NotificationsEffect.NavigateToNotifications)
            NotificationsEvent.DiscoverClicked -> emit(NotificationsEffect.NavigateToDiscover)
        }
    }

    private fun emit(effect: NotificationsEffect) {
        viewModelScope.launch { _effects.emit(effect) }
    }
}
