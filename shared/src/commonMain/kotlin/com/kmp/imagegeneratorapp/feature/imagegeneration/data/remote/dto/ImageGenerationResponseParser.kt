package com.kmp.imagegeneratorapp.feature.imagegeneration.data.remote.dto

import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull

/**
 * Толерантное извлечение сгенерированного изображения из ответа
 * OpenAI-совместимого `/chat/completions` (включая Gemini image-модели Cloud.ru).
 *
 * Поддерживаемые варианты ответа:
 * - `message.images[].image_url.url` (OpenRouter-стиль);
 * - `message.images[].b64_json`;
 * - `content` как массив частей `{type:"image_url", image_url:{url}}`, `{type:"image",...}`,
 *   `{inline_data|inlineData:{mime_type|mimeType, data}}` (Gemini-стиль);
 * - `content` как строка с data-URI, markdown-картинкой `![...](...)` или ссылкой на http(s)-картинку;
 * - `content` как чистая base64-строка изображения.
 */
object ImageGenerationResponseParser {

    private val dataUriRegex =
        Regex("""data:([a-zA-Z0-9.+\-]+/[a-zA-Z0-9.+\-]+);base64,([A-Za-z0-9+/=\s]+)""")
    private val markdownImageRegex =
        Regex("""!\[[^\]]*]\(\s*(<[^>]+>|[^)\s]+)[^)]*\)""")
    private val httpImageRegex =
        Regex("""https?://[^\s)"'<>]+\.(png|jpe?g|webp|gif|bmp)([?#][^\s)"'<>]*)?""", RegexOption.IGNORE_CASE)

    private val base64ImagePrefixes = listOf(
        "iVBORw0KGgo", // PNG
        "/9j/",        // JPEG
        "R0lGOD",      // GIF
        "UklGR",       // WEBP
        "Qk0",         // BMP
    )

    fun extractImages(response: ChatCompletionResponseDto): List<ExtractedImage> {
        val result = mutableListOf<ExtractedImage>()
        for (choice in response.choices) {
            val message = choice.message ?: continue
            // 1) message.images
            for (image in message.images) {
                image.toDomain()?.let { result += it }
            }
            // 2) message.content
            message.content?.let { content -> extractFromContent(content, result) }
        }
        return result
    }

    fun extractText(response: ChatCompletionResponseDto): String? {
        val sb = StringBuilder()
        for (choice in response.choices) {
            val content = choice.message?.content ?: continue
            when (content) {
                is JsonPrimitive -> content.contentOrNull?.let { if (!looksLikeImage(it)) sb.append(it).append('\n') }
                is JsonArray -> content.forEach { part ->
                    if (part is JsonObject) {
                        val type = (part["type"] as? JsonPrimitive)?.contentOrNull
                        if (type == null || type == "text" || type == "output_text") {
                            ((part["text"] as? JsonPrimitive)?.contentOrNull
                                ?: (part["content"] as? JsonPrimitive)?.contentOrNull)
                                ?.let { sb.append(it).append('\n') }
                        }
                    } else if (part is JsonPrimitive) {
                        part.contentOrNull?.let { if (!looksLikeImage(it)) sb.append(it).append('\n') }
                    }
                }
                else -> Unit
            }
        }
        return sb.toString().trim().takeIf { it.isNotEmpty() }
    }

    private fun extractFromContent(content: JsonElement, out: MutableList<ExtractedImage>) {
        when (content) {
            is JsonPrimitive -> content.contentOrNull?.let { extractFromString(it, out) }
            is JsonArray -> content.forEach { part -> if (part is JsonObject) extractFromPart(part, out) else if (part is JsonPrimitive) part.contentOrNull?.let { extractFromString(it, out) } }
            is JsonObject -> extractFromPart(content, out)
        }
    }

    private fun extractFromPart(part: JsonObject, out: MutableList<ExtractedImage>) {
        // image_url: {url} | image_url: "..."
        when (val imageUrl = part["image_url"] ?: part["imageUrl"]) {
            is JsonObject -> (imageUrl["url"] as? JsonPrimitive)?.contentOrNull?.takeIf { it.isNotBlank() }
                ?.let { url ->
                    val explicit = (imageUrl["mime_type"] as? JsonPrimitive)?.contentOrNull ?: (imageUrl["mimeType"] as? JsonPrimitive)?.contentOrNull
                    out += ExtractedImage(url, explicit ?: mimeFromDataUri(url))
                }
            is JsonPrimitive -> imageUrl.contentOrNull?.takeIf { it.isNotBlank() }?.let { out += ExtractedImage(it, mimeFromDataUri(it)) }
            else -> Unit
        }
        // прямые url / b64
        ((part["url"] as? JsonPrimitive)?.contentOrNull?.takeIf { it.isNotBlank() })?.let { out += ExtractedImage(it, mimeFromDataUri(it)) }
        ((part["b64_json"] as? JsonPrimitive)?.contentOrNull?.takeIf { it.isNotBlank() })?.let { out += ExtractedImage(it, null) }
        // Gemini inline_data / inlineData
        for (key in listOf("inline_data", "inlineData")) {
            val inline = part[key]
            if (inline is JsonObject) {
                val data = (inline["data"] as? JsonPrimitive)?.contentOrNull
                val mime = (inline["mime_type"] as? JsonPrimitive)?.contentOrNull
                    ?: (inline["mimeType"] as? JsonPrimitive)?.contentOrNull
                if (!data.isNullOrBlank()) out += ExtractedImage(data, mime)
            }
        }
        // вложенный content
        (part["content"] as? JsonElement)?.let { extractFromContent(it, out) }
    }

    private fun extractFromString(text: String, out: MutableList<ExtractedImage>) {
        // data-URI (в т.ч. внутри markdown/текста)
        dataUriRegex.findAll(text).forEach { match ->
            out += ExtractedImage(match.value, match.groupValues[1])
        }
        // markdown ![alt](url)
        markdownImageRegex.findAll(text).forEach { match ->
            val url = match.groupValues[1].trim().removePrefix("<").removeSuffix(">")
            if (url.isNotBlank() && out.none { it.reference == url }) out += ExtractedImage(url, null)
        }
        // голые http(s)-ссылки на картинки
        if (dataUriRegex.find(text) == null && markdownImageRegex.find(text) == null) {
            httpImageRegex.findAll(text).forEach { match ->
                if (out.none { it.reference == match.value }) out += ExtractedImage(match.value, null)
            }
        }
        // чистая base64-строка
        val trimmed = text.trim()
        if (out.isEmpty() && trimmed.length > 128 && base64ImagePrefixes.any { trimmed.startsWith(it) }) {
            out += ExtractedImage(trimmed, null)
        }
    }

    /** MIME из data-URI, если он есть. */
    internal fun mimeFromDataUri(reference: String): String? {
        val r = reference.trim()
        if (!r.startsWith("data:", ignoreCase = true)) return null
        val header = r.substringAfter("data:").substringBefore(';').substringBefore(',')
        return header.takeIf { it.contains('/') && it.isNotBlank() }
    }

    private fun looksLikeImage(text: String): Boolean {
        val t = text.trim()
        return t.startsWith("data:image") ||
            markdownImageRegex.containsMatchIn(t) ||
            httpImageRegex.containsMatchIn(t) ||
            (t.length > 128 && base64ImagePrefixes.any { t.startsWith(it) })
    }
}
