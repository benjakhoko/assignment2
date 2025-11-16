package com.example.locallanguagelearner.ui.screens

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.locallanguagelearner.data.LocalRepository
import kotlinx.coroutines.launch

private const val TAG = "HomeScreen"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(navController: NavController) {
    val ctx = LocalContext.current
    val repo = remember { LocalRepository(ctx) }

    // UI state
    var loading by remember { mutableStateOf(true) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var topicsCount by remember { mutableStateOf(0) }            // summary stat
    var lessonsCount by remember { mutableStateOf(0) }          // summary stat
    var firstLessonId by remember { mutableStateOf<String?>(null) }

    // language selector
    var expanded by remember { mutableStateOf(false) }
    var selectedLanguage by rememberSaveable { mutableStateOf("Chichewa") }
    val availableLanguages = listOf("Chichewa", "English", "Tonga", "Other")

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    // Load data once so we can navigate to the first lesson and show stats
    LaunchedEffect(Unit) {
        loading = true
        try {
            val bundle = repo.loadLessons()
            topicsCount = bundle.topics.size
            lessonsCount = bundle.topics.flatMap { it.lessons }.size
            // find first lesson id if present
            firstLessonId = bundle.topics
                .flatMap { it.lessons }
                .firstOrNull()
                ?.id
        } catch (e: Exception) {
            Log.e(TAG, "loadLessons failed", e)
            errorMsg = e.localizedMessage ?: e.message
            topicsCount = 0
            lessonsCount = 0
            firstLessonId = null
        } finally {
            loading = false
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(title = { Text("Local Language Learner", fontWeight = FontWeight.SemiBold) })
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Box(modifier = Modifier
            .padding(innerPadding)
            .fillMaxSize()
            .padding(16.dp)) {

            Column(modifier = Modifier.fillMaxWidth()) {

                // Welcome card
                Card(
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(listOf(Color(0xFF7F00FF), Color(0xFFFF007F)))
                            )
                            .padding(16.dp)
                    ) {
                        Column(modifier = Modifier.align(Alignment.CenterStart)) {
                            Text("Welcome to the Local Language Learner",
                                color = Color.White,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("${topicsCount} topics • ${lessonsCount} lessons",
                                color = Color.White.copy(alpha = 0.95f),
                                style = MaterialTheme.typography.bodyMedium)
                            Spacer(modifier = Modifier.height(12.dp))
                            // small CTA row inside the card
                            Row {
                                Button(onClick = {
                                    // Get Started action: navigate to the first lesson if available
                                    if (!firstLessonId.isNullOrEmpty()) {
                                        navController.navigate("lesson/${firstLessonId}")
                                    } else {
                                        scope.launch {
                                            snackbarHostState.showSnackbar("No lessons available yet.")
                                        }
                                    }
                                }) {
                                    Text("Get started")
                                }

                                Spacer(modifier = Modifier.width(8.dp))

                                Button(onClick = {
                                    // Quiz button: start quiz for first lesson (if available)
                                    if (!firstLessonId.isNullOrEmpty()) {
                                        navController.navigate("quiz/${firstLessonId}")
                                    } else {
                                        scope.launch {
                                            snackbarHostState.showSnackbar("No quiz available (no lessons).")
                                        }
                                    }
                                }) {
                                    Text("Quiz")
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Language selector row
                Text("Select language to learn", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(8.dp))

                Box {
                    // Simple anchor button for dropdown
                    Button(onClick = { expanded = true }) {
                        Text(selectedLanguage)
                    }
                    DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        availableLanguages.forEach { lang ->
                            DropdownMenuItem(text = { Text(lang) }, onClick = {
                                selectedLanguage = lang
                                expanded = false
                                // optionally persist or notify other screens of language selection
                                scope.launch {
                                    snackbarHostState.showSnackbar("Selected: $lang")
                                }
                            })
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Status / debugging area and manual controls
                if (loading) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Loading lessons...")
                    }
                } else {
                    if (errorMsg != null) {
                        Text("Error loading lessons: $errorMsg", color = MaterialTheme.colorScheme.error)
                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    // Quick action buttons
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Button(onClick = {
                            // Open Search screen
                            navController.navigate("search")
                        }) {
                            Text("Search words")
                        }

                        Button(onClick = {
                            navController.navigate("settings")
                        }) {
                            Text("Settings")
                        }
                    }
                }
            }
        }
    }
}
