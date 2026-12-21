package com.auragemini.app.data

import java.util.UUID

enum class MessageRole {
    USER,
    MODEL,
    ERROR
}

enum class ChatMode {
    CHAT,
    IMAGE_GEN
}

enum class ThemeMode {
    DARK,
    LIGHT,
    SYSTEM
}

data class ChatMessage(
    val id: String = UUID.randomUUID().toString(),
    val role: MessageRole,
    val text: String,
    val attachedImageBase64: String? = null,
    val generatedImageBase64: String? = null,
    val modelUsed: String? = null,
    val timestamp: Long = System.currentTimeMillis(),
    val isImageGeneration: Boolean = false
)

data class GeminiModelOption(
    val id: String,
    val displayName: String,
    val badge: String,
    val description: String,
    val supportsVision: Boolean = true
)

data class ImageModelOption(
    val id: String,
    val displayName: String,
    val badge: String,
    val description: String,
    val isImagenPredict: Boolean = false
)

data class AppSettings(
    val apiKey: String = "",
    val selectedChatModel: String = DEFAULT_CHAT_MODEL,
    val customModelId: String = "",
    val selectedImageModel: String = DEFAULT_IMAGE_MODEL,
    val systemInstruction: String = DEFAULT_SYSTEM_INSTRUCTION,
    val temperature: Float = 0.7f,
    val themeMode: ThemeMode = ThemeMode.DARK
) {
    val activeChatModel: String
        get() = customModelId.trim().ifEmpty { selectedChatModel }

    companion object {
        const val DEFAULT_CHAT_MODEL = "gemini-2.5-flash"
        const val DEFAULT_IMAGE_MODEL = "gemini-2.0-flash-preview-image-generation"
        const val DEFAULT_SYSTEM_INSTRUCTION =
            "You are Aura Gemini, an intelligent, helpful, and creative AI assistant. " +
                "Respond clearly in the user's language (Arabic or English). Use clean formatting when helpful."

        val CHAT_MODELS = listOf(
            GeminiModelOption(
                id = "gemini-2.5-flash",
                displayName = "Gemini 2.5 Flash",
                badge = "Fast & Smart",
                description = "Best balance of speed, reasoning, and vision analysis."
            ),
            GeminiModelOption(
                id = "gemini-2.5-pro",
                displayName = "Gemini 2.5 Pro",
                badge = "Flagship",
                description = "Deep reasoning, coding, and complex multimodal analysis."
            ),
            GeminiModelOption(
                id = "gemini-2.0-flash",
                displayName = "Gemini 2.0 Flash",
                badge = "Classic",
                description = "Reliable, ultra-responsive everyday multimodal assistant."
            ),
            GeminiModelOption(
                id = "gemini-2.0-flash-lite",
                displayName = "Gemini 2.0 Flash-Lite",
                badge = "Lightweight",
                description = "Lowest latency for quick answers and summaries."
            )
        )

        val IMAGE_MODELS = listOf(
            ImageModelOption(
                id = "gemini-2.0-flash-preview-image-generation",
                displayName = "Gemini 2.0 Image Gen",
                badge = "Native",
                description = "Conversational native image generation with text + visuals.",
                isImagenPredict = false
            ),
            ImageModelOption(
                id = "imagen-3.0-generate-002",
                displayName = "Imagen 3",
                badge = "Studio HD",
                description = "Photorealistic high-detail studio image synthesis.",
                isImagenPredict = true
            )
        )
    }
}
