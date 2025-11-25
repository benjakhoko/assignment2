package com.example.locallanguagelearner.screens

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.locallanguagelearner.data.LocalRepository
import com.example.locallanguagelearner.data.Topic
import kotlinx.coroutines.launch

private const val TAG = "HomeScreen"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(navController: NavController) {
    val ctx = LocalContext.current
    val repo = remember { LocalRepository(ctx) }

    val localTopics = remember { mutableStateListOf<Topic>() }

    var loading by remember { mutableStateOf(true) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val topicsCount: Int by remember { derivedStateOf { localTopics.size } }
    val lessonsCount: Int by remember { derivedStateOf { localTopics.sumOf { it.lessons.size } } }
    val firstLessonId: String? by remember {
        derivedStateOf {
            localTopics.flatMap { it.lessons }.firstOrNull()?.id
        }
    }

    var expanded by remember { mutableStateOf(false) }
    var selectedLanguage by rememberSaveable { mutableStateOf("Chichewa") }
    val availableLanguages = listOf("Chichewa", "English", "Tonga", "Other")

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        loading = true
        try {
            val bundle = repo.loadLessons()
            localTopics.clear()
            localTopics.addAll(bundle.topics)
            errorMsg = null
        } catch (e: Exception) {
            Log.e(TAG, "loadLessons failed", e)
            errorMsg = e.localizedMessage ?: e.message
            localTopics.clear()
        } finally {
            loading = false
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Local Language Learner", fontWeight = FontWeight.SemiBold) }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(16.dp)
        ) {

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
                            Text(
                                "Welcome to the Local Language Learner",
                                color = Color.White,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                "${topicsCount} topics • ${lessonsCount} lessons",
                                color = Color.White.copy(alpha = 0.95f),
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Row {
                                Button(onClick = {
                                    if (!firstLessonId.isNullOrEmpty()) {
                                        navController.navigate("lesson/${firstLessonId}")
                                    } else {
                                        scope.launch { snackbarHostState.showSnackbar("No lessons available yet.") }
                                    }
                                }) {
                                    Text("Get started")
                                }

                                Spacer(modifier = Modifier.width(8.dp))

                                Button(onClick = {
                                    if (!firstLessonId.isNullOrEmpty()) {
                                        navController.navigate("quiz/${firstLessonId}")
                                    } else {
                                        scope.launch { snackbarHostState.showSnackbar("No quiz available (no lessons).") }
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
                    Button(onClick = { expanded = true }) {
                        Text(selectedLanguage)
                    }
                    DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        availableLanguages.forEach { lang ->
                            DropdownMenuItem(text = { Text(lang) }, onClick = {
                                selectedLanguage = lang
                                expanded = false
                                scope.launch { snackbarHostState.showSnackbar("Selected: $lang") }
                            })
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Status / controls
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

                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Button(onClick = { navController.navigate("search") }) {
                            Text("Search words")
                        }

                        Button(onClick = { navController.navigate("settings") }) {
                            Text("Settings")
                        }

                        Button(onClick = { navController.navigate("record") }) {
                            Text("Record & Translate")
                        }
                    }
                }
            }
        }
    }
}
