package com.example.speakup.presentation.screens

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.speakup.core.theme.Primary
import com.example.speakup.core.theme.TextLight
import com.example.speakup.presentation.viewmodel.UserViewModel

private data class NavTab(
    val label: String,
    val icon: ImageVector
)

private val tabs = listOf(
    NavTab("홈", Icons.Default.Home),
    NavTab("레슨", Icons.Default.List),
    NavTab("프로필", Icons.Default.Person)
)

@Composable
fun NavigationScreen(
    userViewModel: UserViewModel,
    onNavigateToLesson: (String) -> Unit,
    onNavigateToConversation: () -> Unit = {},
    onBack: () -> Unit = {}
) {
    var selectedTab by remember { mutableIntStateOf(0) }

    Scaffold(
        bottomBar = {
            NavigationBar(containerColor = Color.White) {
                tabs.forEachIndexed { index, tab ->
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        icon = {
                            Icon(imageVector = tab.icon, contentDescription = tab.label)
                        },
                        label = {
                            Text(
                                text = tab.label,
                                fontSize = 12.sp,
                                fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Primary,
                            selectedTextColor = Primary,
                            unselectedIconColor = TextLight,
                            unselectedTextColor = TextLight,
                            indicatorColor = Primary.copy(alpha = 0.1f)
                        )
                    )
                }
            }
        }
    ) { paddingValues ->
        when (selectedTab) {
            0 -> HomeScreen(
                userViewModel = userViewModel,
                onNavigateToLesson = onNavigateToLesson,
                onNavigateToConversation = onNavigateToConversation,
                onBack = onBack,
                modifier = Modifier.padding(paddingValues)
            )
            1 -> LessonsScreen(
                onNavigateToLesson = onNavigateToLesson,
                modifier = Modifier.padding(paddingValues)
            )
            2 -> ProfileScreen(
                userViewModel = userViewModel,
                modifier = Modifier.padding(paddingValues)
            )
        }
    }
}
