package com.auragemini.app.viewmodel

import android.app.Application
import android.content.Context
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.auragemini.app.data.AppSettings
import com.auragemini.app.data.ChatMessage
import com.auragemini.app.data.ChatMode
import com.auragemini.app.data.GeminiApiClient
import com.auragemini.app.data.ImageUtils
import com.auragemini.app.data.MessageRole
import com.auragemini.app.data.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface ConnectionTestState {
    data object Idle : ConnectionTestState
    data object Testing : ConnectionTestState
    data class Success(val message: String) : ConnectionTestState
    data class Failure(val message: String) : ConnectionTestState
}

class AuraViewModel(application: Application) : AndroidViewModel(application) {

    private val settingsRepository = SettingsRepository(application.applicationContext)
    private val apiClient = GeminiApiClient()

    val settings: StateFlow<AppSettings> = settingsRepository.settingsFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = AppSettings()
        )

    private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val messages: StateFlow<List<ChatMessage>> = _messages.asStateFlow()

    private val _chatMode = MutableStateFlow(ChatMode.CHAT)
    val chatMode: StateFlow<ChatMode> = _chatMode.asStateFlow()

    private val _pendingImageBase64 = MutableStateFlow<String?>(null)
    val pendingImageBase64: StateFlow<String?> = _pendingImageBase64.asStateFlow()

    private val _isGenerating = MutableStateFlow(false)
    val isGenerating: StateFlow<Boolean> = _isGenerating.asStateFlow()

    private val _connectionTestState = MutableStateFlow<ConnectionTestState>(ConnectionTestState.Idle)
    val connectionTestState: StateFlow<ConnectionTestState> = _connectionTestState.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    fun setChatMode(mode: ChatMode) {
        _chatMode.value = mode
        if (mode == ChatMode.IMAGE_GEN) {
            _pendingImageBase64.value = null
        }
    }

    fun attachImage(context: Context, uri: Uri) {
        viewModelScope.launch {
            val base64 = ImageUtils.uriToBase64Jpeg(context, uri)
            if (base64 != null) {
                _pendingImageBase64.value = base64
                _chatMode.value = ChatMode.CHAT
            } else {
                _snackbarMessage.value = "Could not load selected image."
            }
        }
    }

    fun clearPendingImage() {
        _pendingImageBase64.value = null
    }

    fun sendMessage(rawPrompt: String) {
        val prompt = rawPrompt.trim()
        val attachedImage = _pendingImageBase64.value
        if (prompt.isEmpty() && attachedImage == null) return
        if (_isGenerating.value) return

        val currentSettings = settings.value
        val mode = _chatMode.value

        val userMsg = ChatMessage(
            role = MessageRole.USER,
            text = prompt.ifEmpty { "Analyze this image in detail." },
            attachedImageBase64 = attachedImage,
            isImageGeneration = mode == ChatMode.IMAGE_GEN
        )

        _messages.update { it + userMsg }
        _pendingImageBase64.value = null
        _isGenerating.value = true

        viewModelScope.launch {
            if (mode == ChatMode.IMAGE_GEN) {
                val result = apiClient.generateImage(
                    apiKey = currentSettings.apiKey,
                    imageModel = currentSettings.selectedImageModel,
                    prompt = userMsg.text
                )
                result.onSuccess { imgResult ->
                    _messages.update { list ->
                        list + ChatMessage(
                            role = MessageRole.MODEL,
                            text = imgResult.text,
                            generatedImageBase64 = imgResult.imageBase64,
                            modelUsed = currentSettings.selectedImageModel,
                            isImageGeneration = true
                        )
                    }
                }.onFailure { err ->
                    _messages.update { list ->
                        list + ChatMessage(
                            role = MessageRole.ERROR,
                            text = err.message ?: "Image generation failed."
                        )
                    }
                }
            } else {
                val activeModel = currentSettings.activeChatModel
                val result = apiClient.generateChatResponse(
                    apiKey = currentSettings.apiKey,
                    model = activeModel,
                    history = _messages.value,
                    systemInstruction = currentSettings.systemInstruction,
                    temperature = currentSettings.temperature
                )
                result.onSuccess { reply ->
                    _messages.update { list ->
                        list + ChatMessage(
                            role = MessageRole.MODEL,
                            text = reply,
                            modelUsed = activeModel
                        )
                    }
                }.onFailure { err ->
                    _messages.update { list ->
                        list + ChatMessage(
                            role = MessageRole.ERROR,
                            text = err.message ?: "Request failed."
                        )
                    }
                }
            }
            _isGenerating.value = false
        }
    }

    fun clearChat() {
        _messages.value = emptyList()
        _pendingImageBase64.value = null
        _snackbarMessage.value = "Conversation cleared"
    }

    fun saveSettings(newSettings: AppSettings) {
        viewModelScope.launch {
            settingsRepository.saveSettings(newSettings)
            _snackbarMessage.value = "Settings saved"
        }
    }

    fun quickSelectModel(modelId: String) {
        viewModelScope.launch {
            settingsRepository.updateChatModel(modelId)
            _snackbarMessage.value = "Switched to $modelId"
        }
    }

    fun testConnection(apiKey: String, model: String) {
        viewModelScope.launch {
            _connectionTestState.value = ConnectionTestState.Testing
            apiClient.testConnection(apiKey.trim(), model.trim())
                .onSuccess { msg ->
                    _connectionTestState.value = ConnectionTestState.Success(msg)
                }
                .onFailure { err ->
                    _connectionTestState.value = ConnectionTestState.Failure(
                        err.message ?: "Connection failed"
                    )
                }
        }
    }

    fun resetConnectionTest() {
        _connectionTestState.value = ConnectionTestState.Idle
    }

    fun saveImageToGallery(context: Context, base64: String) {
        viewModelScope.launch {
            ImageUtils.saveBase64ImageToGallery(context, base64)
                .onSuccess { msg -> _snackbarMessage.value = msg }
                .onFailure { err -> _snackbarMessage.value = err.message ?: "Failed to save image" }
        }
    }

    fun consumeSnackbar() {
        _snackbarMessage.value = null
    }
}
