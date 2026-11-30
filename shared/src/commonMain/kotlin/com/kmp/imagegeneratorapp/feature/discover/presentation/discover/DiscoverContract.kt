package com.kmp.imagegeneratorapp.feature.discover.presentation.discover

import com.kmp.imagegeneratorapp.feature.discover.domain.model.DiscoverFilter
import com.kmp.imagegeneratorapp.feature.discover.domain.model.DiscoverItem

/** Контракт экрана "Discover". */
object DiscoverContract {

    data class DiscoverUiState(
        val isLoading: Boolean = false,
        val items: List<DiscoverItem> = emptyList(),
        val selectedFilter: DiscoverFilter = DiscoverFilter.EDITORS_CHOICE,
        val error: String? = null,
    ) {
        val filteredItems: List<DiscoverItem>
            get() = items.filter { selectedFilter in it.filters }
    }

    sealed interface DiscoverEvent {
        data class FilterSelected(val filter: DiscoverFilter) : DiscoverEvent
        data class TryClicked(val item: DiscoverItem) : DiscoverEvent
        data object NotificationClicked : DiscoverEvent
        data object DiscoverClicked : DiscoverEvent
    }

    sealed interface DiscoverEffect {
        /** Открыть генерацию с предзаполненным промптом ("Try"). */
        data class NavigateToHomeWithPrompt(val prompt: String) : DiscoverEffect
        data object NavigateToNotifications : DiscoverEffect
        data object NavigateToDiscover : DiscoverEffect
    }
}
