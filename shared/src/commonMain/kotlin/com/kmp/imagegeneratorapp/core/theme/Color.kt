package com.kmp.imagegeneratorapp.core.theme

import androidx.compose.ui.graphics.Color

/**
 * Дизайн-токены цветов, снятые с макета "Image Generator app UI KIT" (Figma).
 */
object GeniPicColors {
    // Основные цвета бренда
    val Primary = Color(0xFFF72585)          // Magenta
    val Purple = Color(0xFF7209B7)           // Purple (вторичный акцент)
    val OnPrimary = Color(0xFFFFFFFF)
    val OnPurple = Color(0xFFFFFFFF)

    // Фоны
    val Background = Color(0xFFF1F8FF)       // Фон экранов
    val Surface = Color(0xFFFFFFFF)
    val OnboardingBackground = Color(0xFFFFFFFF)
    val OnSurface = Color(0xFF000000)

    // Нейтральные
    val Gray1 = Color(0xFF333333)
    val Gray2 = Color(0xFF4F4F4F)
    val Gray3 = Color(0xFF828282)
    val Gray4 = Color(0xFF848484)
    val Gray5 = Color(0xFFE0E0E0)
    val Gray6 = Color(0xFFDFDFDF)
    val Divider = Color(0xFFDFDFDF)
    val Caption = Color(0xFF848484)

    // Градиенты из макета
    val GradientPrimary = Color(0xFFF72585)          // rgba(247, 37, 133, 1)
    val GradientSecondary = Color(0x470A0950)        // rgba(10, 9, 80, 0.28)
    val GradientPurpleEnd = Color(0xFF7209B7)        // rgba(114, 9, 183, 1)
    val GradientFadeStart = Color(0x00D9D9D9)        // rgba(217, 217, 217, 0)

    // Стиль поля ввода: обводка linear-gradient(171deg, Primary 0%, rgba(10,9,80,0.28) 100%)
    val InputStrokeStart = Color(0xFFF72585)
    val InputStrokeEnd = Color(0x470A0950)

    // Поле ввода
    val InputBackground = Color(0xFFFFFFFF)
    val Placeholder = Color(0xFF848484)

    // Чипы (art style / aspect ratio)
    val ChipSelected = Purple
    val ChipSelectedContent = Color(0xFFFFFFFF)
    val ChipUnselected = Color(0xFFE0E0E0)
    val ChipUnselectedContent = Gray1

    // Кнопки в шапке
    val HeaderButtonBackground = Purple
    val HeaderButtonContent = Color(0xFFFFFFFF)

    // Нижняя навигация
    val NavBackground = Color(0xFFFFFFFF)
    val NavActive = Primary
    val NavInactive = Color(0xFF2F3236)
    val NavActiveContainer = Primary

    // Карточки (Discover)
    val CardBackground = Color(0xFFFFFFFF)
    val CardShadow = Color(0x40D6D1D1)      // rgba(214, 209, 209, 0.25)
    val BadgeBackground = Primary

    // Кнопка "Generate"
    val GenerateButton = Purple
    val GenerateButtonContent = Color(0xFFFFFFFF)

    // Кнопка "Download"
    val DownloadButton = Purple
    val DownloadButtonContent = Color(0xFFFFFFFF)

    // Прочее
    val Icon = Color(0xFF2F3236)
    val OnboardingHighlight = Primary      // Слово "Ideas" в заголовке
}
