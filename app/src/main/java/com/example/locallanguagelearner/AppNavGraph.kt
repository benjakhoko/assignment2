package com.example.locallanguagelearner.ui

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.locallanguagelearner.ui.screens.HomeScreen
import com.example.locallanguagelearner.ui.screens.LessonScreen
import com.example.locallanguagelearner.ui.screens.QuizScreen
import com.example.locallanguagelearner.ui.screens.SearchScreen
import com.example.locallanguagelearner.ui.screens.SettingsScreen

@Composable
fun AppNavGraph() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "home"
    ) {

        // Home
        composable("home") {
            HomeScreen(navController)
        }

        // Lesson view
        composable("lesson/{lessonId}") { entry ->
            val lessonId = entry.arguments?.getString("lessonId") ?: ""
            LessonScreen(lessonId, navController)
        }

        // Quiz
        composable("quiz/{lessonId}") { entry ->
            val lessonId = entry.arguments?.getString("lessonId") ?: ""
            QuizScreen(lessonId, navController)
        }

        // Search screen
        composable("search") {
            SearchScreen(navController)
        }

        // Settings
        composable("settings") {
            SettingsScreen(navController)
        }
    }
}
