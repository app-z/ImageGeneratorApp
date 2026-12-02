package com.kmp.imagegeneratorapp.feature.settings.presentation.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.kmp.imagegeneratorapp.core.theme.GeniPicColors
import com.kmp.imagegeneratorapp.core.theme.GeniPicTheme
import com.kmp.imagegeneratorapp.core.ui.GeniPicScaffold
import com.kmp.imagegeneratorapp.core.ui.GeniPicTopBar
import com.kmp.imagegeneratorapp.core.ui.HeaderActionButton
import com.kmp.imagegeneratorapp.core.ui.ObserveAsEvents
import com.kmp.imagegeneratorapp.feature.imagegeneration.data.mlxserver.MlxServerConfig
import com.kmp.imagegeneratorapp.feature.imagegeneration.domain.model.ImageSource
import com.kmp.imagegeneratorapp.feature.settings.presentation.settings.SettingsContract.SettingsEffect
import com.kmp.imagegeneratorapp.feature.settings.presentation.settings.SettingsContract.SettingsEvent
import com.kmp.imagegeneratorapp.feature.settings.presentation.settings.SettingsContract.SettingsUiState
import org.koin.compose.viewmodel.koinViewModel

/** Обёртка экрана "Settings": подписка на стейт + навигация. */
@Composable
fun SettingsRoute(
    viewModel: SettingsViewModel = koinViewModel(),
    onNavigateBack: () -> Unit = {},
) {
    val snackbar = remember { SnackbarHostState() }

    ObserveAsEvents(flow = viewModel.effects) { effect ->
        when (effect) {
            SettingsEffect.NavigateBack -> onNavigateBack()
        }
    }

    val state by viewModel.state.collectAsState()
    GeniPicScaffold(
        snackbarHostState = snackbar,
        topBar = {
            GeniPicTopBar(
                title = "Settings",
                leading = {
                    HeaderActionButton(
                        onClick = { viewModel.onEvent(SettingsEvent.BackClicked) },
                        background = Color.Transparent,
                        contentDescription = "Back",
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = null,
                            tint = GeniPicColors.OnSurface,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                },
            )
        },
    ) { padding ->
        SettingsScreen(
            state = state,
            onEvent = viewModel::onEvent,
            modifier = Modifier.padding(padding),
        )
    }
}

/** Чистая вёрстка экрана "Settings". */
@Composable
fun SettingsScreen(
    state: SettingsUiState,
    onEvent: (SettingsEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 8.dp),
    ) {
        // cloudRuApiKey нужен только для источника Gemini (Cloud.ru); скрыт для ollama / mlx.
        if (state.imageSource == ImageSource.GEMINI) {
            Text(
                text = "cloudRuApiKey",
                style = MaterialTheme.typography.titleMedium,
                color = GeniPicColors.OnSurface,
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = state.cloudRuApiKey,
                onValueChange = { onEvent(SettingsEvent.CloudRuApiKeyChanged(it)) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                label = { Text("cloudRuApiKey") },
                placeholder = { Text("Cloud.ru API key") },
                supportingText = { Text("API-ключ Cloud.ru (Key Secret сервисного аккаунта)") },
            )

            Spacer(Modifier.height(24.dp))
        }

        // IMAGE_MODEL не используется mlx-бэкендом; скрыт при выборе mlx.
        if (state.imageSource != ImageSource.MLX) {
            Text(
                text = "IMAGE_MODEL",
                style = MaterialTheme.typography.titleMedium,
                color = GeniPicColors.OnSurface,
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = state.imageModel,
                onValueChange = { onEvent(SettingsEvent.ImageModelChanged(it)) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                label = { Text("IMAGE_MODEL") },
                placeholder = { Text("Model name") },
                supportingText = { Text("Название модели генерации изображений") },
            )

            Spacer(Modifier.height(24.dp))
        }

        // baseUrl mlx-server показывается только при выборе mlx; над кнопками выбора источника.
        if (state.imageSource == ImageSource.MLX) {
            Text(
                text = "baseUrl",
                style = MaterialTheme.typography.titleMedium,
                color = GeniPicColors.OnSurface,
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = state.mlxServerBaseUrl,
                onValueChange = { onEvent(SettingsEvent.MlxServerBaseUrlChanged(it)) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                label = { Text("baseUrl") },
                placeholder = { Text(MlxServerConfig.DEFAULT_BASE_URL) },
                supportingText = { Text("Базовый URL OpenAI-совместимого API mlx-server") },
            )

            Spacer(Modifier.height(24.dp))
        }

        ImageSourceSelector(
            selected = state.imageSource,
            onSelected = { onEvent(SettingsEvent.ImageSourceChanged(it)) },
        )
    }
}

/** Переключатель источника генерации: Gemini / Ollama / mlx-server. */
@Composable
fun ImageSourceSelector(
    selected: ImageSource,
    onSelected: (ImageSource) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = "Image source",
            style = MaterialTheme.typography.titleMedium,
            color = GeniPicColors.OnSurface,
        )
        Spacer(Modifier.height(8.dp))
        androidx.compose.foundation.layout.Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp),
        ) {
            ImageSource.entries.forEach { source ->
                androidx.compose.material3.FilterChip(
                    selected = selected == source,
                    onClick = { onSelected(source) },
                    label = { Text(source.label) },
                )
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = selected.description,
            style = MaterialTheme.typography.bodySmall,
            color = GeniPicColors.OnSurface,
        )
    }
}

@androidx.compose.ui.tooling.preview.Preview
@Composable
fun SettingsScreenPreview() {
    GeniPicTheme {
        SettingsScreen(state = SettingsUiState(), onEvent = {})
    }
}
