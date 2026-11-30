package com.kmp.imagegeneratorapp.feature.discover.domain.model

enum class DiscoverFilter(val label: String) {
    EDITORS_CHOICE("Editor’s Choice"),
    TOP_PICKS("Top picks"),
    TRENDING("Trending"),
}

/** Карточка экрана Discover. [imageDrawable] — имя ресурса composeResources. */
data class DiscoverItem(
    val id: String,
    val imageDrawable: String,
    val author: String,
    val prompt: String,
    val filters: Set<DiscoverFilter> = setOf(DiscoverFilter.TRENDING),
)
