package com.auragemini.app.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "aura_gemini_settings")

class SettingsRepository(private val context: Context) {

    private object Keys {
        val API_KEY = stringPreferencesKey("api_key")
        val CHAT_MODEL = stringPreferencesKey("chat_model")
        val CUSTOM_MODEL_ID = stringPreferencesKey("custom_model_id")
        val IMAGE_MODEL = stringPreferencesKey("image_model")
        val SYSTEM_INSTRUCTION = stringPreferencesKey("system_instruction")
        val TEMPERATURE = floatPreferencesKey("temperature")
        val THEME_MODE = stringPreferencesKey("theme_mode")
    }

    val settingsFlow: Flow<AppSettings> = context.dataStore.data.map { prefs ->
        val themeStr = prefs[Keys.THEME_MODE] ?: ThemeMode.DARK.name
        val themeMode = runCatching { ThemeMode.valueOf(themeStr) }.getOrDefault(ThemeMode.DARK)
        AppSettings(
            apiKey = prefs[Keys.API_KEY] ?: "",
            selectedChatModel = prefs[Keys.CHAT_MODEL] ?: AppSettings.DEFAULT_CHAT_MODEL,
            customModelId = prefs[Keys.CUSTOM_MODEL_ID] ?: "",
            selectedImageModel = prefs[Keys.IMAGE_MODEL] ?: AppSettings.DEFAULT_IMAGE_MODEL,
            systemInstruction = prefs[Keys.SYSTEM_INSTRUCTION] ?: AppSettings.DEFAULT_SYSTEM_INSTRUCTION,
            temperature = prefs[Keys.TEMPERATURE] ?: 0.7f,
            themeMode = themeMode
        )
    }

    suspend fun saveSettings(settings: AppSettings) {
        context.dataStore.edit { prefs ->
            prefs[Keys.API_KEY] = settings.apiKey.trim()
            prefs[Keys.CHAT_MODEL] = settings.selectedChatModel
            prefs[Keys.CUSTOM_MODEL_ID] = settings.customModelId.trim()
            prefs[Keys.IMAGE_MODEL] = settings.selectedImageModel
            prefs[Keys.SYSTEM_INSTRUCTION] = settings.systemInstruction
            prefs[Keys.TEMPERATURE] = settings.temperature
            prefs[Keys.THEME_MODE] = settings.themeMode.name
        }
    }

    suspend fun updateChatModel(modelId: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.CHAT_MODEL] = modelId
            prefs[Keys.CUSTOM_MODEL_ID] = ""
        }
    }
}
