package com.kmp.imagegeneratorapp.feature.notifications.presentation.notifications

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kmp.imagegeneratorapp.core.theme.GeniPicColors
import com.kmp.imagegeneratorapp.core.ui.AppIcon
import com.kmp.imagegeneratorapp.core.ui.AppIcons
import com.kmp.imagegeneratorapp.core.ui.GeniPicScaffold
import com.kmp.imagegeneratorapp.core.ui.GeniPicTopBar
import com.kmp.imagegeneratorapp.feature.notifications.domain.model.NotificationItem
import com.kmp.imagegeneratorapp.feature.notifications.presentation.notifications.NotificationsContract.NotificationsEffect
import com.kmp.imagegeneratorapp.feature.notifications.presentation.notifications.NotificationsContract.NotificationsEvent
import com.kmp.imagegeneratorapp.feature.notifications.presentation.notifications.NotificationsContract.NotificationsUiState
import kotlinx.coroutines.flow.collectLatest
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun NotificationsRoute(
    viewModel: NotificationsViewModel = koinViewModel(),
    onNavigateToHome: () -> Unit = {},
    onNavigateToNotifications: () -> Unit = {},
    onNavigateToDiscover: () -> Unit = {},
    bottomBar: @Composable () -> Unit = {},
) {
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(viewModel) {
        viewModel.effects.collectLatest { effect ->
            when (effect) {
                NotificationsEffect.NavigateToNotifications -> onNavigateToNotifications()
                NotificationsEffect.NavigateToDiscover -> onNavigateToDiscover()
            }
        }
    }

    val state by viewModel.state.collectAsState()
    GeniPicScaffold(
        snackbarHostState = snackbar,
        topBar = {
            GeniPicTopBar(
                title = "Notification",
                onAddClick = onNavigateToHome,
                onNotificationClick = { viewModel.onEvent(NotificationsEvent.NotificationClicked) },
            )
        },
        bottomBar = bottomBar,
    ) { padding ->
        NotificationsScreen(state = state, onEvent = viewModel::onEvent, modifier = Modifier.padding(padding))
    }
}

/** Чистая вёрстка экрана "Notification". */
@Composable
fun NotificationsScreen(
    state: NotificationsUiState,
    onEvent: (NotificationsEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.fillMaxSize()) {
        when {
            state.isLoading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            state.notifications.isEmpty() -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = "No notifications yet",
                    style = MaterialTheme.typography.bodyMedium,
                    color = GeniPicColors.Gray3,
                )
            }
            else -> LazyColumn(Modifier.fillMaxSize()) {
                items(state.notifications, key = { it.id }) { item ->
                    NotificationRow(item)
                    HorizontalDivider(color = GeniPicColors.Divider, thickness = 1.dp, modifier = Modifier.padding(horizontal = 39.dp))
                }
            }
        }
    }
}

@Composable
private fun NotificationRow(item: NotificationItem) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 39.dp, vertical = 18.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(GeniPicColors.Purple),
            contentAlignment = Alignment.Center,
        ) {
            AppIcon(AppIcons.DownloadSquare, null, tint = androidx.compose.ui.graphics.Color.White, size = 18.dp)
        }
        Spacer(Modifier.width(18.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = item.title,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 13.sp),
                color = GeniPicColors.OnSurface,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = item.message,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                color = GeniPicColors.Caption,
            )
            item.timeAgo?.let {
                Spacer(Modifier.height(2.dp))
                Text(text = it, style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp), color = GeniPicColors.Caption)
            }
        }
    }
}

@androidx.compose.ui.tooling.preview.Preview
@Composable
fun NotificationsScreenPreview() {
    com.kmp.imagegeneratorapp.core.theme.GeniPicTheme {
        NotificationsScreen(state = NotificationsUiState(), onEvent = {})
    }
}
