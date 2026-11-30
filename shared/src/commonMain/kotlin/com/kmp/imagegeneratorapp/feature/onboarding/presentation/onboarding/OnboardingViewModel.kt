package com.kmp.imagegeneratorapp.feature.onboarding.presentation.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kmp.imagegeneratorapp.feature.onboarding.presentation.onboarding.OnboardingContract.OnboardingEffect
import com.kmp.imagegeneratorapp.feature.onboarding.presentation.onboarding.OnboardingContract.OnboardingEvent
import com.kmp.imagegeneratorapp.feature.onboarding.presentation.onboarding.OnboardingContract.OnboardingUiState
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class OnboardingViewModel : ViewModel() {

    private val _state = MutableStateFlow(OnboardingUiState())
    val state: StateFlow<OnboardingUiState> = _state.asStateFlow()

    private val _effects = MutableSharedFlow<OnboardingEffect>(extraBufferCapacity = 16)
    val effects: SharedFlow<OnboardingEffect> = _effects.asSharedFlow()

    fun onEvent(event: OnboardingEvent) {
        when (event) {
            OnboardingEvent.GetStartedClicked -> viewModelScope.launch {
                _effects.emit(OnboardingEffect.NavigateToHome)
            }
        }
    }
}
