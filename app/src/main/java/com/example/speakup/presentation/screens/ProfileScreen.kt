package com.example.speakup.presentation.screens

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.speakup.core.theme.AppBackground
import com.example.speakup.core.theme.BorderGray
import com.example.speakup.core.theme.CardWhite
import com.example.speakup.core.theme.CorrectGreen
import com.example.speakup.core.theme.Primary
import com.example.speakup.core.theme.StreakOrange
import com.example.speakup.core.theme.TextDark
import com.example.speakup.core.theme.TextLight
import com.example.speakup.core.theme.XpBlue
import com.example.speakup.data.model.UserModel
import com.example.speakup.presentation.viewmodel.UserViewModel

private data class BadgeData(
    val emoji: String,
    val title: String,
    val description: String,
    val requiredXp: Int = 0,
    val requiredStreak: Int = 0
)

private val badges = listOf(
    BadgeData("🔥", "첫 연속", "1일 연속 학습", requiredStreak = 1),
    BadgeData("⚡", "7일 연속", "7일 연속 학습", requiredStreak = 7),
    BadgeData("🌟", "100 XP", "100 XP 달성", requiredXp = 100),
    BadgeData("💎", "500 XP", "500 XP 달성", requiredXp = 500),
    BadgeData("🎓", "고급 달성", "1000 XP 달성", requiredXp = 1000)
)

@Composable
fun ProfileScreen(
    userViewModel: UserViewModel,
    modifier: Modifier = Modifier
) {
    val user by userViewModel.user.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(AppBackground)
            .verticalScroll(rememberScrollState())
    ) {
        // Profile header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                // Avatar circle
                Image(
                    painter = painterResource(id = user.levelImageRes),
                    contentDescription = user.levelLabel,
                    modifier = Modifier
                        .size(80.dp)
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = user.name,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextDark
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "레벨: ${user.levelLabel}",
                    fontSize = 14.sp,
                    color = TextLight
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Stats grid
        Text(
            text = "통계",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = TextDark,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatTile(emoji = "⚡", value = "${user.xp}", label = "총 XP", color = XpBlue, modifier = Modifier.weight(1f))
            StatTile(emoji = "🔥", value = "${user.streak}", label = "연속 일수", color = StreakOrange, modifier = Modifier.weight(1f))
            StatTile(emoji = "🎯", value = user.levelLabel, label = "레벨", color = CorrectGreen, modifier = Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Daily goal
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(CardWhite)
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "📅 오늘의 목표", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = TextDark)
                Text(
                    text = "${user.xp % user.dailyGoal} / ${user.dailyGoal} XP",
                    fontSize = 13.sp,
                    color = Primary,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            LinearProgressIndicator(
                progress = { ((user.xp % user.dailyGoal).toFloat() / user.dailyGoal).coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = Primary,
                trackColor = BorderGray
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Badges
        Text(
            text = "업적",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = TextDark,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
        Spacer(modifier = Modifier.height(8.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(CardWhite)
        ) {
            badges.forEachIndexed { index, badge ->
                val unlocked = (badge.requiredXp > 0 && user.xp >= badge.requiredXp) ||
                        (badge.requiredStreak > 0 && user.streak >= badge.requiredStreak)

                BadgeTile(badge = badge, unlocked = unlocked)

                if (index < badges.size - 1) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .padding(horizontal = 16.dp)
                            .background(BorderGray)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun StatTile(
    emoji: String,
    value: String,
    label: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(color.copy(alpha = 0.1f))
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = emoji, fontSize = 24.sp)
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = color
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(text = label, fontSize = 11.sp, color = TextLight)
    }
}

@Composable
private fun BadgeTile(
    badge: BadgeData,
    unlocked: Boolean
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (unlocked) 1f else 0.4f)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = badge.emoji, fontSize = 28.sp)
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = badge.title,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = TextDark
            )
            Text(
                text = badge.description,
                fontSize = 12.sp,
                color = TextLight
            )
        }
        if (unlocked) {
            Text(text = "✅", fontSize = 18.sp)
        } else {
            Text(text = "🔒", fontSize = 18.sp)
        }
    }
}
