package com.example.speakup.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.speakup.data.model.LessonResult
import com.example.speakup.data.model.LessonType
import com.example.speakup.presentation.screens.ConversationScreen
import com.example.speakup.presentation.screens.LessonScreen
import com.example.speakup.presentation.screens.NavigationScreen
import com.example.speakup.presentation.screens.OnboardingScreen
import com.example.speakup.presentation.screens.ResultScreen
import com.example.speakup.presentation.screens.SplashScreen
import com.example.speakup.presentation.viewmodel.UserViewModel

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Onboarding : Screen("onboarding")
    object Home : Screen("home")
    object Lesson : Screen("lesson/{type}") {
        fun createRoute(type: String) = "lesson/$type"
    }
    object Result : Screen("result/{score}/{total}/{xp}") {
        fun createRoute(score: Int, total: Int, xp: Int) = "result/$score/$total/$xp"
    }
    object Conversation : Screen("conversation?scenarioId={scenarioId}") {
        fun createRoute(scenarioId: String? = null) =
            if (scenarioId != null) "conversation?scenarioId=$scenarioId" else "conversation"
    }
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val userViewModel: UserViewModel = viewModel()

    NavHost(navController = navController, startDestination = Screen.Splash.route) {

        composable(Screen.Splash.route) {
            SplashScreen(onFinished = {
                navController.navigate(Screen.Onboarding.route) {
                    popUpTo(Screen.Splash.route) { inclusive = true }
                }
            })
        }

        composable(Screen.Onboarding.route) {
            OnboardingScreen(
                userViewModel = userViewModel,
                onContinue = {
                    navController.navigate(Screen.Home.route)
                }
            )
        }

        composable(Screen.Home.route) {
            NavigationScreen(
                userViewModel = userViewModel,
                onNavigateToLesson = { type ->
                    navController.navigate(Screen.Lesson.createRoute(type))
                },
                onNavigateToConversation = {
                    navController.navigate(Screen.Conversation.createRoute())
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.Conversation.route,
            arguments = listOf(
                navArgument("scenarioId") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                }
            )
        ) { backStackEntry ->
            val scenarioId = backStackEntry.arguments?.getString("scenarioId")
            ConversationScreen(
                scenarioId = scenarioId,
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.Lesson.route,
            arguments = listOf(navArgument("type") { type = NavType.StringType })
        ) { backStackEntry ->
            val typeStr = backStackEntry.arguments?.getString("type") ?: "speaking"
            LessonScreen(
                lessonType = typeStr,
                userViewModel = userViewModel,
                onComplete = { result ->
                    navController.navigate(
                        Screen.Result.createRoute(result.score, result.totalQuestions, result.xpEarned)
                    ) {
                        popUpTo(Screen.Lesson.route) { inclusive = true }
                    }
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.Result.route,
            arguments = listOf(
                navArgument("score") { type = NavType.IntType },
                navArgument("total") { type = NavType.IntType },
                navArgument("xp") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val score = backStackEntry.arguments?.getInt("score") ?: 0
            val total = backStackEntry.arguments?.getInt("total") ?: 0
            val xp = backStackEntry.arguments?.getInt("xp") ?: 0
            ResultScreen(
                result = LessonResult(score, total, xp),
                onContinue = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Home.route) { inclusive = true }
                    }
                }
            )
        }
    }
}
