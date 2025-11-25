package com.example.locallanguagelearner.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.locallanguagelearner.screens.HomeScreen
import com.example.locallanguagelearner.screens.LessonScreen
import com.example.locallanguagelearner.screens.QuizScreen
import com.example.locallanguagelearner.screens.RecordScreen
import com.example.locallanguagelearner.screens.SearchScreen
import com.example.locallanguagelearner.screens.SettingsScreen

@Composable
fun AppNavGraph() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "home") {
        composable("home") {
            HomeScreen(navController = navController)
        }

        composable(
            route = "lesson/{lessonId}",
            arguments = listOf(navArgument("lessonId") { type = NavType.StringType })
        ) { backStackEntry ->
            val lessonId = backStackEntry.arguments?.getString("lessonId") ?: ""
            LessonScreen(lessonId = lessonId)
        }

        composable(
            route = "quiz/{lessonId}",
            arguments = listOf(navArgument("lessonId") { type = NavType.StringType })
        ) { backStackEntry ->
            val lessonId = backStackEntry.arguments?.getString("lessonId") ?: ""
            // IMPORTANT: pass navController first, then lessonId (match QuizScreen signature below)
            QuizScreen(navController = navController, lessonId = lessonId)
        }

        composable("search") { SearchScreen() }
        composable("settings") { SettingsScreen(navController = navController) }
        composable("record") { RecordScreen() }
    }
}
