package com.auragemini.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.auragemini.app.data.AppSettings
import com.auragemini.app.data.ThemeMode
import com.auragemini.app.ui.theme.AuroraCyan
import com.auragemini.app.ui.theme.AuroraViolet
import com.auragemini.app.viewmodel.AuraViewModel
import com.auragemini.app.viewmodel.ConnectionTestState
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(
    viewModel: AuraViewModel,
    onBack: () -> Unit
) {
    val currentSettings by viewModel.settings.collectAsState()
    val testState by viewModel.connectionTestState.collectAsState()

    var apiKey by remember(currentSettings.apiKey) { mutableStateOf(currentSettings.apiKey) }
    var showApiKey by remember { mutableStateOf(false) }
    var selectedChatModel by remember(currentSettings.selectedChatModel) {
        mutableStateOf(currentSettings.selectedChatModel)
    }
    var customModelId by remember(currentSettings.customModelId) {
        mutableStateOf(currentSettings.customModelId)
    }
    var selectedImageModel by remember(currentSettings.selectedImageModel) {
        mutableStateOf(currentSettings.selectedImageModel)
    }
    var systemInstruction by remember(currentSettings.systemInstruction) {
        mutableStateOf(currentSettings.systemInstruction)
    }
    var temperature by remember(currentSettings.temperature) {
        mutableFloatStateOf(currentSettings.temperature)
    }
    var themeMode by remember(currentSettings.themeMode) {
        mutableStateOf(currentSettings.themeMode)
    }

    DisposableEffect(Unit) {
        onDispose { viewModel.resetConnectionTest() }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Settings & API",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
        },
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 6.dp
            ) {
                Button(
                    onClick = {
                        viewModel.saveSettings(
                            AppSettings(
                                apiKey = apiKey.trim(),
                                selectedChatModel = selectedChatModel,
                                customModelId = customModelId.trim(),
                                selectedImageModel = selectedImageModel,
                                systemInstruction = systemInstruction,
                                temperature = temperature,
                                themeMode = themeMode
                            )
                        )
                        onBack()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 12.dp)
                        .height(52.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AuroraViolet)
                ) {
                    Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Save Configuration", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // 1. Gemini API Key Section
            SettingsSectionCard(title = "Gemini API Key") {
                OutlinedTextField(
                    value = apiKey,
                    onValueChange = { apiKey = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("API Key (from Google AI Studio)") },
                    leadingIcon = { Icon(Icons.Rounded.Key, contentDescription = null, tint = AuroraCyan) },
                    trailingIcon = {
                        IconButton(onClick = { showApiKey = !showApiKey }) {
                            Icon(
                                imageVector = if (showApiKey) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                contentDescription = "Toggle visibility"
                            )
                        }
                    },
                    visualTransformation = if (showApiKey) VisualTransformation.None else PasswordVisualTransformation(),
                    singleLine = true,
                    shape = MaterialTheme.shapes.small
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    OutlinedButton(
                        onClick = {
                            val activeModel = customModelId.trim().ifEmpty { selectedChatModel }
                            viewModel.testConnection(apiKey, activeModel)
                        },
                        enabled = testState !is ConnectionTestState.Testing,
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        if (testState is ConnectionTestState.Testing) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Testing...")
                        } else {
                            Text("Test Connection")
                        }
                    }

                    AnimatedVisibility(visible = testState is ConnectionTestState.Success || testState is ConnectionTestState.Failure) {
                        when (val s = testState) {
                            is ConnectionTestState.Success -> Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.CheckCircle, null, tint = Color(0xFF34D399), modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(s.message, style = MaterialTheme.typography.labelSmall, color = Color(0xFF34D399))
                            }
                            is ConnectionTestState.Failure -> Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.ErrorOutline, null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    s.message.take(48),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                            else -> Unit
                        }
                    }
                }
            }

            // 2. Chat & Vision Model Selection
            SettingsSectionCard(title = "Chat & Vision Model") {
                AppSettings.CHAT_MODELS.forEach { model ->
                    val selected = customModelId.isBlank() && selectedChatModel == model.id
                    SelectableModelRow(
                        title = model.displayName,
                        badge = model.badge,
                        subtitle = model.description,
                        selected = selected,
                        onClick = {
                            selectedChatModel = model.id
                            customModelId = ""
                        }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }

                OutlinedTextField(
                    value = customModelId,
                    onValueChange = { customModelId = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Or Custom Model ID (optional)") },
                    placeholder = { Text("e.g. gemini-2.5-flash-preview-05-20") },
                    singleLine = true,
                    shape = MaterialTheme.shapes.small
                )
            }

            // 3. Image Generation Model Selection
            SettingsSectionCard(title = "Image Generation Model") {
                AppSettings.IMAGE_MODELS.forEach { model ->
                    val selected = selectedImageModel == model.id
                    SelectableModelRow(
                        title = model.displayName,
                        badge = model.badge,
                        subtitle = model.description,
                        selected = selected,
                        onClick = { selectedImageModel = model.id }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }

            // 4. Creativity (Temperature) & System Prompt
            SettingsSectionCard(title = "AI Behavior") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Creativity (Temperature)", style = MaterialTheme.typography.labelLarge)
                    Text(
                        text = "${(temperature * 10).roundToInt() / 10.0}",
                        style = MaterialTheme.typography.labelLarge,
                        color = AuroraCyan
                    )
                }
                Slider(
                    value = temperature,
                    onValueChange = { temperature = it },
                    valueRange = 0f..1.5f
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = systemInstruction,
                    onValueChange = { systemInstruction = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("System Instruction / Persona") },
                    minLines = 3,
                    maxLines = 5,
                    shape = MaterialTheme.shapes.small
                )
            }

            // 5. Theme Appearance
            SettingsSectionCard(title = "Appearance") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ThemeMode.entries.forEach { mode ->
                        val isSelected = themeMode == mode
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { themeMode = mode }
                                .then(
                                    if (isSelected) {
                                        Modifier.border(1.5.dp, AuroraViolet, RoundedCornerShape(14.dp))
                                    } else {
                                        Modifier
                                    }
                                ),
                            shape = RoundedCornerShape(14.dp),
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                            }
                        ) {
                            Text(
                                text = mode.name.lowercase().replaceFirstChar { it.uppercase() },
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun SettingsSectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
private fun SelectableModelRow(
    title: String,
    badge: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val borderMod = if (selected) {
        Modifier.border(
            1.5.dp,
            Brush.horizontalGradient(listOf(AuroraViolet, AuroraCyan)),
            MaterialTheme.shapes.medium
        )
    } else {
        Modifier
    }
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .then(borderMod)
            .clickable { onClick() },
        shape = MaterialTheme.shapes.medium,
        color = if (selected) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
        } else {
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
        }
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(title, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = badge,
                        style = MaterialTheme.typography.labelSmall,
                        color = AuroraCyan,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(AuroraCyan.copy(alpha = 0.14f))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
                Spacer(modifier = Modifier.height(3.dp))
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (selected) {
                Icon(Icons.Rounded.Check, contentDescription = "Selected", tint = AuroraCyan)
            }
        }
    }
}
