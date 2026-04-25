package com.example.speakup.data.remote

import com.google.gson.annotations.SerializedName
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

data class ClaudeMessage(
    @SerializedName("role") val role: String,
    @SerializedName("content") val content: String
)

data class ClaudeRequest(
    @SerializedName("model") val model: String = "claude-haiku-4-5-20251001",
    @SerializedName("max_tokens") val maxTokens: Int = 512,
    @SerializedName("system") val system: String,
    @SerializedName("messages") val messages: List<ClaudeMessage>
)

data class ClaudeContent(
    @SerializedName("type") val type: String,
    @SerializedName("text") val text: String
)

data class ClaudeResponse(
    @SerializedName("content") val content: List<ClaudeContent>
)

interface ClaudeApiService {
    @POST("v1/messages")
    suspend fun sendMessage(
        @Header("x-api-key") apiKey: String,
        @Body request: ClaudeRequest
    ): ClaudeResponse
}
