package com.kmp.imagegeneratorapp.feature.gallery.di

import com.kmp.imagegeneratorapp.feature.gallery.data.repository.GalleryRepositoryImpl
import com.kmp.imagegeneratorapp.feature.gallery.domain.repository.GalleryRepository
import com.kmp.imagegeneratorapp.feature.gallery.domain.usecase.AddGeneratedImageUseCase
import com.kmp.imagegeneratorapp.feature.gallery.domain.usecase.GetGalleryItemsUseCase
import com.kmp.imagegeneratorapp.feature.gallery.presentation.gallery.GalleryViewModel
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module

val galleryModule = module {
    singleOf(::GalleryRepositoryImpl) bind GalleryRepository::class
    factoryOf(::GetGalleryItemsUseCase)
    factoryOf(::AddGeneratedImageUseCase)
    viewModelOf(::GalleryViewModel)
}
