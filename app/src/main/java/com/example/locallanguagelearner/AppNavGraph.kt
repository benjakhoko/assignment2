package com.example.locallanguagelearner.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.locallanguagelearner.ui.screens.*

@Composable
fun AppNavGraph() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "home") {
        composable("home") {
            HomeScreen(navController)
        }
        composable(
            "lesson/{lessonId}",
            arguments = listOf(navArgument("lessonId") { type = NavType.StringType })
        ) { backStackEntry ->
            val lessonId = backStackEntry.arguments?.getString("lessonId") ?: ""
            LessonScreen(navController, lessonId)
        }
        // ... inside your AppNavGraph composable ...

        composable("quiz/{lessonId}",
            arguments = listOf(navArgument("lessonId") { type = NavType.StringType })
        ) { backStackEntry ->
            // FIX: Extract the lessonId from the backStackEntry's arguments
            val lessonId = backStackEntry.arguments?.getString("lessonId") ?: ""

            // FIX: Pass the parameters in the correct order: lessonId, then navController
            QuizScreen(lessonId, navController)
        }

// ... rest of the file ...
        composable("search") { SearchScreen(navController) }
        composable("settings") { SettingsScreen(navController) }
    }
}
