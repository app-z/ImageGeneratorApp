package com.kmp.imagegeneratorapp.feature.notifications.domain.repository

import com.kmp.imagegeneratorapp.feature.notifications.domain.model.NotificationItem
import kotlinx.coroutines.flow.Flow

interface NotificationRepository {
    val notifications: Flow<List<NotificationItem>>
    fun post(item: NotificationItem)
    fun markAllRead()
    fun clear()
}
