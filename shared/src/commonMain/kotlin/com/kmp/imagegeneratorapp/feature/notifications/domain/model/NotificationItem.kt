package com.kmp.imagegeneratorapp.feature.notifications.domain.model

enum class NotificationType { IMAGE_DOWNLOADED, IMAGE_GENERATED, INFO }

/** Элемент уведомления (экран "Notification" из макета). */
data class NotificationItem(
    val id: String,
    val title: String,
    val message: String,
    val type: NotificationType = NotificationType.INFO,
    /** Строка времени, как в макете (например, "2 min ago"). Может быть null. */
    val timeAgo: String? = null,
    val isRead: Boolean = false,
)
