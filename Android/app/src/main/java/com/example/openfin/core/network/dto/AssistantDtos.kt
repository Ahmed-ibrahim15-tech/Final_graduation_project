package com.example.openfin.core.network.dto

import kotlinx.serialization.Serializable

/**
 * AskFin request: a free-text [question] plus a short [history] of prior turns so follow-ups
 * keep context. The backend gathers the user's full financial snapshot and answers via Groq.
 */
@Serializable
data class AssistantRequest(
    val question: String,
    val history: List<AssistantTurn> = emptyList(),
)

/** One prior chat turn. role is "user" or "assistant" (OpenAI-style). */
@Serializable
data class AssistantTurn(val role: String, val content: String)

/** The `data` payload of POST /assistant: the model's natural-language answer. */
@Serializable
data class AssistantReply(val reply: String = "")
