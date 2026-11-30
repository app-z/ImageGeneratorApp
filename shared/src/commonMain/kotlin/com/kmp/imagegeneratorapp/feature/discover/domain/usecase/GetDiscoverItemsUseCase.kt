package com.kmp.imagegeneratorapp.feature.discover.domain.usecase

import com.kmp.imagegeneratorapp.feature.discover.domain.model.DiscoverItem
import com.kmp.imagegeneratorapp.feature.discover.domain.repository.DiscoverRepository

class GetDiscoverItemsUseCase(private val repository: DiscoverRepository) {
    suspend operator fun invoke(): Result<List<DiscoverItem>> = repository.getDiscoverItems()
}
