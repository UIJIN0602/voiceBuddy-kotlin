package com.example.speakup.data.model

enum class LessonType { SPEAKING, LISTENING, MULTIPLE_CHOICE }

data class Question(
    val id: Int,
    val prompt: String,
    val audioPath: String? = null,
    val choices: List<String>? = null,
    val answer: String,
    val type: LessonType
)

data class LessonResult(
    val score: Int,
    val totalQuestions: Int,
    val xpEarned: Int
) {
    val percentage: Int
        get() = if (totalQuestions > 0) (score * 100 / totalQuestions) else 0

    val feedbackMessage: String
        get() = when {
            percentage >= 90 -> "완벽해요! 🎉"
            percentage >= 70 -> "잘 했어요! 👍"
            percentage >= 50 -> "괜찮아요! 조금 더 연습해요 💪"
            else -> "다시 도전해보세요! 🔄"
        }
}

data class LessonCategory(
    val id: String,
    val title: String,
    val emoji: String,
    val lessons: List<LessonItem>
)

data class LessonItem(
    val title: String,
    val type: LessonType,
    val xpReward: Int = 30
)
