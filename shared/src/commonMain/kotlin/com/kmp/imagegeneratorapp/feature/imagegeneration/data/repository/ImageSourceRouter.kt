package com.kmp.imagegeneratorapp.feature.imagegeneration.data.repository

import com.kmp.imagegeneratorapp.feature.imagegeneration.domain.model.GeneratedImage
import com.kmp.imagegeneratorapp.feature.imagegeneration.domain.model.ImageGenerationRequest
import com.kmp.imagegeneratorapp.feature.imagegeneration.domain.model.ImageSource
import com.kmp.imagegeneratorapp.feature.imagegeneration.domain.repository.ImageRepository
import com.kmp.imagegeneratorapp.feature.settings.domain.repository.SettingsRepository
import kotlinx.coroutines.CancellationException

/**
 * Маршрутизатор [ImageRepository]: делегирует выбранному источнику.
 *
 * Реализации бэкендов не изменяются:
 *  - Gemini — существующий [ImageRepositoryImpl] (код Gemini не трогаем);
 *  - Ollama — [com.kmp.imagegeneratorapp.feature.imagegeneration.data.ollama.OllamaImageRepository];
 *  - mlx-server — [com.kmp.imagegeneratorapp.feature.imagegeneration.data.mlxserver.MlxServerImageRepository].
 *
 * Источник читается **на момент запроса** из [SettingsRepository.imageSource],
 * поэтому переключение в Settings применяется сразу к следующей генерации.
 */
class ImageSourceRouter(
    private val settingsRepository: SettingsRepository,
    private val gemini: ImageRepository,
    private val ollama: ImageRepository,
    private val mlxServer: ImageRepository,
) : ImageRepository {

    override suspend fun generateImage(request: ImageGenerationRequest): Result<GeneratedImage> {
        val repository = when (settingsRepository.imageSource.value) {
            ImageSource.GEMINI -> gemini
            ImageSource.OLLAMA -> ollama
            ImageSource.MLX -> mlxServer
        }
        return try {
            repository.generateImage(request)
        } catch (e: CancellationException) {
            throw e
        }
        // Контракт ImageRepository: ошибки возвращаются как Result.failure; защита от нестандартных реализаций.
        catch (e: Exception) {
            Result.failure(e)
        }
    }
}
