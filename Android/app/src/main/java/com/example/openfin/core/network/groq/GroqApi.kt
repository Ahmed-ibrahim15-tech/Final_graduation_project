package com.example.openfin.core.network.groq

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

/** OpenAI-compatible chat completions on Groq Cloud. Base URL ends in /openai/v1/. */
interface GroqApi {
    @POST("chat/completions")
    suspend fun chatCompletions(@Body body: GroqRequest): Response<GroqResponse>
}
