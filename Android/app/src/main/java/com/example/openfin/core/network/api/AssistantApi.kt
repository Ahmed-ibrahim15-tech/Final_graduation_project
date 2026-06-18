package com.example.openfin.core.network.api

import com.example.openfin.core.network.ApiEnvelope
import com.example.openfin.core.network.dto.AssistantReply
import com.example.openfin.core.network.dto.AssistantRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

/** AskFin — the backend answers from the user's real data using Groq. */
interface AssistantApi {
    @POST("assistant")
    suspend fun ask(@Body body: AssistantRequest): Response<ApiEnvelope<AssistantReply>>
}
