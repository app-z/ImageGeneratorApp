package com.kmp.imagegeneratorapp.feature.generate.presentation.generate

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.kmp.imagegeneratorapp.core.theme.GeniPicColors
import com.kmp.imagegeneratorapp.core.ui.AppIcon
import com.kmp.imagegeneratorapp.core.ui.AppIcons
import com.kmp.imagegeneratorapp.core.ui.GeniPicBottomBar
import com.kmp.imagegeneratorapp.core.ui.BottomNavItem
import com.kmp.imagegeneratorapp.core.ui.GeniPicScaffold
import com.kmp.imagegeneratorapp.core.ui.GeniPicTopBar
import com.kmp.imagegeneratorapp.core.ui.ObserveAsEvents
import com.kmp.imagegeneratorapp.feature.generate.presentation.generate.GenerateContract.GenerateEffect
import com.kmp.imagegeneratorapp.feature.generate.presentation.generate.GenerateContract.GenerateEvent
import com.kmp.imagegeneratorapp.feature.generate.presentation.generate.GenerateContract.GenerateUiState
import com.kmp.imagegeneratorapp.feature.imagegeneration.domain.model.ArtStyle
import com.kmp.imagegeneratorapp.feature.imagegeneration.domain.model.AspectRatio
import imagegeneratorapp.shared.generated.resources.Res
import imagegeneratorapp.shared.generated.resources.style_3d
import imagegeneratorapp.shared.generated.resources.style_artistic
import imagegeneratorapp.shared.generated.resources.style_fantasy
import kotlinx.coroutines.flow.collectLatest
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun GenerateRoute(
    viewModel: GenerateViewModel = koinViewModel(),
    initialPrompt: String? = null,
    onNavigateToResult: () -> Unit,
    onNavigateToNotifications: () -> Unit,
    onNavigateToDiscover: () -> Unit,
    onNavigateToSettings: () -> Unit = {},
    bottomBar: @Composable () -> Unit = {},
) {
    val snackbar = remember { SnackbarHostState() }

    ObserveAsEvents(flow = viewModel.effects) { effect ->
        when (effect) {
            GenerateEffect.NavigateToResult -> onNavigateToResult()
            GenerateEffect.NavigateToNotifications -> onNavigateToNotifications()
            GenerateEffect.NavigateToDiscover -> onNavigateToDiscover()
            is GenerateEffect.ShowError -> snackbar.showSnackbar(effect.message)
        }
    }

    LaunchedEffect(initialPrompt) {
        if (!initialPrompt.isNullOrBlank()) {
            viewModel.onEvent(GenerateEvent.PromptChanged(initialPrompt))
        }
    }

    val state by viewModel.state.collectAsState()
    GeniPicScaffold(
        snackbarHostState = snackbar,
        topBar = {
            GeniPicTopBar(
                title = "GeniPic",
                onAddClick = { viewModel.onEvent(GenerateEvent.AddClicked) },
                onNotificationClick = { viewModel.onEvent(GenerateEvent.NotificationClicked) },
                onSettingsClick = onNavigateToSettings,
            )
        },
        bottomBar = bottomBar,
    ) { padding ->
        GenerateScreen(
            state = state,
            onEvent = viewModel::onEvent,
            modifier = Modifier.padding(padding),
        )
    }
}

