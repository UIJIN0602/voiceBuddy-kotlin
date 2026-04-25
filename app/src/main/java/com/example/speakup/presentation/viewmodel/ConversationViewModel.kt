package com.example.speakup.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.speakup.data.model.ConversationScenario
import com.example.speakup.data.model.MessageSender
import com.example.speakup.data.model.UiMessage
import com.example.speakup.data.model.conversationScenarios
import com.example.speakup.data.remote.ClaudeMessage
import com.example.speakup.data.remote.ClaudeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ConversationState(
    val scenario: ConversationScenario? = null,
    val messages: List<UiMessage> = emptyList(),
    val inputText: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class ConversationViewModel : ViewModel() {

    private val repository = ClaudeRepository()

    private val _state = MutableStateFlow(ConversationState())
    val state: StateFlow<ConversationState> = _state.asStateFlow()

    fun loadRandomScenario() {
        val scenario = conversationScenarios.random()
        _state.update { it.copy(scenario = scenario, messages = emptyList(), errorMessage = null) }
        sendAiOpener(scenario)
    }

    fun loadScenario(scenarioId: String) {
        val scenario = conversationScenarios.find { it.id == scenarioId }
            ?: conversationScenarios.random()
        _state.update { it.copy(scenario = scenario, messages = emptyList(), errorMessage = null) }
        sendAiOpener(scenario)
    }

    fun onInputChange(text: String) {
        _state.update { it.copy(inputText = text) }
    }

    fun sendMessage() {
        val text = _state.value.inputText.trim()
        if (text.isBlank() || _state.value.isLoading) return

        val userMessage = UiMessage(sender = MessageSender.USER, text = text)
        _state.update { it.copy(
            messages = it.messages + userMessage,
            inputText = "",
            isLoading = true,
            errorMessage = null
        ) }

        callClaude()
    }

    fun dismissError() {
        _state.update { it.copy(errorMessage = null) }
    }

    private fun sendAiOpener(scenario: ConversationScenario) {
        _state.update { it.copy(isLoading = true) }
        viewModelScope.launch {
            val result = repository.sendMessage(
                systemPrompt = scenario.systemPrompt,
                messages = listOf(ClaudeMessage(role = "user", content = "Hello"))
            )
            result.fold(
                onSuccess = { reply ->
                    _state.update { it.copy(
                        messages = listOf(UiMessage(sender = MessageSender.AI, text = reply)),
                        isLoading = false
                    ) }
                },
                onFailure = { e ->
                    _state.update { it.copy(
                        isLoading = false,
                        errorMessage = "연결 실패: ${e.message}"
                    ) }
                }
            )
        }
    }

    private fun callClaude() {
        val scenario = _state.value.scenario ?: return
        val history = _state.value.messages.map { msg ->
            ClaudeMessage(
                role = if (msg.sender == MessageSender.USER) "user" else "assistant",
                content = msg.text
            )
        }

        viewModelScope.launch {
            val result = repository.sendMessage(
                systemPrompt = scenario.systemPrompt,
                messages = history
            )
            result.fold(
                onSuccess = { reply ->
                    val aiMessage = UiMessage(sender = MessageSender.AI, text = reply)
                    _state.update { it.copy(
                        messages = it.messages + aiMessage,
                        isLoading = false
                    ) }
                },
                onFailure = { e ->
                    _state.update { it.copy(
                        isLoading = false,
                        errorMessage = "오류: ${e.message}"
                    ) }
                }
            )
        }
    }
}
