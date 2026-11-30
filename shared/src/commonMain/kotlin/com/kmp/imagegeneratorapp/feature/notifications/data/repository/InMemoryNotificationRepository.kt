package com.kmp.imagegeneratorapp.feature.notifications.data.repository

import com.kmp.imagegeneratorapp.feature.notifications.domain.model.NotificationItem
import com.kmp.imagegeneratorapp.feature.notifications.domain.repository.NotificationRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/** In-memory реализация (без персистентности). */
class InMemoryNotificationRepository : NotificationRepository {
    private val _notifications = MutableStateFlow<List<NotificationItem>>(emptyList())
    override val notifications: Flow<List<NotificationItem>> = _notifications.asStateFlow()

    override fun post(item: NotificationItem) {
        _notifications.value = listOf(item) + _notifications.value
    }

    override fun markAllRead() {
        _notifications.value = _notifications.value.map { it.copy(isRead = true) }
    }

    override fun clear() {
        _notifications.value = emptyList()
    }
}
