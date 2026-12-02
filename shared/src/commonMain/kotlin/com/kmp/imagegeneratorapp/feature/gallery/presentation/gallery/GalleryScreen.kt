package com.kmp.imagegeneratorapp.feature.gallery.presentation.gallery

import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.kmp.imagegeneratorapp.core.platform.ImageSharer
import com.kmp.imagegeneratorapp.core.theme.GeniPicColors
import com.kmp.imagegeneratorapp.core.ui.GeniPicScaffold
import com.kmp.imagegeneratorapp.core.ui.GeniPicTopBar
import com.kmp.imagegeneratorapp.core.ui.ObserveAsEvents
import com.kmp.imagegeneratorapp.feature.gallery.domain.model.GalleryItem
import com.kmp.imagegeneratorapp.feature.imagegeneration.domain.model.ArtStyle
import com.kmp.imagegeneratorapp.feature.imagegeneration.domain.model.AspectRatio
import com.kmp.imagegeneratorapp.feature.imagegeneration.domain.model.GeneratedImage
import com.kmp.imagegeneratorapp.feature.gallery.presentation.gallery.GalleryContract.GalleryEffect
import com.kmp.imagegeneratorapp.feature.gallery.presentation.gallery.GalleryContract.GalleryEvent
import com.kmp.imagegeneratorapp.feature.gallery.presentation.gallery.GalleryContract.GalleryUiState
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun GalleryRoute(
    viewModel: GalleryViewModel = koinViewModel(),
    imageSharer: ImageSharer = koinInject(),
    onNavigateToHome: () -> Unit = {},
    onNavigateToNotifications: () -> Unit = {},
    onNavigateToDiscover: () -> Unit = {},
    onNavigateToSettings: () -> Unit = {},
    bottomBar: @Composable () -> Unit = {},
) {
    val snackbar = remember { SnackbarHostState() }

    ObserveAsEvents(flow = viewModel.effects) { effect ->
        when (effect) {
            is GalleryEffect.ShareImage -> imageSharer.shareImage(effect.bytes, effect.fileName, effect.mimeType)
            GalleryEffect.NavigateToNotifications -> onNavigateToNotifications()
            GalleryEffect.NavigateToDiscover -> onNavigateToDiscover()
        }
    }

    val state by viewModel.state.collectAsState()
    GeniPicScaffold(
        snackbarHostState = snackbar,
        topBar = {
            GeniPicTopBar(
                title = "Gallery",
                onAddClick = onNavigateToHome,
                onNotificationClick = { viewModel.onEvent(GalleryEvent.NotificationClicked) },
                onSettingsClick = onNavigateToSettings,
            )
        },
        bottomBar = bottomBar,
    ) { padding ->
        GalleryScreen(state = state, onEvent = viewModel::onEvent, modifier = Modifier.padding(padding))
    }
}

/** Чистая вёрстка экрана "Gallery" (образец дизайна как в экране Discovery). */
@Composable
fun GalleryScreen(
    state: GalleryUiState,
    onEvent: (GalleryEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize()) {
        Spacer(Modifier.height(16.dp))
        when {
            state.isLoading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            state.error != null -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(state.error, color = GeniPicColors.Gray2, style = MaterialTheme.typography.bodyMedium)
            }
            state.items.isEmpty() -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = "No generated images yet",
                    style = MaterialTheme.typography.bodyMedium,
                    color = GeniPicColors.Gray3,
                )
            }
            else -> LazyColumn(
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                items(state.items, key = { it.id }) { item ->
                    GalleryCard(item = item, onShare = { onEvent(GalleryEvent.ShareClicked(item)) })
                }
            }
        }
    }
}

@Composable
private fun GalleryCard(item: GalleryItem, onShare: () -> Unit) {
    val image = item.image
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(16.dp, RoundedCornerShape(15.dp), ambientColor = GeniPicColors.CardShadow, spotColor = GeniPicColors.CardShadow)
            .clip(RoundedCornerShape(15.dp))
            .background(GeniPicColors.CardBackground),
    ) {
        Box(modifier = Modifier.fillMaxWidth().height(146.dp)) {
            AsyncImage(
                model = image.bytes,
                contentDescription = image.prompt,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
        Column(Modifier.padding(16.dp)) {
            Text(text = image.model, style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp), color = GeniPicColors.Caption)
            Row(Modifier.fillMaxWidth().padding(top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = image.prompt,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp, fontWeight = FontWeight.Normal),
                    color = GeniPicColors.OnSurface,
                    modifier = Modifier.weight(1f),
                    maxLines = 2,
                )
                Spacer(Modifier.width(8.dp))
                // Вместо кнопки "Try" — кнопка "Share": системный шеринг изображения.
                Button(
                    onClick = onShare,
                    colors = ButtonDefaults.buttonColors(containerColor = GeniPicColors.Primary, contentColor = Color.White),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                ) { Text("Share", style = MaterialTheme.typography.labelMedium) }
            }
        }
    }
}

@androidx.compose.ui.tooling.preview.Preview
@Composable
fun GalleryScreenPreview() {
    com.kmp.imagegeneratorapp.core.theme.GeniPicTheme {
        GalleryScreen(
            state = GalleryUiState(
                items = listOf(
                    GalleryItem(
                        id = "1",
                        image = GeneratedImage(
                            bytes = byteArrayOf(),
                            prompt = "a cute panda wearing sunglasses",
                            fullPrompt = "a cute panda wearing sunglasses",
                            artStyle = ArtStyle.NO_STYLE,
                            aspectRatio = AspectRatio.DEFAULT,
                            model = "genipic",
                        ),
                    ),
                    GalleryItem(
                        id = "2",
                        image = GeneratedImage(
                            bytes = byteArrayOf(),
                            prompt = "Simple halloween outline, spooky and cute, minimalistic",
                            fullPrompt = "Simple halloween outline, spooky and cute, minimalistic",
                            artStyle = ArtStyle.ARTISTIC,
                            aspectRatio = AspectRatio.RATIO_1_1,
                            model = "genipic",
                        ),
                    ),
                ),
            ),
            onEvent = {},
        )
    }
}
