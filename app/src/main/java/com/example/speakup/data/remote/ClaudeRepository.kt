package com.example.speakup.data.remote

import com.example.speakup.BuildConfig
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class ClaudeRepository {

    private val service: ClaudeApiService by lazy {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
        val client = OkHttpClient.Builder()
            .addInterceptor { chain ->
                val request = chain.request().newBuilder()
                    .addHeader("anthropic-version", "2023-06-01")
                    .build()
                chain.proceed(request)
            }
            .addInterceptor(logging)
            .build()

        Retrofit.Builder()
            .baseUrl("https://api.anthropic.com/")
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ClaudeApiService::class.java)
    }

    suspend fun sendMessage(
        systemPrompt: String,
        messages: List<ClaudeMessage>
    ): Result<String> {
        return try {
            val response = service.sendMessage(
                apiKey = BuildConfig.CLAUDE_API_KEY,
                request = ClaudeRequest(
                    system = systemPrompt,
                    messages = messages
                )
            )
            val text = response.content.firstOrNull { it.type == "text" }?.text
                ?: return Result.failure(Exception("응답이 비어있습니다"))
            Result.success(text)
        } catch (e: retrofit2.HttpException) {
            val errorBody = e.response()?.errorBody()?.string() ?: "내용 없음"
            Result.failure(Exception("HTTP ${e.code()}: $errorBody"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
