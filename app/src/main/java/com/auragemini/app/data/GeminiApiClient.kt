package com.auragemini.app.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.TimeUnit

data class GeminiImageResult(
    val text: String,
    val imageBase64: String?
)

class GeminiApiClient {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(90, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    suspend fun generateChatResponse(
        apiKey: String,
        model: String,
        history: List<ChatMessage>,
        systemInstruction: String,
        temperature: Float
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            require(apiKey.isNotBlank()) { "Please add your Gemini API Key in Settings first." }

            val url = "$BASE_URL/models/$model:generateContent?key=$apiKey"

            val contentsArray = buildJsonArray {
                history.filter { it.role != MessageRole.ERROR && !it.isImageGeneration }
                    .takeLast(20)
                    .forEach { msg ->
                        add(buildJsonObject {
                            put("role", JsonPrimitive(if (msg.role == MessageRole.USER) "user" else "model"))
                            put("parts", buildJsonArray {
                                if (!msg.attachedImageBase64.isNullOrBlank()) {
                                    add(buildJsonObject {
                                        put("inlineData", buildJsonObject {
                                            put("mimeType", JsonPrimitive("image/jpeg"))
                                            put("data", JsonPrimitive(msg.attachedImageBase64))
                                        })
                                    })
                                }
                                if (msg.text.isNotBlank()) {
                                    add(buildJsonObject {
                                        put("text", JsonPrimitive(msg.text))
                                    })
                                }
                            })
                        })
                    }
            }

            val requestBodyJson = buildJsonObject {
                if (systemInstruction.isNotBlank()) {
                    put("systemInstruction", buildJsonObject {
                        put("parts", buildJsonArray {
                            add(buildJsonObject {
                                put("text", JsonPrimitive(systemInstruction))
                            })
                        })
                    })
                }
                put("contents", contentsArray)
                put("generationConfig", buildJsonObject {
                    put("temperature", JsonPrimitive(temperature.toDouble()))
                    put("maxOutputTokens", JsonPrimitive(4096))
                })
            }

            val request = Request.Builder()
                .url(url)
                .post(requestBodyJson.toString().toRequestBody(jsonMediaType))
                .build()

            client.newCall(request).execute().use { response ->
                val bodyStr = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    throw IllegalStateException(extractErrorMessage(bodyStr, response.code))
                }
                val root = json.parseToJsonElement(bodyStr).jsonObject
                val candidates = root["candidates"]?.jsonArray
                    ?: throw IllegalStateException("No response candidates returned by Gemini.")
                val firstCandidate = candidates.firstOrNull()?.jsonObject
                    ?: throw IllegalStateException("Empty response from Gemini.")
                val parts = firstCandidate["content"]?.jsonObject?.get("parts")?.jsonArray
                    ?: throw IllegalStateException("Response was filtered or empty.")

                val textResponse = parts.mapNotNull { part ->
                    part.jsonObject["text"]?.jsonPrimitive?.contentOrNull
                }.joinToString("\n").trim()

                if (textResponse.isBlank()) {
                    throw IllegalStateException("Gemini returned an empty message.")
                }
                textResponse
            }
        }
    }

    suspend fun generateImage(
        apiKey: String,
        imageModel: String,
        prompt: String
    ): Result<GeminiImageResult> = withContext(Dispatchers.IO) {
        runCatching {
            require(apiKey.isNotBlank()) { "Please add your Gemini API Key in Settings first." }
            val isImagen = imageModel.startsWith("imagen-")
            if (isImagen) {
                generateWithImagen(apiKey, imageModel, prompt)
            } else {
                generateWithGeminiNative(apiKey, imageModel, prompt)
            }
        }
    }

    private fun generateWithGeminiNative(
        apiKey: String,
        model: String,
        prompt: String
    ): GeminiImageResult {
        val url = "$BASE_URL/models/$model:generateContent?key=$apiKey"
        val requestBodyJson = buildJsonObject {
            put("contents", buildJsonArray {
                add(buildJsonObject {
                    put("parts", buildJsonArray {
                        add(buildJsonObject {
                            put("text", JsonPrimitive(prompt))
                        })
                    })
                })
            })
            put("generationConfig", buildJsonObject {
                put("responseModalities", buildJsonArray {
                    add(JsonPrimitive("TEXT"))
                    add(JsonPrimitive("IMAGE"))
                })
            })
        }

        val request = Request.Builder()
            .url(url)
            .post(requestBodyJson.toString().toRequestBody(jsonMediaType))
            .build()

        return client.newCall(request).execute().use { response ->
            val bodyStr = response.body?.string().orEmpty()
            if (!response.isSuccessful) {
                throw IllegalStateException(extractErrorMessage(bodyStr, response.code))
            }
            val root = json.parseToJsonElement(bodyStr).jsonObject
            val parts = root["candidates"]?.jsonArray
                ?.firstOrNull()?.jsonObject
                ?.get("content")?.jsonObject
                ?.get("parts")?.jsonArray
                ?: throw IllegalStateException("No image output returned.")

            var caption = ""
            var imageBase64: String? = null
            for (part in parts) {
                val obj = part.jsonObject
                obj["text"]?.jsonPrimitive?.contentOrNull?.let {
                    caption = (caption + "\n" + it).trim()
                }
                obj["inlineData"]?.jsonObject?.get("data")?.jsonPrimitive?.contentOrNull?.let {
                    imageBase64 = it
                }
            }

            if (imageBase64 == null && caption.isBlank()) {
                throw IllegalStateException("The model did not generate an image for this prompt.")
            }
            GeminiImageResult(
                text = caption.ifBlank { "Generated image for: $prompt" },
                imageBase64 = imageBase64
            )
        }
    }

    private fun generateWithImagen(
        apiKey: String,
        model: String,
        prompt: String
    ): GeminiImageResult {
        val url = "$BASE_URL/models/$model:predict?key=$apiKey"
        val requestBodyJson = buildJsonObject {
            put("instances", buildJsonArray {
                add(buildJsonObject {
                    put("prompt", JsonPrimitive(prompt))
                })
            })
            put("parameters", buildJsonObject {
                put("sampleCount", JsonPrimitive(1))
            })
        }

        val request = Request.Builder()
            .url(url)
            .post(requestBodyJson.toString().toRequestBody(jsonMediaType))
            .build()

        return client.newCall(request).execute().use { response ->
            val bodyStr = response.body?.string().orEmpty()
            if (!response.isSuccessful) {
                throw IllegalStateException(extractErrorMessage(bodyStr, response.code))
            }
            val root = json.parseToJsonElement(bodyStr).jsonObject
            val predictions = root["predictions"]?.jsonArray
                ?: throw IllegalStateException("No predictions returned by Imagen.")
            val imageBase64 = predictions.firstOrNull()?.jsonObject
                ?.get("bytesBase64Encoded")?.jsonPrimitive?.contentOrNull
                ?: throw IllegalStateException("Image data missing in Imagen response.")

            GeminiImageResult(
                text = "Generated with $model",
                imageBase64 = imageBase64
            )
        }
    }

    suspend fun testConnection(apiKey: String, model: String): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            require(apiKey.isNotBlank()) { "API Key is empty." }
            val url = "$BASE_URL/models/$model?key=$apiKey"
            val request = Request.Builder().url(url).get().build()
            client.newCall(request).execute().use { response ->
                val bodyStr = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    throw IllegalStateException(extractErrorMessage(bodyStr, response.code))
                }
                val root = json.parseToJsonElement(bodyStr).jsonObject
                val displayName = root["displayName"]?.jsonPrimitive?.contentOrNull ?: model
                "Connected to $displayName"
            }
        }
    }

    private fun extractErrorMessage(body: String, statusCode: Int): String {
        return runCatching {
            val root = json.parseToJsonElement(body).jsonObject
            val msg = root["error"]?.jsonObject?.get("message")?.jsonPrimitive?.contentOrNull
            if (!msg.isNullOrBlank()) "API Error ($statusCode): $msg" else "HTTP Error $statusCode"
        }.getOrElse { "HTTP Error $statusCode" }
    }

    companion object {
        private const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta"
    }
}
