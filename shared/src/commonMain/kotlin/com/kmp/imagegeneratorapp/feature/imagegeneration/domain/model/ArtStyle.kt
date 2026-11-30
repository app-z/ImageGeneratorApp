package com.kmp.imagegeneratorapp.feature.imagegeneration.domain.model

/**
 * Художественные стили из макета ("Art Style").
 * [label] — подпись чипа; [promptSuffix] — что добавляется к промпту модели.
 */
enum class ArtStyle(
    val label: String,
    val promptSuffix: String?,
) {
    NO_STYLE(label = "No Style", promptSuffix = null),
    FANTASY(label = "Fantasy", promptSuffix = "fantasy style, magical, vibrant colors"),
    THREE_D(label = "3D", promptSuffix = "3D render, volumetric lighting, octane render"),
    ARTISTIC(label = "Artistic", promptSuffix = "artistic, painterly, expressive brushwork"),
    ;

    /** Ресурс превью стиля (null для "No Style"). */
    val previewDrawable: String?
        get() = when (this) {
            NO_STYLE -> null
            FANTASY -> "style_fantasy"
            THREE_D -> "style_3d"
            ARTISTIC -> "style_artistic"
        }
}
