package com.kmp.imagegeneratorapp

import com.kmp.imagegeneratorapp.core.di.appModule
import com.kmp.imagegeneratorapp.feature.imagegeneration.data.repository.ImageSourceRouter
import com.kmp.imagegeneratorapp.feature.imagegeneration.domain.repository.ImageRepository
import org.koin.dsl.koinApplication
import kotlin.test.Test
import kotlin.test.assertTrue

class ImageSourceKoinTest {

    @Test
    fun koinResolvesRoutedImageRepository() {
        val koin = koinApplication { modules(appModule) }.koin
        val repository: ImageRepository = koin.get<ImageRepository>()
        assertTrue(repository is ImageSourceRouter, "unqualified ImageRepository should be ImageSourceRouter, was $repository")
    }
}
