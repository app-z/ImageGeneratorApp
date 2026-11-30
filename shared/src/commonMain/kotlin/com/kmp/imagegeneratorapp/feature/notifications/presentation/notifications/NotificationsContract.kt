package com.kmp.imagegeneratorapp.feature.notifications.presentation.notifications

import com.kmp.imagegeneratorapp.feature.notifications.domain.model.NotificationItem

/** Контракт экрана "Notification". */
object NotificationsContract {

    data class NotificationsUiState(
        val isLoading: Boolean = false,
        val notifications: List<NotificationItem> = emptyList(),
        val error: String? = null,
    )

    sealed interface NotificationsEvent {
        data object MarkAllRead : NotificationsEvent
        data object NotificationClicked : NotificationsEvent
        data object DiscoverClicked : NotificationsEvent
    }

    sealed interface NotificationsEffect {
        data object NavigateToNotifications : NotificationsEffect
        data object NavigateToDiscover : NotificationsEffect
    }
}
