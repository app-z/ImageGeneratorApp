package com.kmp.imagegeneratorapp.feature.imagegeneration.domain.model

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Хранит последний результат генерации, чтобы передать его на экран Result. */
class GenerationResultStore {
    private val _current = MutableStateFlow<GeneratedImage?>(null)
    val current: StateFlow<GeneratedImage?> = _current.asStateFlow()

    fun set(image: GeneratedImage) {
        _current.value = image
    }

    fun clear() {
        _current.value = null
    }
}
