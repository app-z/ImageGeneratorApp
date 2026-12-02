package com.kmp.imagegeneratorapp.feature.imagegeneration.domain.model

/**
 * Выбранный источник генерации изображений (бэкенд).
 *
 * Переключается на экране Settings; значение сохраняется. Не затрагивает
 * реализации бэкендов — только маршрутизацию ([com.kmp.imagegeneratorapp.feature.imagegeneration.data.repository.ImageSourceRouter]).
 */
enum class ImageSource(
    /** Стабильный id для персистентного хранилища. */
    val id: String,
    /** Подпись в UI. */
    val label: String,
    /** Короткое описание. */
    val description: String,
) {
    /** Gemini (облачный, существующий Cloud.ru-совместимый бэкенд; код Gemini не изменён). */
    GEMINI(id = "gemini", label = "Gemini", description = "Облачный Gemini (Cloud.ru)"),

    /** Ollama (локальный Mac, `POST /v1/images/generations`, модель `x/flux2-klein`). */
    OLLAMA(id = "ollama", label = "Ollama", description = "Локальный Ollama (x/flux2-klein)"),

    /** mlx-server (локальный MLX, `POST /v1/images/generations`, `AbstractFramework/z-image-turbo-4bit`). */
    MLX(id = "mlx", label = "mlx-server", description = "Локальный MLX (z-image-turbo-4bit)"),
    ;

    companion object {
        val DEFAULT: ImageSource = GEMINI

        /** Разобрать сохранённый id; неизвестное -> [DEFAULT]. */
        fun fromId(id: String?): ImageSource =
            entries.firstOrNull { it.id == id } ?: DEFAULT
    }
}
