package com.example.locallanguagelearner.screens

import android.util.Log
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.locallanguagelearner.data.LessonItem
import com.example.locallanguagelearner.data.LocalRepository

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen() {
    val ctx = LocalContext.current
    val repo = remember { LocalRepository(ctx) }

    var query by remember { mutableStateOf("") }
    var allItems by remember { mutableStateOf<List<LessonItem>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        isLoading = true
        try {
            val topics = repo.loadLessons().topics
            allItems = topics.flatMap { t -> t.lessons.flatMap { l -> l.items } }
            errorMessage = null
        } catch (e: Exception) {
            Log.e("SearchScreen", "Error loading lesson items", e)
            errorMessage = "Failed to load search data."
        } finally {
            isLoading = false
        }
    }

    val results = remember(query, allItems) {
        if (query.isBlank()) {
            // Don't show any results until the user starts typing
            emptyList()
        } else {
            allItems.filter {
                it.word.contains(query, ignoreCase = true) ||
                        it.translation.contains(query, ignoreCase = true) ||
                        (it.example?.contains(query, ignoreCase = true) ?: false)
            }
        }
    }

    Scaffold(
        topBar = { CenterAlignedTopAppBar(title = { Text("Search") }) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(12.dp)
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                label = { Text("Search word or translation") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(12.dp))

            when {
                isLoading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
                errorMessage != null -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(text = errorMessage!!, color = MaterialTheme.colorScheme.error)
                    }
                }
                query.isNotBlank() && results.isEmpty() -> {
                     Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(text = "No results found for \"$query\"")
                    }
                }
                else -> {
                    LazyColumn(modifier = Modifier.fillMaxSize()) {
                        items(results) { item ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp)
                                    .clickable {
                                        // optionally navigate to lesson or show details
                                    }
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(text = item.word, style = MaterialTheme.typography.titleMedium)
                                    Text(text = item.translation, style = MaterialTheme.typography.bodyMedium)
                                    if (!item.example.isNullOrEmpty()) {
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(text = item.example, style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}