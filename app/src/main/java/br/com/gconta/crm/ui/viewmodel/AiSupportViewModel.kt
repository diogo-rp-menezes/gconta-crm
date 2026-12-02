package br.com.gconta.crm.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.gconta.crm.data.repository.AiSupportRepository
import br.com.gconta.crm.data.repository.BotChatMessage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID

sealed interface AiBotState {
    data object Idle : AiBotState
    data object Loading : AiBotState
    data class Streaming(val partialText: String) : AiBotState
    data class Error(val message: String) : AiBotState
}

class AiSupportViewModel(
    private val aiRepository: AiSupportRepository = AiSupportRepository()
) : ViewModel() {

    private val _messages = MutableStateFlow<List<BotChatMessage>>(emptyList())
    val messages: StateFlow<List<BotChatMessage>> = _messages.asStateFlow()

    private val _botState = MutableStateFlow<AiBotState>(AiBotState.Idle)
    val botState: StateFlow<AiBotState> = _botState.asStateFlow()

    fun sendUserMessage(
        prompt: String,
        languageCode: String,
        workspaceContextSummary: String = ""
    ) {
        val clean = prompt.trim()
        if (clean.isBlank() || _botState.value is AiBotState.Loading || _botState.value is AiBotState.Streaming) {
            return
        }
        val historySnapshot = _messages.value
        val userMessage = BotChatMessage(
            id = UUID.randomUUID().toString(),
            isUser = true,
            text = clean
        )
        _messages.value = historySnapshot + userMessage
        _botState.value = AiBotState.Loading

        viewModelScope.launch {
            var latestReply = ""
            try {
                aiRepository.streamSupportReply(
                    prompt = clean,
                    history = historySnapshot,
                    languageCode = languageCode,
                    workspaceContextSummary = workspaceContextSummary
                ).collect { accumulated ->
                    latestReply = accumulated
                    _botState.value = AiBotState.Streaming(accumulated)
                }
                if (latestReply.isNotBlank()) {
                    _messages.value = _messages.value + BotChatMessage(
                        id = UUID.randomUUID().toString(),
                        isUser = false,
                        text = latestReply
                    )
                    _botState.value = AiBotState.Idle
                } else {
                    _botState.value = AiBotState.Error("Empty response from AI assistant.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI support request timed out", e)
                _botState.value = AiBotState.Error("Request timed out after 60s. Please retry.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI support request failed", e)
                _botState.value = AiBotState.Error(e.localizedMessage ?: "AI service error.")
            }
        }
    }

    fun clearConversation() {
        if (_botState.value !is AiBotState.Loading && _botState.value !is AiBotState.Streaming) {
            _messages.value = emptyList()
            _botState.value = AiBotState.Idle
        }
    }

    private companion object {
        const val TAG = "AiSupportVM"
    }
}
