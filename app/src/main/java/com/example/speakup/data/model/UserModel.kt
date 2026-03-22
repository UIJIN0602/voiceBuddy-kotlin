package com.example.speakup.data.model

enum class UserLevel { BEGINNER, INTERMEDIATE, ADVANCED }

data class UserModel(
    val name: String = "학습자",
    val level: UserLevel = UserLevel.BEGINNER,
    val xp: Int = 0,
    val streak: Int = 0,
    val dailyGoal: Int = 50
) {
    val levelLabel: String
        get() = when (level) {
            UserLevel.BEGINNER -> "초급"
            UserLevel.INTERMEDIATE -> "중급"
            UserLevel.ADVANCED -> "고급"
        }

    val levelEmoji: String
        get() = when (level) {
            UserLevel.BEGINNER -> "🌱"
            UserLevel.INTERMEDIATE -> "📚"
            UserLevel.ADVANCED -> "🚀"
        }

    val levelColor: Long
        get() = when (level) {
            UserLevel.BEGINNER -> 0xFF58CC02
            UserLevel.INTERMEDIATE -> 0xFF1CB0F6
            UserLevel.ADVANCED -> 0xFFFF9600
        }
}
