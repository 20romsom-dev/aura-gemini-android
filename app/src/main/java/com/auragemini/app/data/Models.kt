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
        const val DEFAULT_CHAT_MODEL = "gemini-flash-latest"
        const val DEFAULT_IMAGE_MODEL = "gemini-2.0-flash-preview-image-generation"
        const val DEFAULT_SYSTEM_INSTRUCTION =
            "You are Aura Gemini, an intelligent, helpful, and creative AI assistant. " +
                "Respond clearly in the user's language (Arabic or English). Use clean formatting when helpful."

        val CHAT_MODELS = listOf(
            GeminiModelOption(
                id = "gemini-flash-latest",
                displayName = "Gemini Flash Latest",
                badge = "Latest",
                description = "Always points to the newest Gemini Flash release."
            ),
            GeminiModelOption(
                id = "gemini-3.8-flash",
                displayName = "Gemini 3.8 Flash",
                badge = "3.8",
                description = "Next-gen high-speed multimodal reasoning & vision."
            ),
            GeminiModelOption(
                id = "gemini-3.7-flash",
                displayName = "Gemini 3.7 Flash",
                badge = "3.7",
                description = "Fast, accurate responses with strong coding & vision."
            ),
            GeminiModelOption(
                id = "gemini-3.6-flash",
                displayName = "Gemini 3.6 Flash",
                badge = "3.6",
                description = "Balanced speed and intelligence for daily chats."
            ),
            GeminiModelOption(
                id = "gemini-3.5-flash",
                displayName = "Gemini 3.5 Flash",
                badge = "3.5",
                description = "Responsive multimodal assistant for text & images."
            ),
            GeminiModelOption(
                id = "gemini-2.5-flash",
                displayName = "Gemini 2.5 Flash",
                badge = "Stable",
                description = "Proven balance of speed, reasoning, and vision analysis."
            ),
            GeminiModelOption(
                id = "gemini-2.5-pro",
                displayName = "Gemini 2.5 Pro",
                badge = "Flagship",
                description = "Deep reasoning, coding, and complex multimodal analysis."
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
