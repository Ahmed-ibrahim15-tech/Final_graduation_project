package com.example.openfin.feature.assistant.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.openfin.core.network.ApiResult
import com.example.openfin.core.network.dto.AssistantTurn
import com.example.openfin.data.CHAT_SEED
import com.example.openfin.data.ChatMsg
import com.example.openfin.feature.assistant.data.AssistantRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Drives the AskFin chat. Messages live here (so they survive tab switches); each send hits the
 * backend assistant, which answers from the user's real data via Groq.
 */
class AssistantViewModel(
    private val repository: AssistantRepository,
) : ViewModel() {

    private val _messages = MutableStateFlow(CHAT_SEED)
    val messages: StateFlow<List<ChatMsg>> = _messages.asStateFlow()

    private val _typing = MutableStateFlow(false)
    val typing: StateFlow<Boolean> = _typing.asStateFlow()

    fun send(text: String) {
        val t = text.trim()
        if (t.isEmpty() || _typing.value) return

        // Build the history from the conversation SO FAR (before adding the new question).
        val history = _messages.value
            .filter { it.role == "user" || it.role == "ai" }
            .map { AssistantTurn(role = if (it.role == "ai") "assistant" else "user", content = it.text) }
            .takeLast(8)

        _messages.value = _messages.value + ChatMsg("u${System.currentTimeMillis()}", "user", t)
        _typing.value = true

        viewModelScope.launch {
            val reply = when (val r = repository.ask(t, history)) {
                is ApiResult.Success -> r.data
                is ApiResult.Error -> r.message.ifBlank { "Sorry, I couldn't answer that right now." }
                ApiResult.NetworkError -> "I'm offline right now — check your connection and try again."
            }
            _typing.value = false
            _messages.value = _messages.value + ChatMsg("a${System.currentTimeMillis()}", "ai", reply)
        }
    }
}