/** Чистая вёрстка экрана генерации ("GeniPic"). */
@Composable
fun GenerateScreen(
    state: GenerateUiState,
    onEvent: (GenerateEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp),
    ) {
        Spacer(Modifier.height(8.dp))

        if (state.apiKeyMissing) {
            ApiKeyWarning()
            Spacer(Modifier.height(12.dp))
        }

        // ---- Input Prompt ----
        Text(
            text = "Input Prompt",
            style = MaterialTheme.typography.titleLarge,
            color = GeniPicColors.OnSurface,
        )
        Box(
            modifier = Modifier
                .padding(top = 12.dp)
                .fillMaxWidth()
                .defaultMinSize(minHeight = 120.dp)
                .clip(RoundedCornerShape(13.dp))
                .background(GeniPicColors.InputBackground)
                .border(
                    width = 1.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(GeniPicColors.InputStrokeStart, GeniPicColors.InputStrokeEnd)
                    ),
                    shape = RoundedCornerShape(13.dp),
                )
                .padding(12.dp),
        ) {
            Column {
                OutlinedTextField(
                    value = state.prompt,
                    onValueChange = { onEvent(GenerateEvent.PromptChanged(it)) },
                    placeholder = {
                        Text(
                            text = "Describe what you want to create…",
                            style = MaterialTheme.typography.bodyMedium,
                            color = GeniPicColors.Placeholder,
                        )
                    },
                    modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 96.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent,
                        disabledBorderColor = Color.Transparent,
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                    ),
                    textStyle = MaterialTheme.typography.bodyMedium,
                )
                AppIcon(
                    icon = AppIcons.NoStyle,
                    contentDescription = null,
                    tint = Color.Unspecified,
                    size = 18.dp,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
        }

        // ---- Art Style ----
        Text(
            text = "Art Style",
            style = MaterialTheme.typography.titleLarge,
            color = GeniPicColors.OnSurface,
            modifier = Modifier.padding(top = 20.dp),
        )
        ArtStyleSelector(
            selected = state.artStyle,
            onSelected = { onEvent(GenerateEvent.ArtStyleSelected(it)) },
        )

        // ---- Aspect Ration (как в макете) ----
        Text(
            text = "Aspect Ration",
            style = MaterialTheme.typography.titleLarge,
            color = GeniPicColors.OnSurface,
            modifier = Modifier.padding(top = 20.dp),
        )
        AspectRatioSelector(
            selected = state.aspectRatio,
            onSelected = { onEvent(GenerateEvent.AspectRatioSelected(it)) },
        )

        // ---- Generate ----
        Button(
            onClick = { onEvent(GenerateEvent.GenerateClicked) },
            enabled = state.canGenerate,
            colors = ButtonDefaults.buttonColors(
                containerColor = GeniPicColors.GenerateButton,
                contentColor = GeniPicColors.GenerateButtonContent,
                disabledContainerColor = GeniPicColors.GenerateButton.copy(alpha = 0.5f),
                disabledContentColor = GeniPicColors.GenerateButtonContent,
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .padding(top = 24.dp)
                .fillMaxWidth()
                .height(52.dp),
        ) {
            if (state.isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp,
                    color = GeniPicColors.GenerateButtonContent,
                )
                Spacer(Modifier.width(12.dp))
                Text("Generating…", style = MaterialTheme.typography.labelLarge)
            } else {
                Text("Generate", style = MaterialTheme.typography.labelLarge)
            }
        }

        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun ArtStyleSelector(selected: ArtStyle, onSelected: (ArtStyle) -> Unit) {
    val styles = remember { ArtStyle.entries }
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        styles.forEach { style ->
            val isSelected = style == selected
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    modifier = Modifier
                        .size(94.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(GeniPicColors.InputBackground)
                        .border(
                            width = if (isSelected) 2.dp else 1.dp,
                            brush = Brush.linearGradient(
                                colors = if (isSelected)
                                    listOf(GeniPicColors.Purple, GeniPicColors.Purple)
                                else
                                    listOf(GeniPicColors.InputStrokeStart, GeniPicColors.InputStrokeEnd)
                            ),
                            shape = RoundedCornerShape(13.dp),
                        )
                        .clickable { onSelected(style) },
                    contentAlignment = Alignment.Center,
                ) {
                    when (style) {
                        ArtStyle.NO_STYLE -> AppIcon(AppIcons.NoStyle, null, tint = Color.Unspecified, size = 24.dp)
                        ArtStyle.FANTASY -> StylePreview(Res.drawable.style_fantasy)
                        ArtStyle.THREE_D -> StylePreview(Res.drawable.style_3d)
                        ArtStyle.ARTISTIC -> StylePreview(Res.drawable.style_artistic)
                    }
                }
                Text(
                    text = style.label,
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.Medium),
                    color = GeniPicColors.OnSurface,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }
        }
    }
}

@Composable
private fun StylePreview(drawable: org.jetbrains.compose.resources.DrawableResource) {
    Image(
        painter = painterResource(drawable),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(13.dp)),
    )
}

@Composable
private fun AspectRatioSelector(selected: AspectRatio, onSelected: (AspectRatio) -> Unit) {
    LazyRow(
        modifier = Modifier.padding(top = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(end = 8.dp),
    ) {
        items(AspectRatio.entries) { ratio ->
            val isSelected = ratio == selected
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (isSelected) GeniPicColors.ChipSelected else GeniPicColors.ChipUnselected)
                    .clickable { onSelected(ratio) }
                    .padding(horizontal = 16.dp, vertical = 8.dp),
            ) {
                Text(
                    text = ratio.label,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (isSelected) GeniPicColors.ChipSelectedContent else GeniPicColors.ChipUnselectedContent,
                )
            }
        }
    }
}

@Composable
private fun ApiKeyWarning() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(GeniPicColors.Primary.copy(alpha = 0.1f))
            .padding(12.dp),
    ) {
        Text(
            text = "Cloud.ru API key is not set. Open Settings to set cloudRuApiKey, or provide CLOUD_RU_API_KEY.",
            style = MaterialTheme.typography.bodySmall,
            color = GeniPicColors.Gray1,
        )
    }
}

@androidx.compose.ui.tooling.preview.Preview
@Composable
fun GenerateScreenPreview() {
    com.kmp.imagegeneratorapp.core.theme.GeniPicTheme {
        GenerateScreen(state = GenerateUiState(prompt = "a cute panda wearing sunglasses"), onEvent = {})
    }
}
