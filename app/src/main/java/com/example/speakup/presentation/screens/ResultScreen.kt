package com.example.speakup.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.speakup.core.theme.AppBackground
import com.example.speakup.core.theme.CorrectGreen
import com.example.speakup.core.theme.Primary
import com.example.speakup.core.theme.StreakOrange
import com.example.speakup.core.theme.TextDark
import com.example.speakup.core.theme.TextLight
import com.example.speakup.core.theme.XpBlue
import com.example.speakup.data.model.LessonResult

@Composable
fun ResultScreen(
    result: LessonResult,
    onContinue: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(48.dp))

        // Trophy emoji based on score
        Text(
            text = when {
                result.percentage >= 90 -> "🏆"
                result.percentage >= 70 -> "🌟"
                result.percentage >= 50 -> "👍"
                else -> "💪"
            },
            fontSize = 72.sp
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "레슨 완료!",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = TextDark
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = result.feedbackMessage,
            fontSize = 18.sp,
            color = Primary,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(40.dp))

        // Stats row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatCard(
                emoji = "✅",
                value = "${result.score}/${result.totalQuestions}",
                label = "정답",
                bgColor = CorrectGreen.copy(alpha = 0.12f),
                textColor = CorrectGreen,
                modifier = Modifier.weight(1f)
            )
            StatCard(
                emoji = "⚡",
                value = "+${result.xpEarned} XP",
                label = "획득 XP",
                bgColor = XpBlue.copy(alpha = 0.12f),
                textColor = XpBlue,
                modifier = Modifier.weight(1f)
            )
            StatCard(
                emoji = "🎯",
                value = "${result.percentage}%",
                label = "정확도",
                bgColor = StreakOrange.copy(alpha = 0.12f),
                textColor = StreakOrange,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        Button(
            onClick = onContinue,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Primary)
        ) {
            Text(
                text = "계속 학습하기",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun StatCard(
    emoji: String,
    value: String,
    label: String,
    bgColor: Color,
    textColor: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(bgColor)
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = emoji, fontSize = 24.sp)
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = value,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = textColor,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                fontSize = 12.sp,
                color = TextLight,
                textAlign = TextAlign.Center
            )
        }
    }
}
