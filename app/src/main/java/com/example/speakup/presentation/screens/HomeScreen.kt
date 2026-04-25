package com.example.speakup.presentation.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.tooling.preview.Preview
import com.example.speakup.data.model.UserLevel
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.speakup.core.theme.AppBackground
import com.example.speakup.core.theme.Primary
import com.example.speakup.core.theme.PrimaryDark
import com.example.speakup.core.theme.StreakOrange
import com.example.speakup.core.theme.TextDark
import com.example.speakup.core.theme.TextLight
import com.example.speakup.core.theme.XpBlue
import com.example.speakup.presentation.viewmodel.UserViewModel

private data class LessonCardData(
    val emoji: String,
    val title: String,
    val xpReward: Int,
    val type: String,
    val gradient: List<Color>
)

private val lessonCards = listOf(
    LessonCardData("🎤", "Speaking Practice", 30, "speaking", listOf(Color(0xFF58CC02), Color(0xFF46A302))),
    LessonCardData("👂", "Listening Practice", 25, "listening", listOf(Color(0xFF1CB0F6), Color(0xFF0099DD))),
    LessonCardData("📖", "Vocabulary Quiz", 20, "multiple_choice", listOf(Color(0xFFFF9600), Color(0xFFE68900)))
)

@Composable
fun HomeScreen(
    userViewModel: UserViewModel,
    onNavigateToLesson: (String) -> Unit,
    onNavigateToConversation: () -> Unit = {},
    onBack: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val user by userViewModel.user.collectAsState()
    val progress = (user.xp % user.dailyGoal).toFloat() / user.dailyGoal

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(AppBackground)
            .verticalScroll(rememberScrollState())
    ) {
        // Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(Primary, PrimaryDark)))
                .padding(24.dp)
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "뒤로가기",
                            tint = Color.White
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Image(
                        painter = painterResource(id = user.levelImageRes),
                        contentDescription = user.levelLabel,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(8.dp)),
                        contentScale = user.levelContentScale
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "안녕하세요, ${user.name}!",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = user.levelLabel,
                            fontSize = 13.sp,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    // Streak badge
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = "🔥", fontSize = 24.sp)
                        Text(
                            text = "${user.streak}일",
                            fontSize = 12.sp,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Daily goal progress
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "오늘의 목표",
                        fontSize = 13.sp,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                    Text(
                        text = "${user.xp % user.dailyGoal} / ${user.dailyGoal} XP",
                        fontSize = 13.sp,
                        color = Color.White.copy(alpha = 0.9f),
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { progress.coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = Color.White,
                    trackColor = Color.White.copy(alpha = 0.3f)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // XP stats row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatChip(
                emoji = "⚡",
                label = "${user.xp} XP",
                color = XpBlue,
                modifier = Modifier.weight(1f)
            )
            StatChip(
                emoji = "🔥",
                label = "${user.streak}일 연속",
                color = StreakOrange,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "오늘의 레슨",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = TextDark,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
        Spacer(modifier = Modifier.height(12.dp))

        lessonCards.forEach { card ->
            LessonCard(card = card, onClick = { onNavigateToLesson(card.type) })
            Spacer(modifier = Modifier.height(12.dp))
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "오늘의 대화",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = TextDark,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
        Spacer(modifier = Modifier.height(12.dp))

        DailySpeak(onClick = onNavigateToConversation)

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun StatChip(
    emoji: String,
    label: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .background(color.copy(alpha = 0.12f), RoundedCornerShape(8.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Text(text = emoji, fontSize = 18.sp)
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = color
        )
    }
}

@Preview(showBackground = true, name = "HomeScreen - 초급")
@Composable
private fun HomeScreenPreviewBeginner() {
    HomeScreen(
        userViewModel = UserViewModel(),
        onNavigateToLesson = {},
        onBack = {}
    )
}

@Preview(showBackground = true, name = "HomeScreen - 중급")
@Composable
private fun HomeScreenPreviewIntermediate() {
    val viewModel = UserViewModel().also { vm ->
        vm.setLevel(UserLevel.INTERMEDIATE)
        repeat(35) { vm.addXp(1) }
        repeat(5) { vm.incrementStreak() }
    }
    HomeScreen(
        userViewModel = viewModel,
        onNavigateToLesson = {},
        onBack = {}
    )
}

private val dailySpeakPhrases = listOf(
    "How was your day today?",
    "Can you recommend a good restaurant?",
    "I'd like to make a reservation, please.",
    "What do you usually do on weekends?",
    "Could you speak more slowly, please?"
)

@Composable
private fun DailySpeak(onClick: () -> Unit) {
    val phrase = dailySpeakPhrases[
        (System.currentTimeMillis() / 86_400_000 % dailySpeakPhrases.size).toInt()
    ]

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFFF3F0FF))
            .clickable(onClick = onClick)
            .padding(20.dp)
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = "🎙️", fontSize = 28.sp)
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "오늘의 문장",
                    fontSize = 13.sp,
                    color = Color(0xFF7C3AED),
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "\"$phrase\"",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1F1F1F)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFF7C3AED))
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "말하기 시작  ▶",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
    }
}

@Composable
private fun LessonCard(
    card: LessonCardData,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Brush.horizontalGradient(card.gradient))
            .clickable(onClick = onClick)
            .padding(20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = card.emoji, fontSize = 40.sp)
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = card.title,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "+${card.xpReward} XP",
                    fontSize = 13.sp,
                    color = Color.White.copy(alpha = 0.85f)
                )
            }
            Text(text = "▶", fontSize = 20.sp, color = Color.White)
        }

    }
}
