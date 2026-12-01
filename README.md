# GeniPic — Image Generator App (Kotlin Multiplatform)

Приложение для генерации изображений. Дизайн перенесён из Figma-макета
**«Image Generator app UI KIT (Community)»**, раздел **Main Flow** (Login/SignUp не реализованы).

Стек: Kotlin Multiplatform + Compose Multiplatform (Material 3), Clean Architecture + MVVM/MVI,
Koin, Ktor Client + kotlinx.serialization, JetBrains Compose Navigation, Coil 3, Plus Jakarta Sans.

## Скриншот

![Screenshot](img/Screenshot1.png)

![Screenshot](img/Screenshot2.png)

## MainFlow (экраны из макета)

1. **Onboarding** — «Bring your **Ideas** to Life», мозаика, кнопка **Get Started**.
2. **GeniPic / Generate** — поле **Input Prompt**, **Art Style** (No Style / Fantasy / 3D / Artistic),
   **Aspect Ration** (1:1, 16:9, 9:16, 3:2, 4:3, 4:6), кнопка **Generate**; шапка с Add + Notification; нижняя навигация.
3. **Result** — сгенерированное изображение, промпт, кнопка **Downland** (сохранение в галерею) + Share;
   сохранение создаёт уведомление «Image Downloaded».
4. **Notification** — список уведомлений (в т.ч. «Your image has been downloaded to your gallery»).
5. **Discover** — лента (Editor’s Choice / Top picks / Trending), карточки с **Try** (открывает генерацию с промптом).

## Генерация изображений: Cloud.ru

Используется сервис **Cloud.ru Foundation Models**, OpenAI-совместимый endpoint:

- Base URL: `https://foundation-models.api.cloud.ru/v1`
- Эндпоинт: `POST /chat/completions`
- Авторизация: `Authorization: Bearer <API_KEY>`
- **Модель: `google/gemini-3.1-flash-lite-image`** (`AppConfig.IMAGE_MODEL`)
- Полный промпт = пользовательский текст + `Art style: …` + `Aspect ratio: …`.

### Как задать API-ключ

Ключ НЕ хранится в репозитории. Варианты:

1. Переменная окружения `CLOUD_RU_API_KEY` (читается на Android и iOS);
2. `AppConfig.CLOUD_RU_API_KEY` в
   `shared/src/commonMain/kotlin/com/kmp/imagegeneratorapp/core/config/AppConfig.kt`.

Как получить ключ: личный кабинет Cloud.ru → AI Factory → Foundation Models → **API-ключи** →
«Создать ключ» → тип «Сервисный» → сохранить `Key Secret`.
Если ключ не задан, экран генерации показывает предупреждение, а генерация возвращает ошибку
(без скрытия причины).

## Архитектура

```
shared/src/commonMain/kotlin/com/kmp/imagegeneratorapp/
  core/
    config/      # AppConfig, ApiKeyProvider, platformCloudRuApiKey
    di/          # Koin appModule + initKoinAndroid/initKoinIos
    navigation/  # MainFlowRoute
    platform/    # ImageSaver (MediaStore/Photos), ImageSharer (expect/actual)
    theme/       # цвета/типографика из Figma (Plus Jakarta Sans)
    ui/          # GeniPicTopBar/BottomBar/Scaffold, AppIcons
  feature/
    imagegeneration/   # domain + data(Ktor DTO/api/repository)  ← Cloud.ru
      domain/... data/...
    generate/          # экран GeniPic (MVI)
    onboarding/        # экран онбординга
    result/            # экран Result + скачивание
    notifications/     # экран Notification + репозиторий
    discover/          # экран Discover + локальные данные
```

Каждая фича: `<Feature>Contract` (UiState/Event/Effect) + `<Feature>ViewModel` (`StateFlow`, `onEvent`)
+ `<Feature>Route` + `<Feature>Screen`, DI-модуль Koin (см. проектные правила `.opencode/AGENTS.md`
и skills `kmp-feature`, `kmp-ktor-network`, `figma-to-compose`, `kmp-gradle-fix`).

Скачивание в галерею: Android — `MediaStore` (Pictures/GeniPic); iOS — Photos (`NSPhotoLibraryAddUsageDescription`).

## Сборка

```bash
./gradlew assembleDebug                                   # Android
./gradlew :shared:compileKotlinIosSimulatorArm64          # iOS (shared)
./gradlew :shared:testAndroidHostTest                     # unit-тесты (commonTest)
# iOS app: открыть iosApp в Xcode
```

Примечание: внешние модели Cloud.ru передают данные вне инфраструктуры Cloud.ru
(см. «Внешние модели» в документации Cloud.ru).
