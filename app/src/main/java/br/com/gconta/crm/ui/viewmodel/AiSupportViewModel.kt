package br.com.gconta.crm.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.gconta.crm.data.repository.AiSupportRepository
import br.com.gconta.crm.data.repository.BotChatMessage
import br.com.gconta.crm.data.repository.ChatSession
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.UUID

sealed interface AiBotState {
    data object Idle : AiBotState
    data object Loading : AiBotState
    data class Streaming(val partialText: String) : AiBotState
    data class Error(val message: String) : AiBotState
}

class AiSupportViewModel(
    private val aiRepository: AiSupportRepository,
    val currentUserId: String = ""
) : ViewModel() {

    private val _messages = MutableStateFlow<List<BotChatMessage>>(emptyList())
    val messages: StateFlow<List<BotChatMessage>> = _messages.asStateFlow()

    private val _botState = MutableStateFlow<AiBotState>(AiBotState.Idle)
    val botState: StateFlow<AiBotState> = _botState.asStateFlow()

    private val _sessions = MutableStateFlow<List<ChatSession>>(emptyList())
    val sessions: StateFlow<List<ChatSession>> = _sessions.asStateFlow()

    private val _currentSessionId = MutableStateFlow<String?>(null)
    val currentSessionId: StateFlow<String?> = _currentSessionId.asStateFlow()

    private val _alertBasedPrompts = MutableStateFlow<List<String>>(emptyList())
    val alertBasedPrompts: StateFlow<List<String>> = _alertBasedPrompts.asStateFlow()

    /** Serializes session writes so the newest transcript always wins. */
    private val sessionWriteMutex = Mutex()

    fun sendUserMessage(
        prompt: String,
        languageCode: String,
        workspaceContextSummary: String = "",
        userId: String = currentUserId,
        officeId: String = ""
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
        if (_currentSessionId.value.isNullOrBlank()) {
            _currentSessionId.value = UUID.randomUUID().toString()
        }
        saveCurrentSession()

        viewModelScope.launch {
            var latestReply = ""
            try {
                aiRepository.streamSupportReply(
                    prompt = clean,
                    history = historySnapshot,
                    languageCode = languageCode,
                    workspaceContextSummary = workspaceContextSummary,
                    userId = userId,
                    officeId = officeId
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
                    saveCurrentSession()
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
            val sessionId = _currentSessionId.value?.trim().orEmpty()
            _messages.value = emptyList()
            _botState.value = AiBotState.Idle
            _currentSessionId.value = UUID.randomUUID().toString()
            if (sessionId.isNotBlank()) {
                viewModelScope.launch {
                    aiRepository.deleteSession(currentUserId, sessionId)
                        .onSuccess { _sessions.value = _sessions.value.filterNot { it.id == sessionId } }
                        .onFailure { Log.e(TAG, "Failed to delete chat session", it) }
                }
            }
        }
    }

    /**
     * Loads the persisted sessions and the alert-based quick prompts.
     * When no session is active yet, the most recent one is restored so the
     * conversation survives an app restart.
     */
    fun loadSessions() {
        viewModelScope.launch {
            aiRepository.loadSessions(currentUserId)
                .onSuccess { loaded ->
                    _sessions.value = loaded
                    if (_currentSessionId.value.isNullOrBlank() && loaded.isNotEmpty()) {
                        selectSession(loaded.first().id)
                    }
                }
                .onFailure { Log.e(TAG, "Failed to load chat sessions", it) }
            loadAlertBasedPrompts()
        }
    }

    /**
     * Refreshes the quick prompts derived from the workspace alerts.
     */
    fun loadAlertBasedPrompts() {
        viewModelScope.launch {
            _alertBasedPrompts.value = aiRepository.getAlertBasedQuickPrompts(currentUserId)
        }
    }

    /**
     * Starts a brand new (empty) conversation.
     */
    fun createNewSession() {
        if (_botState.value is AiBotState.Loading || _botState.value is AiBotState.Streaming) return
        _currentSessionId.value = UUID.randomUUID().toString()
        _messages.value = emptyList()
        _botState.value = AiBotState.Idle
    }

    /**
     * Switches to a persisted session and restores its transcript.
     */
    fun selectSession(sessionId: String) {
        val clean = sessionId.trim()
        if (clean.isBlank()) return
        if (_botState.value is AiBotState.Loading || _botState.value is AiBotState.Streaming) return
        viewModelScope.launch {
            aiRepository.loadSessionMessages(currentUserId, clean)
                .onSuccess { loaded ->
                    _currentSessionId.value = clean
                    _messages.value = loaded
                    _botState.value = AiBotState.Idle
                }
                .onFailure { Log.e(TAG, "Failed to load chat session messages", it) }
        }
    }

    /**
     * Persists the current transcript. The snapshot is captured synchronously so the
     * write always reflects the messages visible at call time.
     */
    fun saveCurrentSession() {
        val sessionId = _currentSessionId.value?.trim().orEmpty()
        if (sessionId.isBlank()) return
        val snapshot = _messages.value
        if (snapshot.isEmpty()) return
        val title = deriveSessionTitle(snapshot)
        viewModelScope.launch {
            sessionWriteMutex.withLock {
                aiRepository.saveSession(sessionId, title, snapshot)
                    .onSuccess { upsertSessionMetadata(sessionId, title, snapshot.size) }
                    .onFailure { Log.e(TAG, "Failed to persist chat session", it) }
            }
        }
    }

    private fun deriveSessionTitle(messages: List<BotChatMessage>): String {
        val firstUserText = messages.firstOrNull { it.isUser }?.text?.trim().orEmpty()
        if (firstUserText.isBlank()) return DEFAULT_SESSION_TITLE
        return firstUserText.take(MAX_SESSION_TITLE_LENGTH)
    }

    private fun upsertSessionMetadata(sessionId: String, title: String, messageCount: Int) {
        val now = System.currentTimeMillis()
        val existing = _sessions.value.firstOrNull { it.id == sessionId }
        val updated = ChatSession(
            id = sessionId,
            title = title,
            createdAtMs = existing?.createdAtMs ?: now,
            updatedAtMs = now,
            messageCount = messageCount
        )
        _sessions.value = (_sessions.value.filterNot { it.id == sessionId } + updated)
            .sortedByDescending { it.updatedAtMs }
    }

    private companion object {
        const val TAG = "AiSupportVM"
        const val DEFAULT_SESSION_TITLE = "Sessão sem título"
        const val MAX_SESSION_TITLE_LENGTH = 40
    }
}
