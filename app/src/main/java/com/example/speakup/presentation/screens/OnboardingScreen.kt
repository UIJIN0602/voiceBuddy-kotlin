package com.example.speakup.presentation.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.speakup.R
import com.example.speakup.core.theme.AppBackground
import com.example.speakup.core.theme.BorderGray
import com.example.speakup.core.theme.Primary
import com.example.speakup.core.theme.TextDark
import com.example.speakup.core.theme.TextLight
import com.example.speakup.data.model.UserLevel
import com.example.speakup.presentation.viewmodel.UserViewModel

private data class LevelOption(
    val level: UserLevel,
    val title: String,
    val description: String,
    val color: Color,
    val imageRes: Int,
    val contentScale: ContentScale = ContentScale.Crop
)

private val levelOptions = listOf(
    LevelOption(UserLevel.BEGINNER, "초급 (Beginner)", "영어를 처음 배우거나 기초를 다지고 싶어요", Color(0xFF58CC02), R.drawable.image_first),
    LevelOption(UserLevel.INTERMEDIATE, "중급 (Intermediate)", "기본적인 대화는 가능하지만 더 유창하게 말하고 싶어요", Color(0xFF1CB0F6), R.drawable.image_middle),
    LevelOption(UserLevel.ADVANCED, "고급 (Advanced)", "영어는 잘 하지만 원어민처럼 자연스럽게 말하고 싶어요", Color(0xFFFF9600), R.drawable.image_high, contentScale = ContentScale.Fit)
)

@Composable
fun OnboardingScreen(
    userViewModel: UserViewModel,
    onContinue: () -> Unit
) {
    val user by userViewModel.user.collectAsState()
    var selectedLevel by remember { mutableStateOf<UserLevel?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(60.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = "V", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color(0xFF333333), modifier = Modifier.offset(y = 2.dp))
//            Image(
//                painter = painterResource(id = R.drawable.ic_mic),
//                contentDescription = null,
//                modifier = Modifier.size(30.dp),
//                colorFilter = ColorFilter.tint(Color(0xFFF5A623))
//            )
            Text(text = "oice", fontSize = 36.sp, fontWeight = FontWeight.Bold, color = Color(0xFF333333))
            Text(text = "Buddy", fontSize = 36.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFF9500), modifier = Modifier.offset(x = 2.dp))
        }

        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "현재 영어 실력을 선택해주세요",
            fontSize = 16.sp,
            color = TextLight
        )

        Spacer(modifier = Modifier.height(40.dp))

        levelOptions.forEach { option ->
            LevelCard(
                option = option,
                isSelected = selectedLevel == option.level,
                onClick = { selectedLevel = option.level }
            )
            Spacer(modifier = Modifier.height(12.dp))
        }

        Spacer(modifier = Modifier.weight(1f))

        val buttonColor = selectedLevel?.let { level ->
            levelOptions.first { it.level == level }.color
        } ?: BorderGray

        Button(
            onClick = {
                selectedLevel?.let {
                    userViewModel.setLevel(it)
                    onContinue()
                }
            },
            enabled = selectedLevel != null,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = buttonColor,
                disabledContainerColor = BorderGray
            )
        ) {
            Text(
                text = "시작하기",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun LevelCard(
    option: LevelOption,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                border = BorderStroke(
                    width = if (isSelected) 2.dp else 1.dp,
                    color = if (isSelected) option.color else BorderGray
                ),
                shape = RoundedCornerShape(12.dp)
            )
            .background(
                color = if (isSelected) option.color.copy(alpha = 0.08f) else Color.White,
                shape = RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(id = option.imageRes),
            contentDescription = option.title,
            modifier = Modifier
                .size(56.dp)
                .clip(RoundedCornerShape(8.dp)),
            contentScale = option.contentScale
        )
        Spacer(modifier = Modifier.width(16.dp))
        Column {
            Text(
                text = option.title,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = TextDark
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = option.description,
                fontSize = 13.sp,
                color = TextLight
            )
        }
    }
}
