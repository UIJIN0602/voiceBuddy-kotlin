package com.example.speakup.presentation.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import com.example.speakup.R
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.speakup.core.theme.CardWhite
import com.example.speakup.core.theme.Primary
import com.example.speakup.core.theme.PrimaryDark
import kotlinx.coroutines.delay

private val VoiceColor = Color(0xFF2AACB8)
private val BuddyColor = Color(0xFFF5A623)

@Composable
fun AppNameText() {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(text = "V", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = CardWhite, modifier = Modifier.offset(y = 2.dp))
        Image(
            painter = painterResource(id = R.drawable.ic_mic),
            contentDescription = null,
            modifier = Modifier.size(30.dp),
            colorFilter = ColorFilter.tint(CardWhite)
        )
        Text(text = "ice", fontSize = 36.sp, fontWeight = FontWeight.Bold, color = CardWhite)
        Text(text = "Buddy", fontSize = 36.sp, fontWeight = FontWeight.Bold, color = BuddyColor,modifier = Modifier.offset(x = 2.dp))
    }
}

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    var visible by remember { mutableStateOf(false) }
    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(durationMillis = 1000),
        label = "alpha"
    )

    LaunchedEffect(Unit) {
        visible = true
        delay(2000)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Primary, PrimaryDark)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.alpha(alpha)
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_splash_logo),
                contentDescription = null,
                modifier = Modifier.size(100.dp)
                    .offset(y = (20).dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            AppNameText()
            Spacer(modifier = Modifier.height(8.dp))
//            Text(
//                text = "영어 회화 연습",
//                fontSize = 16.sp,
//                color = Color.White.copy(alpha = 0.8f)
//            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun SplashScreenPreview() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Primary, PrimaryDark)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Image(
                painter = painterResource(id = R.drawable.ic_splash_logo),
                contentDescription = null,
                modifier = Modifier
                    .size(100.dp)
                    .offset(y = (20).dp)
            )
            AppNameText()
            Spacer(modifier = Modifier.height(8.dp))
//            Text(
//                fontSize = 16.sp,
//                color = Color.White.copy(alpha = 0.8f)
//            )
        }
    }
}
