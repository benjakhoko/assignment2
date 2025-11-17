package com.example.locallanguagelearner.ui.screens

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import com.example.locallanguagelearner.data.Lesson
import kotlinx.coroutines.launch

private const val TAG = "HomeScreen"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(navController: NavController) {
    val ctx = LocalContext.current
    val repo = remember { LocalRepository(ctx) }

    // Local mutable topics list we can modify (in-memory)
    val localTopics = remember { mutableStateListOf<Topic>() }

    // UI state
    var loading by remember { mutableStateOf(true) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    // derived stats (computed from localTopics)
    val topicsCount: Int by remember { derivedStateOf { localTopics.size } }
    val lessonsCount: Int by remember { derivedStateOf { localTopics.sumOf { it.lessons.size } } }
    val firstLessonId: String? by remember {
        derivedStateOf {
            localTopics.flatMap { it.lessons }.firstOrNull()?.id
        }
    }

    // language selector
    var expanded by remember { mutableStateOf(false) }
    var selectedLanguage by rememberSaveable { mutableStateOf("Chichewa") }
    val availableLanguages = listOf("Chichewa", "English", "Tonga", "Other")

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    // Add-lesson dialog trigger
    var showAddDialog by remember { mutableStateOf(false) }

    // Load data once into localTopics (so editing affects UI immediately)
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
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }) {
                Text("+")
            }
        }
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

                        Button(onClick = { showAddDialog = true }) {
                            Text("Add lesson")
                        }
                    }
                }
            }

            // show AddLessonDialog when requested
            if (showAddDialog) {
                AddLessonDialog(
                    repo = repo,
                    onClose = {
                        // Close dialog and reload UI state from repository
                        showAddDialog = false
                        scope.launch {
                            try {
                                val bundle = repo.loadLessons()
                                localTopics.clear()
                                localTopics.addAll(bundle.topics)
                                snackbarHostState.showSnackbar("Lesson saved")
                            } catch (e: Exception) {
                                Log.e(TAG, "loadLessons after add failed", e)
                                snackbarHostState.showSnackbar("Saved but failed to refresh: ${e.localizedMessage ?: e.message}")
                            }
                        }
                    },
                    onCancel = {
                        // just close dialog, no reload
                        showAddDialog = false
                    }
                )
            }
        }
    }
}

/**
 * AddLessonDialog - reusable dialog to add a lesson (either to an existing topic or a new topic).
 *
 * - repo: repository used to persist
 * - onClose: called after a successful save (parent usually reloads UI)
 * - onCancel: called when the user cancels/dismisses the dialog
 */
@Composable
fun AddLessonDialog(
    repo: LocalRepository,
    onClose: () -> Unit,
    onCancel: () -> Unit
) {
    val scope = rememberCoroutineScope()

    // local UI state inside dialog
    var loadingTopics by remember { mutableStateOf(true) }
    var loadError by remember { mutableStateOf<String?>(null) }
    val topics = remember { mutableStateListOf<Topic>() }

    // form fields (rememberSaveable so they survive config changes)
    var addToExistingTopicId by rememberSaveable { mutableStateOf<String?>(null) }
    var newTopicTitle by rememberSaveable { mutableStateOf("") }
    var newTopicId by rememberSaveable { mutableStateOf("") }
    var newLessonTitle by rememberSaveable { mutableStateOf("") }
    var newLessonId by rememberSaveable { mutableStateOf("") }
    var saving by remember { mutableStateOf(false) }
    var saveError by remember { mutableStateOf<String?>(null) }

    // Load existing topics for selection inside the dialog
    LaunchedEffect(repo) {
        loadingTopics = true
        try {
            val bundle = repo.loadLessons()
            topics.clear()
            topics.addAll(bundle.topics)
            loadError = null
        } catch (e: Exception) {
            Log.e(TAG, "AddLessonDialog: loadTopics failed", e)
            loadError = e.localizedMessage ?: e.message
            topics.clear()
        } finally {
            loadingTopics = false
        }
    }

    // Basic validation: require lesson title
    val canSave by remember {
        derivedStateOf {
            newLessonTitle.isNotBlank() && !saving
        }
    }

    AlertDialog(
        onDismissRequest = { onCancel() },
        title = { Text("Add a new lesson") },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                if (loadingTopics) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Loading topics...")
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                } else {
                    if (loadError != null) {
                        Text("Failed to load topics: $loadError", color = MaterialTheme.colorScheme.error)
                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    Text("Add to existing topic (optional):")
                    if (topics.isNotEmpty()) {
                        Column {
                            topics.forEach { t ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            addToExistingTopicId = t.id
                                            // clear new-topic fields when selecting existing
                                            newTopicTitle = ""
                                            newTopicId = ""
                                        }
                                        .padding(vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(
                                        selected = (addToExistingTopicId == t.id),
                                        onClick = {
                                            addToExistingTopicId = t.id
                                            newTopicTitle = ""
                                            newTopicId = ""
                                        }
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(text = t.title)
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Or create a new topic:")
                        OutlinedTextField(
                            value = newTopicTitle,
                            onValueChange = { newTopicTitle = it },
                            label = { Text("Topic title") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = newTopicId,
                            onValueChange = { newTopicId = it },
                            label = { Text("Topic id (optional)") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else {
                        Text("No topics yet. Create one below:")
                        OutlinedTextField(
                            value = newTopicTitle,
                            onValueChange = { newTopicTitle = it },
                            label = { Text("Topic title") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = newTopicId,
                            onValueChange = { newTopicId = it },
                            label = { Text("Topic id (optional)") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text("Lesson details:")
                    OutlinedTextField(
                        value = newLessonTitle,
                        onValueChange = { newLessonTitle = it },
                        label = { Text("Lesson title") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newLessonId,
                        onValueChange = { newLessonId = it },
                        label = { Text("Lesson id (optional)") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))
                    if (saveError != null) {
                        Text("Failed to save: $saveError", color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    // perform save
                    scope.launch {
                        saving = true
                        saveError = null
                        try {
                            // Determine final topic and lesson ids/titles
                            val finalTopicId: String
                            val finalTopicTitle: String

                            if (!addToExistingTopicId.isNullOrEmpty()) {
                                finalTopicId = addToExistingTopicId!!
                                finalTopicTitle = topics.find { it.id == finalTopicId }?.title ?: finalTopicId
                            } else {
                                finalTopicId =
                                    if (newTopicId.isBlank()) newTopicTitle.replace("\\s+".toRegex(), "_").lowercase() else newTopicId
                                finalTopicTitle = if (newTopicTitle.isBlank()) finalTopicId else newTopicTitle
                            }

                            val finalLessonId =
                                if (newLessonId.isBlank()) newLessonTitle.replace("\\s+".toRegex(), "_").lowercase() else newLessonId
                            val finalLessonTitle = if (newLessonTitle.isBlank()) finalLessonId else newLessonTitle

                            // persist
                            repo.addUserLesson(
                                topicId = finalTopicId,
                                topicTitle = finalTopicTitle,
                                lessonId = finalLessonId,
                                lessonTitle = finalLessonTitle
                            )

                            // notify parent to reload & close
                            onClose()
                        } catch (e: Exception) {
                            Log.e(TAG, "AddLessonDialog: save failed", e)
                            saveError = e.localizedMessage ?: e.message
                        } finally {
                            saving = false
                        }
                    }
                },
                enabled = canSave
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = { onCancel() }) {
                Text("Cancel")
            }
        }
    )
}
