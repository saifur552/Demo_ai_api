package com.example.healthapp

import retrofit2.http.Body
import retrofit2.http.Headers
import retrofit2.http.POST

// Request data class for AI API
data class OpenRouterRequest(
    val model: String,
    val prompt: String,
    val max_tokens: Int
)

// Response data class for AI API
data class OpenRouterResponse(
    val choices: List<Choice>
)

data class Choice(
    val text: String
)

interface ApiService {

    @Headers("Authorization: Bearer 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")
    @POST("https://api.openrouter.ai/v1/completions")
    suspend fun getResponse(@Body request: OpenRouterRequest): OpenRouterResponse

    // Fake AI response for testing purposes
    suspend fun getFakeResponse(request: OpenRouterRequest): OpenRouterResponse {
        val fakeResponseText = when (request.prompt.lowercase()) {
            "why is my heart beating fast?" -> "It's normal for your heart rate to increase during physical activities, excitement, or stress. If it's happening at rest, you might want to consult a doctor."
            "how to stay hydrated?" -> "Drink at least 8 glasses of water per day, and increase intake if you're active or in a hot environment."
            else -> "I'm not sure, but make sure to stay healthy!"
        }
        return OpenRouterResponse(choices = listOf(Choice(text = fakeResponseText)))
    }
}
