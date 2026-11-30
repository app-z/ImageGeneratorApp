package com.kmp.imagegeneratorapp.feature.notifications.di

import com.kmp.imagegeneratorapp.feature.notifications.data.repository.InMemoryNotificationRepository
import com.kmp.imagegeneratorapp.feature.notifications.domain.repository.NotificationRepository
import com.kmp.imagegeneratorapp.feature.notifications.domain.usecase.GetNotificationsUseCase
import com.kmp.imagegeneratorapp.feature.notifications.domain.usecase.PostNotificationUseCase
import com.kmp.imagegeneratorapp.feature.notifications.presentation.notifications.NotificationsViewModel
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module

val notificationsModule = module {
    singleOf(::InMemoryNotificationRepository) bind NotificationRepository::class
    factoryOf(::GetNotificationsUseCase)
    factoryOf(::PostNotificationUseCase)
    viewModelOf(::NotificationsViewModel)
}
