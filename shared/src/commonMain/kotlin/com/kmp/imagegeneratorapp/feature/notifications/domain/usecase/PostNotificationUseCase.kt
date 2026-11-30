package com.kmp.imagegeneratorapp.feature.notifications.domain.usecase

import com.kmp.imagegeneratorapp.feature.notifications.domain.model.NotificationItem
import com.kmp.imagegeneratorapp.feature.notifications.domain.repository.NotificationRepository

class PostNotificationUseCase(private val repository: NotificationRepository) {
    operator fun invoke(item: NotificationItem) = repository.post(item)
}
