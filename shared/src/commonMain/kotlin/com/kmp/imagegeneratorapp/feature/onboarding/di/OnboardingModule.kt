package com.kmp.imagegeneratorapp.feature.onboarding.di

import com.kmp.imagegeneratorapp.feature.onboarding.presentation.onboarding.OnboardingViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val onboardingModule = module {
    viewModelOf(::OnboardingViewModel)
}
