package com.kmp.imagegeneratorapp

import com.kmp.imagegeneratorapp.core.di.appModule
import com.kmp.imagegeneratorapp.feature.discover.domain.repository.DiscoverRepository
import com.kmp.imagegeneratorapp.feature.imagegeneration.domain.repository.ImageRepository
import com.kmp.imagegeneratorapp.feature.imagegeneration.domain.usecase.GenerateImageUseCase
import com.kmp.imagegeneratorapp.feature.notifications.domain.repository.NotificationRepository
import org.koin.core.context.stopKoin
import org.koin.dsl.koinApplication
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertNotNull

/** Smoke-тест: общий Koin-граф резолвится без платформенных модулей. */
class KoinAppModuleTest {

    @AfterTest
    fun tearDown() = stopKoin()

    @Test
    fun appModuleResolvesCoreBindings() {
        val koin = koinApplication { modules(appModule) }.koin
        assertNotNull(koin.get<ImageRepository>())
        assertNotNull(koin.get<GenerateImageUseCase>())
        assertNotNull(koin.get<NotificationRepository>())
        assertNotNull(koin.get<DiscoverRepository>())
    }
}
