package com.example.openfin.core.network.groq

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Groq Cloud chat-completions wire models. The API is OpenAI-compatible:
 * POST https://api.groq.com/openai/v1/chat/completions with a Bearer key.
 */
@Serializable
data class GroqRequest(
    val model: String,
    val messages: List<GroqMessage>,
    val temperature: Double = 0.0,
    @SerialName("max_completion_tokens") val maxCompletionTokens: Int = 512,
    // gpt-oss reasoning models accept "low"|"medium"|"high"; null omits it (explicitNulls=false).
    @SerialName("reasoning_effort") val reasoningEffort: String? = null,
    @SerialName("response_format") val responseFormat: GroqResponseFormat? = null,
)

@Serializable
data class GroqMessage(val role: String, val content: String)

/** {"type":"json_object"} forces the model to emit a single valid JSON object. */
@Serializable
data class GroqResponseFormat(val type: String = "json_object")

@Serializable
data class GroqResponse(
    val choices: List<GroqChoice> = emptyList(),
    val usage: GroqUsage? = null,
)

@Serializable
data class GroqChoice(
    val message: GroqMessage,
    @SerialName("finish_reason") val finishReason: String? = null,
)

@Serializable
data class GroqUsage(
    @SerialName("prompt_tokens") val promptTokens: Int = 0,
    @SerialName("completion_tokens") val completionTokens: Int = 0,
    @SerialName("total_tokens") val totalTokens: Int = 0,
)

/** Error envelope: { "error": { "message": "...", "type": "..." } }. */
@Serializable
data class GroqErrorEnvelope(val error: GroqError? = null)

@Serializable
data class GroqError(val message: String = "", val type: String? = null)
