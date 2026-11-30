package com.kmp.imagegeneratorapp.feature.onboarding.presentation.onboarding

/** Контракт онбординга ("Bring your Ideas to Life"). */
object OnboardingContract {

    data class OnboardingUiState(
        val isLoading: Boolean = false,
        val data: Unit? = null,
        val error: String? = null,
    )

    sealed interface OnboardingEvent {
        data object GetStartedClicked : OnboardingEvent
    }

    sealed interface OnboardingEffect {
        data object NavigateToHome : OnboardingEffect
    }
}
