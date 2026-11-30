package com.kmp.imagegeneratorapp.feature.discover.data.repository

import com.kmp.imagegeneratorapp.feature.discover.domain.model.DiscoverFilter
import com.kmp.imagegeneratorapp.feature.discover.domain.model.DiscoverItem
import com.kmp.imagegeneratorapp.feature.discover.domain.repository.DiscoverRepository

/**
 * Локальный источник данных Discover (примеры из макета Figma).
 * Серверный бэкенд для сообщества не входит в состав MainFlow.
 */
class LocalDiscoverRepository : DiscoverRepository {

    private val seed = listOf(
        DiscoverItem(
            id = "1",
            imageDrawable = "discover_1",
            author = "@mickpowm",
            prompt = "Simple halloween outline, spooky and cute, minimalistic",
            filters = setOf(DiscoverFilter.EDITORS_CHOICE, DiscoverFilter.TRENDING),
        ),
        DiscoverItem(
            id = "2",
            imageDrawable = "discover_2",
            author = "@mickpowm",
            prompt = "Discribe about \"inspiring Butterfly to dream of flying high in the sky\"",
            filters = setOf(DiscoverFilter.TOP_PICKS, DiscoverFilter.TRENDING),
        ),
        DiscoverItem(
            id = "3",
            imageDrawable = "discover_3",
            author = "@mickpowm",
            prompt = "Simple halloween outline, spooky and cute, minimalistic",
            filters = setOf(DiscoverFilter.EDITORS_CHOICE, DiscoverFilter.TRENDING),
        ),
    )

    override suspend fun getDiscoverItems(): Result<List<DiscoverItem>> = Result.success(seed)
}
