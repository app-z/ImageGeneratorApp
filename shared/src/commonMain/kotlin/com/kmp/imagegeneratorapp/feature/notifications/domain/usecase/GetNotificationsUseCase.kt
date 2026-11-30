package com.kmp.imagegeneratorapp.feature.notifications.domain.usecase

import com.kmp.imagegeneratorapp.feature.notifications.domain.model.NotificationItem
import com.kmp.imagegeneratorapp.feature.notifications.domain.repository.NotificationRepository
import kotlinx.coroutines.flow.Flow

class GetNotificationsUseCase(private val repository: NotificationRepository) {
    operator fun invoke(): Flow<List<NotificationItem>> = repository.notifications
}
