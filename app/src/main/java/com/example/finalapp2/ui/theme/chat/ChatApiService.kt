package com.example.finalapp2.network

import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.engine.cio.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.request.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import android.util.Log
import kotlinx.coroutines.delay

object ChatApiService {

    private val client = HttpClient(CIO) {
        install(ContentNegotiation) {
            json(Json {
                ignoreUnknownKeys = true
                prettyPrint = true
                isLenient = true
            })
        }
    }

    // ✅ Update this to your current Render or ngrok URL (no trailing slash)
    private const val BASE_URL = "https://fastapi-chatbot-29tc.onrender.com"

    suspend fun sendMessage(message: String): String {
        repeat(3) { attempt ->
            try {
                val response: ChatResponse = client.post("$BASE_URL/chat") {
                    contentType(ContentType.Application.Json)
                    setBody(ChatRequest(message))
                }.body()
                return response.reply // ✅ If success, return immediately
            } catch (e: Exception) {
                Log.e("ChatApiService", "Attempt ${attempt + 1} failed: ${e.localizedMessage}", e)
                if (attempt == 2) {
                    return "❌ Couldn't connect to the nutrition assistant: ${e.localizedMessage}"
                }
                delay(1000L * (attempt + 1)) // ⏱ Optional backoff before retrying
            }
        }
        return "❌ Unexpected error occurred"
    }
}

@Serializable
data class ChatRequest(val message: String)

@Serializable
data class ChatResponse(val reply: String)
