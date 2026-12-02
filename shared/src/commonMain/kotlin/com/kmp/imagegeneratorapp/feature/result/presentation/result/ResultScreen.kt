package com.kmp.imagegeneratorapp.feature.result.presentation.result

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kmp.imagegeneratorapp.core.platform.ImageSharer
import com.kmp.imagegeneratorapp.core.theme.GeniPicColors
import com.kmp.imagegeneratorapp.core.ui.AppIcon
import com.kmp.imagegeneratorapp.core.ui.AppIcons
import com.kmp.imagegeneratorapp.core.ui.GeniPicScaffold
import com.kmp.imagegeneratorapp.core.ui.GeniPicTopBar
import com.kmp.imagegeneratorapp.core.ui.HeaderActionButton
import com.kmp.imagegeneratorapp.core.ui.ObserveAsEvents
import com.kmp.imagegeneratorapp.feature.imagegeneration.domain.model.ArtStyle
import com.kmp.imagegeneratorapp.feature.imagegeneration.domain.model.AspectRatio
import com.kmp.imagegeneratorapp.feature.imagegeneration.domain.model.GeneratedImage
import com.kmp.imagegeneratorapp.feature.result.presentation.result.ResultContract.ResultEffect
import com.kmp.imagegeneratorapp.feature.result.presentation.result.ResultContract.ResultEvent
import com.kmp.imagegeneratorapp.feature.result.presentation.result.ResultContract.ResultUiState
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun ResultRoute(
    viewModel: ResultViewModel = koinViewModel(),
    imageSharer: ImageSharer = koinInject(),
    onNavigateBack: () -> Unit,
    onNavigateToNotifications: () -> Unit,
    onNavigateToDiscover: () -> Unit,
    onNavigateToSettings: () -> Unit = {},
    bottomBar: @Composable () -> Unit = {},
) {
    val snackbar = remember { SnackbarHostState() }

    ObserveAsEvents(flow = viewModel.effects) { effect ->
        when (effect) {
            is ResultEffect.ShowMessage -> snackbar.showSnackbar(effect.message)
            is ResultEffect.ShareImage -> imageSharer.shareImage(effect.bytes, effect.fileName, effect.mimeType)
            ResultEffect.NavigateBack -> onNavigateBack()
            ResultEffect.NavigateToNotifications -> onNavigateToNotifications()
            ResultEffect.NavigateToDiscover -> onNavigateToDiscover()
        }
    }

    val state by viewModel.state.collectAsState()
    GeniPicScaffold(
        snackbarHostState = snackbar,
        topBar = {
            GeniPicTopBar(
                title = "Result",
                onAddClick = { onNavigateBack() },
                onNotificationClick = { viewModel.onEvent(ResultEvent.NotificationClicked) },
                onSettingsClick = onNavigateToSettings,
                leading = {
                    HeaderActionButton(
                        onClick = { viewModel.onEvent(ResultEvent.DownloadClicked) },
                        background = GeniPicColors.HeaderButtonBackground,
                        contentDescription = "Download",
                    ) { AppIcon(AppIcons.DownloadSquare, null, tint = GeniPicColors.HeaderButtonContent, size = 18.dp) }
                },
            )
        },
        bottomBar = bottomBar,
    ) { padding ->
        ResultScreen(
            state = state,
            onEvent = viewModel::onEvent,
            modifier = Modifier.padding(padding),
        )
    }
}

