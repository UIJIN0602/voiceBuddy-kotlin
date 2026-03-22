package com.example.speakup.presentation.viewmodel

import android.app.Application
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.lifecycle.AndroidViewModel
import com.example.speakup.data.SampleData
import com.example.speakup.data.model.LessonResult
import com.example.speakup.data.model.LessonType
import com.example.speakup.data.model.Question
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class LessonState(
    val questions: List<Question> = emptyList(),
    val currentIndex: Int = 0,
    val selectedChoice: String? = null,
    val isAnswered: Boolean = false,
    val isCorrect: Boolean = false,
    val similarity: Float = 0f,
    val recognizedText: String = "",
    val isListening: Boolean = false,
    val score: Int = 0,
    val isComplete: Boolean = false,
    val result: LessonResult? = null,
    val typedAnswer: String = ""
)

class LessonViewModel(application: Application) : AndroidViewModel(application) {

    private val _state = MutableStateFlow(LessonState())
    val state: StateFlow<LessonState> = _state.asStateFlow()

    private var speechRecognizer: SpeechRecognizer? = null

    fun loadLesson(type: LessonType) {
        _state.value = LessonState(questions = SampleData.getQuestions(type))
    }

    val currentQuestion: Question?
        get() = _state.value.questions.getOrNull(_state.value.currentIndex)

    fun selectChoice(choice: String) {
        val question = currentQuestion ?: return
        val correct = choice == question.answer
        _state.update {
            it.copy(
                selectedChoice = choice,
                isAnswered = true,
                isCorrect = correct,
                score = if (correct) it.score + 1 else it.score
            )
        }
    }

    fun updateTypedAnswer(text: String) {
        _state.update { it.copy(typedAnswer = text) }
    }

    fun submitListeningAnswer() {
        val question = currentQuestion ?: return
        val typed = _state.value.typedAnswer.trim().lowercase()
        val answer = question.answer.lowercase()
        val correct = typed == answer
        _state.update {
            it.copy(
                isAnswered = true,
                isCorrect = correct,
                score = if (correct) it.score + 1 else it.score
            )
        }
    }

    fun startListening() {
        val context = getApplication<Application>()
        if (!SpeechRecognizer.isRecognitionAvailable(context)) {
            _state.update { it.copy(recognizedText = "Speech recognition not available") }
            return
        }

        speechRecognizer?.destroy()
        speechRecognizer = SpeechRecognizer.createSpeechRecognizer(context)
        speechRecognizer?.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                _state.update { it.copy(isListening = true, recognizedText = "") }
            }

            override fun onResults(results: Bundle?) {
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                val text = matches?.firstOrNull() ?: ""
                handleSpeechResult(text)
            }

            override fun onError(error: Int) {
                _state.update { it.copy(isListening = false, recognizedText = "다시 시도해주세요") }
            }

            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {
                _state.update { it.copy(isListening = false) }
            }

            override fun onPartialResults(partialResults: Bundle?) {
                val matches = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                val text = matches?.firstOrNull() ?: ""
                _state.update { it.copy(recognizedText = text) }
            }

            override fun onEvent(eventType: Int, params: Bundle?) {}
        })

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-US")
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
        }
        speechRecognizer?.startListening(intent)
    }

    fun stopListening() {
        speechRecognizer?.stopListening()
        _state.update { it.copy(isListening = false) }
    }

    private fun handleSpeechResult(text: String) {
        val question = currentQuestion ?: return
        val similarity = levenshteinSimilarity(
            text.lowercase().trim(),
            question.answer.lowercase().trim()
        )
        val correct = similarity >= 0.8f
        _state.update {
            it.copy(
                recognizedText = text,
                isListening = false,
                isAnswered = true,
                isCorrect = correct,
                similarity = similarity,
                score = if (correct) it.score + 1 else it.score
            )
        }
    }

    fun nextQuestion() {
        val state = _state.value
        val nextIndex = state.currentIndex + 1
        if (nextIndex >= state.questions.size) {
            val result = LessonResult(
                score = state.score,
                totalQuestions = state.questions.size,
                xpEarned = state.score * 10
            )
            _state.update { it.copy(isComplete = true, result = result) }
        } else {
            _state.update {
                it.copy(
                    currentIndex = nextIndex,
                    selectedChoice = null,
                    isAnswered = false,
                    isCorrect = false,
                    similarity = 0f,
                    recognizedText = "",
                    typedAnswer = ""
                )
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        speechRecognizer?.destroy()
    }

    private fun levenshteinSimilarity(a: String, b: String): Float {
        if (a.isEmpty() && b.isEmpty()) return 1f
        if (a.isEmpty() || b.isEmpty()) return 0f
        val maxLen = maxOf(a.length, b.length)
        val dp = Array(a.length + 1) { IntArray(b.length + 1) }
        for (i in 0..a.length) dp[i][0] = i
        for (j in 0..b.length) dp[0][j] = j
        for (i in 1..a.length) {
            for (j in 1..b.length) {
                dp[i][j] = if (a[i - 1] == b[j - 1]) dp[i - 1][j - 1]
                else minOf(dp[i - 1][j - 1], dp[i - 1][j], dp[i][j - 1]) + 1
            }
        }
        return 1f - dp[a.length][b.length].toFloat() / maxLen
    }
}
