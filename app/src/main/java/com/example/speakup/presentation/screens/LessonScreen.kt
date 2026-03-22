package com.example.speakup.presentation.screens

import android.Manifest
import android.app.Application
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.speakup.core.theme.AppBackground
import com.example.speakup.core.theme.BorderGray
import com.example.speakup.core.theme.CardWhite
import com.example.speakup.core.theme.CorrectGreen
import com.example.speakup.core.theme.IncorrectRed
import com.example.speakup.core.theme.Primary
import com.example.speakup.core.theme.TextDark
import com.example.speakup.core.theme.TextLight
import com.example.speakup.data.model.LessonResult
import com.example.speakup.data.model.LessonType
import com.example.speakup.presentation.viewmodel.LessonViewModel

@Composable
fun LessonScreen(
    lessonType: String,
    userViewModel: com.example.speakup.presentation.viewmodel.UserViewModel,
    onComplete: (LessonResult) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val lessonViewModel: LessonViewModel = viewModel(
        factory = viewModelFactory {
            initializer { LessonViewModel(context.applicationContext as Application) }
        }
    )

    val type = when (lessonType) {
        "listening" -> LessonType.LISTENING
        "multiple_choice" -> LessonType.MULTIPLE_CHOICE
        else -> LessonType.SPEAKING
    }

    LaunchedEffect(lessonType) {
        lessonViewModel.loadLesson(type)
    }

    val state by lessonViewModel.state.collectAsState()

    LaunchedEffect(state.isComplete) {
        if (state.isComplete) {
            state.result?.let { result ->
                userViewModel.addXp(result.xpEarned)
                onComplete(result)
            }
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) lessonViewModel.startListening()
    }

    val question = state.questions.getOrNull(state.currentIndex)
    val totalQuestions = state.questions.size
    val progress = if (totalQuestions > 0) (state.currentIndex + 1).toFloat() / totalQuestions else 0f

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
    ) {
        // Top bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = TextDark
                )
            }
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .weight(1f)
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = Primary,
                trackColor = BorderGray
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "${state.currentIndex + 1}/${totalQuestions}",
                fontSize = 13.sp,
                color = TextLight,
                modifier = Modifier.padding(end = 8.dp)
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            question?.let { q ->
                Spacer(modifier = Modifier.height(16.dp))

                // Question card
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(CardWhite)
                        .padding(20.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = when (type) {
                                LessonType.SPEAKING -> "🎤 말해보세요"
                                LessonType.LISTENING -> "👂 듣고 타이핑하세요"
                                LessonType.MULTIPLE_CHOICE -> "❓ 정답을 고르세요"
                            },
                            fontSize = 13.sp,
                            color = Primary,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = q.prompt,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextDark,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Input area based on type
                when (type) {
                    LessonType.SPEAKING -> SpeakingInput(
                        state = state,
                        onStartListening = {
                            permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                        },
                        onStopListening = { lessonViewModel.stopListening() }
                    )

                    LessonType.LISTENING -> ListeningInput(
                        state = state,
                        onTypedAnswerChange = { lessonViewModel.updateTypedAnswer(it) },
                        onSubmit = { lessonViewModel.submitListeningAnswer() }
                    )

                    LessonType.MULTIPLE_CHOICE -> MultipleChoiceInput(
                        choices = q.choices ?: emptyList(),
                        state = state,
                        onSelectChoice = { lessonViewModel.selectChoice(it) }
                    )
                }

                // Feedback
                if (state.isAnswered) {
                    Spacer(modifier = Modifier.height(16.dp))
                    FeedbackBanner(
                        isCorrect = state.isCorrect,
                        correctAnswer = q.answer
                    )

                    if (type == LessonType.SPEAKING && state.isAnswered) {
                        Spacer(modifier = Modifier.height(8.dp))
                        SimilarityBar(similarity = state.similarity)
                    }
                }
            }
        }

        // Next button
        if (state.isAnswered) {
            Button(
                onClick = { lessonViewModel.nextQuestion() },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .height(56.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Primary)
            ) {
                Text(
                    text = if (state.currentIndex >= state.questions.size - 1) "완료!" else "다음",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
    }
}

@Composable
private fun SpeakingInput(
    state: com.example.speakup.presentation.viewmodel.LessonState,
    onStartListening: () -> Unit,
    onStopListening: () -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        // Mic button
        Box(
            modifier = Modifier
                .size(96.dp)
                .clip(CircleShape)
                .background(
                    when {
                        state.isListening -> Primary
                        state.isAnswered -> if (state.isCorrect) CorrectGreen else IncorrectRed
                        else -> Color(0xFFE8F5E9)
                    }
                )
                .clickable(enabled = !state.isAnswered) {
                    if (state.isListening) onStopListening() else onStartListening()
                },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Mic,
                contentDescription = "Microphone",
                tint = if (state.isListening || state.isAnswered) Color.White else Primary,
                modifier = Modifier.size(48.dp)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = when {
                state.isListening -> "🔴 듣는 중..."
                state.isAnswered -> ""
                else -> "마이크를 눌러 말하세요"
            },
            fontSize = 14.sp,
            color = if (state.isListening) IncorrectRed else TextLight
        )

        if (state.recognizedText.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "\"${state.recognizedText}\"",
                fontSize = 16.sp,
                color = TextDark,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun ListeningInput(
    state: com.example.speakup.presentation.viewmodel.LessonState,
    onTypedAnswerChange: (String) -> Unit,
    onSubmit: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        OutlinedTextField(
            value = state.typedAnswer,
            onValueChange = onTypedAnswerChange,
            label = { Text("여기에 입력하세요") },
            enabled = !state.isAnswered,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (!state.isAnswered) {
            Button(
                onClick = onSubmit,
                enabled = state.typedAnswer.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Primary)
            ) {
                Text("확인", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
        }
    }
}

@Composable
private fun MultipleChoiceInput(
    choices: List<String>,
    state: com.example.speakup.presentation.viewmodel.LessonState,
    onSelectChoice: (String) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        choices.forEach { choice ->
            val isSelected = state.selectedChoice == choice
            val bgColor = when {
                !state.isAnswered -> if (isSelected) Primary.copy(alpha = 0.1f) else Color.White
                isSelected && state.isCorrect -> CorrectGreen.copy(alpha = 0.15f)
                isSelected && !state.isCorrect -> IncorrectRed.copy(alpha = 0.15f)
                else -> Color.White
            }
            val borderColor = when {
                !state.isAnswered -> if (isSelected) Primary else BorderGray
                isSelected && state.isCorrect -> CorrectGreen
                isSelected && !state.isCorrect -> IncorrectRed
                else -> BorderGray
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(bgColor)
                    .border(1.dp, borderColor, RoundedCornerShape(12.dp))
                    .clickable(enabled = !state.isAnswered) { onSelectChoice(choice) }
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = choice,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = TextDark,
                    textAlign = TextAlign.Center
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun FeedbackBanner(isCorrect: Boolean, correctAnswer: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(if (isCorrect) CorrectGreen.copy(alpha = 0.15f) else IncorrectRed.copy(alpha = 0.12f))
            .padding(16.dp)
    ) {
        Column {
            Text(
                text = if (isCorrect) "✅ 정답이에요!" else "❌ 틀렸어요",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = if (isCorrect) CorrectGreen else IncorrectRed
            )
            if (!isCorrect) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "정답: $correctAnswer",
                    fontSize = 14.sp,
                    color = TextDark
                )
            }
        }
    }
}

@Composable
private fun SimilarityBar(similarity: Float) {
    val percent = (similarity * 100).toInt()
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = "발음 정확도: ", fontSize = 13.sp, color = TextLight)
            Text(
                text = "$percent%",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = if (similarity >= 0.8f) CorrectGreen else TextDark
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { similarity },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp)),
            color = if (similarity >= 0.8f) CorrectGreen else Color(0xFFFF9600),
            trackColor = BorderGray
        )
    }
}
