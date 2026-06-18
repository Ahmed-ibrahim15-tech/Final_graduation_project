package com.example.openfin.feature.assistant.data

import com.example.openfin.core.network.ApiResult
import com.example.openfin.core.network.api.AssistantApi
import com.example.openfin.core.network.dto.AssistantRequest
import com.example.openfin.core.network.dto.AssistantTurn
import com.example.openfin.core.network.safeApiCall
import kotlinx.serialization.json.Json

/**
 * Thin client for the backend AskFin endpoint. The heavy lifting (gathering every account,
 * budget, goal and transaction, then prompting Groq) happens server-side, so the same answer
 * is consistent with the web app.
 */
class AssistantRepository(
    private val api: AssistantApi,
    private val json: Json,
) {
    suspend fun ask(question: String, history: List<AssistantTurn>): ApiResult<String> =
        when (val r = safeApiCall(json) { api.ask(AssistantRequest(question, history)) }) {
            is ApiResult.Success -> ApiResult.Success(r.data.reply.ifBlank { "I couldn't find an answer to that." })
            is ApiResult.Error -> r
            ApiResult.NetworkError -> ApiResult.NetworkError
        }
}
