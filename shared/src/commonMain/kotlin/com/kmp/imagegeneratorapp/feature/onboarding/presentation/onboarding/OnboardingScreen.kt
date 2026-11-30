package com.kmp.imagegeneratorapp.feature.onboarding.presentation.onboarding

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.kmp.imagegeneratorapp.core.theme.GeniPicColors
import com.kmp.imagegeneratorapp.core.ui.AppIcon
import com.kmp.imagegeneratorapp.core.ui.AppIcons
import com.kmp.imagegeneratorapp.feature.onboarding.presentation.onboarding.OnboardingContract.OnboardingEffect
import com.kmp.imagegeneratorapp.feature.onboarding.presentation.onboarding.OnboardingContract.OnboardingEvent
import com.kmp.imagegeneratorapp.feature.onboarding.presentation.onboarding.OnboardingContract.OnboardingUiState
import imagegeneratorapp.shared.generated.resources.Res
import imagegeneratorapp.shared.generated.resources.onb_01
import imagegeneratorapp.shared.generated.resources.onb_02
import imagegeneratorapp.shared.generated.resources.onb_03
import imagegeneratorapp.shared.generated.resources.onb_04
import imagegeneratorapp.shared.generated.resources.onb_05
import imagegeneratorapp.shared.generated.resources.onb_06
import imagegeneratorapp.shared.generated.resources.onb_07
import imagegeneratorapp.shared.generated.resources.onb_08
import imagegeneratorapp.shared.generated.resources.onb_09
import imagegeneratorapp.shared.generated.resources.onb_10
import imagegeneratorapp.shared.generated.resources.onb_11
import imagegeneratorapp.shared.generated.resources.onb_12
import kotlinx.coroutines.flow.collectLatest
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun OnboardingRoute(
    viewModel: OnboardingViewModel = koinViewModel(),
    onNavigateToHome: () -> Unit,
) {
    LaunchedEffect(viewModel) {
        viewModel.effects.collectLatest { effect ->
            when (effect) {
                OnboardingEffect.NavigateToHome -> onNavigateToHome()
            }
        }
    }
    val state by viewModel.state.collectAsState()
    OnboardingScreen(state = state, onEvent = viewModel::onEvent)
}

/** Чистая вёрстка онбординга. */
@Composable
fun OnboardingScreen(
    state: OnboardingUiState,
    onEvent: (OnboardingEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val tiles = remember {
        listOf(
            Res.drawable.onb_01, Res.drawable.onb_02, Res.drawable.onb_03,
            Res.drawable.onb_04, Res.drawable.onb_05, Res.drawable.onb_06,
            Res.drawable.onb_07, Res.drawable.onb_08, Res.drawable.onb_09,
            Res.drawable.onb_10, Res.drawable.onb_11, Res.drawable.onb_12,
        )
    }

    Box(modifier = modifier.fillMaxSize().background(GeniPicColors.OnboardingBackground).statusBarsPadding()) {
        Column(Modifier.fillMaxSize()) {
            Spacer(Modifier.height(72.dp))
            // "Bring your Ideas to Life", слово "Ideas" розовым
            Text(
                text = buildAnnotatedString {
                    append("Bring your ")
                    withStyle(SpanStyle(color = GeniPicColors.OnboardingHighlight)) { append("Ideas") }
                    append(" to Life")
                },
                style = MaterialTheme.typography.displayLarge.copy(textAlign = TextAlign.Center),
                color = GeniPicColors.OnSurface,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 40.dp),
            )
            Spacer(Modifier.height(28.dp))
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                modifier = Modifier.fillMaxWidth().weight(1f),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                userScrollEnabled = false,
            ) {
                items(tiles) { drawable ->
                    Image(
                        painter = painterResource(drawable),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(113.31f / 164.67f)
                            .clip(RoundedCornerShape(12.dp)),
                    )
                }
            }
        }

        // Нижний градиент + кнопка
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(200.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(GeniPicColors.GradientFadeStart, GeniPicColors.GradientPurpleEnd)
                    )
                ),
        ) {
            Button(
                onClick = { onEvent(OnboardingEvent.GetStartedClicked) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = GeniPicColors.Primary,
                    contentColor = GeniPicColors.OnPrimary,
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 36.dp, vertical = 28.dp)
                    .fillMaxWidth()
                    .height(51.dp),
            ) {
                Text(
                    text = "Get Started",
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.padding(end = 4.dp),
                )
                AppIcon(AppIcons.Forward, contentDescription = null, tint = GeniPicColors.OnPrimary, size = 20.dp)
            }
        }
    }
}

@androidx.compose.ui.tooling.preview.Preview
@Composable
fun OnboardingScreenPreview() {
    com.kmp.imagegeneratorapp.core.theme.GeniPicTheme {
        OnboardingScreen(state = OnboardingUiState(), onEvent = {})
    }
}
