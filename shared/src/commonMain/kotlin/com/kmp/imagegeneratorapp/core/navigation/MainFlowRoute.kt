package com.kmp.imagegeneratorapp.core.navigation

import io.ktor.http.encodeURLQueryComponent

/** Маршруты MainFlow (без Login/SignUp). */
object MainFlowRoute {
    const val ONBOARDING = "onboarding"
    const val HOME = "home"
    const val RESULT = "result"
    const val NOTIFICATIONS = "notifications"
    const val DISCOVER = "discover"
    const val GALLERY = "gallery"
    const val SETTINGS = "settings"

    const val HOME_PROMPT_ARG = "prompt"

    fun homeWithPrompt(prompt: String): String =
        "$HOME?$HOME_PROMPT_ARG=${prompt.encodeURLQueryComponent()}"
}
