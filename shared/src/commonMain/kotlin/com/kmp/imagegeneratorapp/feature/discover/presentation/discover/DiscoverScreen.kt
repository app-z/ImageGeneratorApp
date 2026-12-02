package com.kmp.imagegeneratorapp.feature.discover.presentation.discover

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kmp.imagegeneratorapp.core.theme.GeniPicColors
import com.kmp.imagegeneratorapp.core.ui.GeniPicScaffold
import com.kmp.imagegeneratorapp.core.ui.GeniPicTopBar
import com.kmp.imagegeneratorapp.core.ui.ObserveAsEvents
import com.kmp.imagegeneratorapp.feature.discover.domain.model.DiscoverFilter
import com.kmp.imagegeneratorapp.feature.discover.domain.model.DiscoverItem
import com.kmp.imagegeneratorapp.feature.discover.presentation.discover.DiscoverContract.DiscoverEffect
import com.kmp.imagegeneratorapp.feature.discover.presentation.discover.DiscoverContract.DiscoverEvent
import com.kmp.imagegeneratorapp.feature.discover.presentation.discover.DiscoverContract.DiscoverUiState
import imagegeneratorapp.shared.generated.resources.Res
import imagegeneratorapp.shared.generated.resources.discover_1
import imagegeneratorapp.shared.generated.resources.discover_2
import imagegeneratorapp.shared.generated.resources.discover_3
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun DiscoverRoute(
    viewModel: DiscoverViewModel = koinViewModel(),
    onNavigateToHomeWithPrompt: (String) -> Unit,
    onNavigateToHome: () -> Unit = {},
    onNavigateToNotifications: () -> Unit,
    onNavigateToDiscover: () -> Unit = {},
    onNavigateToSettings: () -> Unit = {},
    bottomBar: @Composable () -> Unit = {},
) {
    val snackbar = remember { SnackbarHostState() }

    ObserveAsEvents(flow = viewModel.effects) { effect ->
        when (effect) {
            is DiscoverEffect.NavigateToHomeWithPrompt -> onNavigateToHomeWithPrompt(effect.prompt)
            DiscoverEffect.NavigateToNotifications -> onNavigateToNotifications()
            DiscoverEffect.NavigateToDiscover -> onNavigateToDiscover()
        }
    }

    val state by viewModel.state.collectAsState()
    GeniPicScaffold(
        snackbarHostState = snackbar,
        topBar = {
            GeniPicTopBar(
                title = "Discover",
                onAddClick = onNavigateToHome,
                onNotificationClick = { viewModel.onEvent(DiscoverEvent.NotificationClicked) },
                onSettingsClick = onNavigateToSettings,
            )
        },
        bottomBar = bottomBar,
    ) { padding ->
        DiscoverScreen(state = state, onEvent = viewModel::onEvent, modifier = Modifier.padding(padding))
    }
}

/** Чистая вёрстка экрана "Discover". */
@Composable
fun DiscoverScreen(
    state: DiscoverUiState,
    onEvent: (DiscoverEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize()) {
        // Чипы фильтров из макета
        LazyRow(
            modifier = Modifier.padding(top = 8.dp),
            contentPadding = PaddingValues(horizontal = 18.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(DiscoverFilter.entries) { filter ->
                val selected = filter == state.selectedFilter
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (selected) GeniPicColors.Purple else GeniPicColors.ChipUnselected)
                        .clickable { onEvent(DiscoverEvent.FilterSelected(filter)) }
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                ) {
                    Text(
                        text = filter.label,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (selected) androidx.compose.ui.graphics.Color.White else GeniPicColors.Gray2,
                    )
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        when {
            state.isLoading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            state.error != null -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(state.error, color = GeniPicColors.Gray2, style = MaterialTheme.typography.bodyMedium)
            }
            else -> LazyColumn(
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                items(state.filteredItems, key = { it.id }) { item ->
                    DiscoverCard(item = item, onTry = { onEvent(DiscoverEvent.TryClicked(item)) })
                }
            }
        }
    }
}

@Composable
private fun DiscoverCard(item: DiscoverItem, onTry: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(16.dp, RoundedCornerShape(15.dp), ambientColor = GeniPicColors.CardShadow, spotColor = GeniPicColors.CardShadow)
            .clip(RoundedCornerShape(15.dp))
            .background(GeniPicColors.CardBackground),
    ) {
        Box(modifier = Modifier.fillMaxWidth().height(146.dp)) {
            Image(
                painter = painterResource(discoverDrawable(item.imageDrawable)),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
        Column(Modifier.padding(16.dp)) {
            Text(text = item.author, style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp), color = GeniPicColors.Caption)
            Row(Modifier.fillMaxWidth().padding(top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = item.prompt,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp, fontWeight = FontWeight.Normal),
                    color = GeniPicColors.OnSurface,
                    modifier = Modifier.weight(1f),
                    maxLines = 2,
                )
                Spacer(Modifier.width(8.dp))
                Button(
                    onClick = onTry,
                    colors = ButtonDefaults.buttonColors(containerColor = GeniPicColors.Primary, contentColor = androidx.compose.ui.graphics.Color.White),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                ) { Text("Try", style = MaterialTheme.typography.labelMedium) }
            }
        }
    }
}

private fun discoverDrawable(name: String) = when (name) {
    "discover_1" -> Res.drawable.discover_1
    "discover_2" -> Res.drawable.discover_2
    "discover_3" -> Res.drawable.discover_3
    else -> Res.drawable.discover_1
}

@androidx.compose.ui.tooling.preview.Preview
@Composable
fun DiscoverScreenPreview() {
    com.kmp.imagegeneratorapp.core.theme.GeniPicTheme {
        DiscoverScreen(
            state = DiscoverUiState(
                items = listOf(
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
                ),
            ),
            onEvent = {},
        )
    }
}
