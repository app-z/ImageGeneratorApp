package com.kmp.imagegeneratorapp

import androidx.compose.ui.window.ComposeUIViewController
import com.kmp.imagegeneratorapp.core.di.initKoinIos

fun MainViewController() = run {
    initKoinIos()
    ComposeUIViewController { App() }
}
