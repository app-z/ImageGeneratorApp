package com.kmp.imagegeneratorapp.feature.imagegeneration.domain.model

/** Соотношения сторон из макета ("Aspect Ration" в дизайне). */
enum class AspectRatio(val label: String) {
    RATIO_1_1("1:1"),
    RATIO_16_9("16:9"),
    RATIO_9_16("9:16"),
    RATIO_3_2("3:2"),
    RATIO_4_3("4:3"),
    RATIO_4_6("4:6"),
    ;

    companion object {
        val DEFAULT = RATIO_1_1
    }
}
