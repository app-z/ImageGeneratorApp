package com.kmp.imagegeneratorapp.feature.discover.domain.repository

import com.kmp.imagegeneratorapp.feature.discover.domain.model.DiscoverItem

interface DiscoverRepository {
    suspend fun getDiscoverItems(): Result<List<DiscoverItem>>
}