/** Чистая вёрстка экрана результата ("Result"). */
@Composable
fun ResultScreen(
    state: ResultUiState,
    onEvent: (ResultEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(8.dp))
        val image = state.image
        if (image != null) {
            GeneratedImageView(image = image, modifier = Modifier.fillMaxWidth())
            PromptBox(text = image.fullPrompt)
            // Фиолетовая кнопка из макета: share-иконка + "Downland".
            // Тап по кнопке — скачивание; тап по иконке share — системный шеринг.
            Box(
                modifier = Modifier
                    .padding(top = 24.dp)
                    .fillMaxWidth()
                    .height(52.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(GeniPicColors.DownloadButton)
                    .then(
                        if (!state.isDownloading) Modifier.clickable { onEvent(ResultEvent.DownloadClicked) } else Modifier
                    ),
                contentAlignment = Alignment.Center,
            ) {
                if (state.isDownloading) {
                    CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp, color = GeniPicColors.DownloadButtonContent)
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clickable { onEvent(ResultEvent.ShareClicked) },
                            contentAlignment = Alignment.Center,
                        ) { AppIcon(AppIcons.Share, "Share", tint = GeniPicColors.DownloadButtonContent, size = 20.dp) }
                        Spacer(Modifier.width(8.dp))
                        // В макете кнопка подписана "Downland"
                        Text("Downland", style = MaterialTheme.typography.labelLarge, color = GeniPicColors.DownloadButtonContent)
                    }
                }
            }
        } else if (state.isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        } else {
            Text(
                text = state.error ?: "No image to show. Generate one first.",
                style = MaterialTheme.typography.bodyMedium,
                color = GeniPicColors.Gray2,
                modifier = Modifier.padding(top = 48.dp),
            )
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun GeneratedImageView(image: GeneratedImage, modifier: Modifier = Modifier) {
    val aspect = when (image.aspectRatio) {
        com.kmp.imagegeneratorapp.feature.imagegeneration.domain.model.AspectRatio.RATIO_1_1 -> 1f
        com.kmp.imagegeneratorapp.feature.imagegeneration.domain.model.AspectRatio.RATIO_16_9 -> 16f / 9f
        com.kmp.imagegeneratorapp.feature.imagegeneration.domain.model.AspectRatio.RATIO_9_16 -> 9f / 16f
        com.kmp.imagegeneratorapp.feature.imagegeneration.domain.model.AspectRatio.RATIO_3_2 -> 3f / 2f
        com.kmp.imagegeneratorapp.feature.imagegeneration.domain.model.AspectRatio.RATIO_4_3 -> 4f / 3f
        com.kmp.imagegeneratorapp.feature.imagegeneration.domain.model.AspectRatio.RATIO_4_6 -> 4f / 6f
    }
    coil3.compose.AsyncImage(
        model = image.bytes,
        contentDescription = image.prompt,
        contentScale = androidx.compose.ui.layout.ContentScale.Crop,
        modifier = modifier
            .aspectRatio(aspect)
            .clip(RoundedCornerShape(30.dp))
            .background(GeniPicColors.Surface),
    )
}

@Composable
private fun PromptBox(text: String) {
    Box(
        modifier = Modifier
            .padding(top = 16.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(13.dp))
            .background(GeniPicColors.InputBackground)
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(listOf(GeniPicColors.InputStrokeStart, GeniPicColors.InputStrokeEnd)),
                shape = RoundedCornerShape(13.dp),
            )
            .padding(16.dp),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall.copy(
                fontWeight = androidx.compose.ui.text.font.FontWeight.Medium,
                fontSize = 13.sp,
            ),
            color = GeniPicColors.OnSurface,
        )
    }
}

@androidx.compose.ui.tooling.preview.Preview
@Composable
fun ResultScreenPreview() {
    com.kmp.imagegeneratorapp.core.theme.GeniPicTheme {
        ResultScreen(
            state = ResultUiState(
                image = GeneratedImage(
                    bytes = byteArrayOf(),
                    prompt = "a cute panda wearing sunglasses",
                    fullPrompt = "a cute panda wearing sunglasses, 3D render, volumetric lighting, octane render",
                    artStyle = ArtStyle.THREE_D,
                    aspectRatio = AspectRatio.DEFAULT,
                    model = "genipic",
                ),
            ),
            onEvent = {},
        )
    }
}
