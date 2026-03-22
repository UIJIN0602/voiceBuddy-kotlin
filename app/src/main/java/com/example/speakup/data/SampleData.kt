package com.example.speakup.data

import com.example.speakup.data.model.LessonCategory
import com.example.speakup.data.model.LessonItem
import com.example.speakup.data.model.LessonType
import com.example.speakup.data.model.Question

object SampleData {

    val speakingQuestions = listOf(
        Question(
            id = 1,
            prompt = "Say: Hello, my name is...",
            answer = "hello my name is",
            type = LessonType.SPEAKING
        ),
        Question(
            id = 2,
            prompt = "Say: How are you today?",
            answer = "how are you today",
            type = LessonType.SPEAKING
        ),
        Question(
            id = 3,
            prompt = "Say: Nice to meet you",
            answer = "nice to meet you",
            type = LessonType.SPEAKING
        ),
        Question(
            id = 4,
            prompt = "Say: What is your name?",
            answer = "what is your name",
            type = LessonType.SPEAKING
        )
    )

    val multipleChoiceQuestions = listOf(
        Question(
            id = 1,
            prompt = "What does 'Hello' mean in Korean?",
            choices = listOf("안녕하세요", "감사합니다", "실례합니다", "죄송합니다"),
            answer = "안녕하세요",
            type = LessonType.MULTIPLE_CHOICE
        ),
        Question(
            id = 2,
            prompt = "Which word means 'beautiful'?",
            choices = listOf("Ugly", "Pretty", "Smart", "Fast"),
            answer = "Pretty",
            type = LessonType.MULTIPLE_CHOICE
        ),
        Question(
            id = 3,
            prompt = "Choose the correct morning greeting:",
            choices = listOf("Good night", "Good morning", "Good evening", "Goodbye"),
            answer = "Good morning",
            type = LessonType.MULTIPLE_CHOICE
        ),
        Question(
            id = 4,
            prompt = "'I am hungry' - what does this mean?",
            choices = listOf("나는 피곤해", "나는 배고파", "나는 행복해", "나는 바빠"),
            answer = "나는 배고파",
            type = LessonType.MULTIPLE_CHOICE
        ),
        Question(
            id = 5,
            prompt = "Which sentence is correct?",
            choices = listOf("She are happy", "She is happy", "She be happy", "She am happy"),
            answer = "She is happy",
            type = LessonType.MULTIPLE_CHOICE
        )
    )

    val listeningQuestions = listOf(
        Question(
            id = 1,
            prompt = "Listen and type: 'Good morning'",
            answer = "good morning",
            type = LessonType.LISTENING
        ),
        Question(
            id = 2,
            prompt = "Listen and type: 'How are you'",
            answer = "how are you",
            type = LessonType.LISTENING
        ),
        Question(
            id = 3,
            prompt = "Listen and type: 'Thank you very much'",
            answer = "thank you very much",
            type = LessonType.LISTENING
        )
    )

    val categories = listOf(
        LessonCategory(
            id = "speaking",
            title = "Speaking",
            emoji = "🎤",
            lessons = listOf(
                LessonItem("Self Introduction", LessonType.SPEAKING, 30),
                LessonItem("Daily Conversations", LessonType.SPEAKING, 40),
                LessonItem("Asking Questions", LessonType.SPEAKING, 35)
            )
        ),
        LessonCategory(
            id = "listening",
            title = "Listening",
            emoji = "👂",
            lessons = listOf(
                LessonItem("Basic Phrases", LessonType.LISTENING, 30),
                LessonItem("Numbers & Time", LessonType.LISTENING, 35)
            )
        ),
        LessonCategory(
            id = "vocabulary",
            title = "Vocabulary",
            emoji = "📖",
            lessons = listOf(
                LessonItem("Common Words", LessonType.MULTIPLE_CHOICE, 25),
                LessonItem("Greetings", LessonType.MULTIPLE_CHOICE, 30),
                LessonItem("Grammar Basics", LessonType.MULTIPLE_CHOICE, 40)
            )
        )
    )

    fun getQuestions(type: LessonType): List<Question> = when (type) {
        LessonType.SPEAKING -> speakingQuestions
        LessonType.LISTENING -> listeningQuestions
        LessonType.MULTIPLE_CHOICE -> multipleChoiceQuestions
    }
}
