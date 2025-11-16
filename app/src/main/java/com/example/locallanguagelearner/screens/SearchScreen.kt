// app/src/main/java/com/example/locallanguagelearner/ui/screens/SearchScreen.kt
package com.example.locallanguagelearner.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.locallanguagelearner.data.LocalRepository
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(navController: NavController) {
    val ctx = LocalContext.current
    val repo = remember { LocalRepository(ctx) }

    var allItems by remember { mutableStateOf<List<com.example.locallanguagelearner.data.LessonItem>>(emptyList()) }
    var query by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        scope.launch {
            try {
                val topics = repo.loadLessons().topics
                allItems = topics.flatMap { t -> t.lessons.flatMap { l -> l.items } }
            } catch (_: Exception) { /* ignore */ }
        }
    }

    val results = remember(query, allItems) {
        if (query.isBlank()) allItems
        else allItems.filter {
            it.word.contains(query, ignoreCase = true) ||
                    it.translation.contains(query, ignoreCase = true) ||
                    (it.example?.contains(query, ignoreCase = true) ?: false)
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
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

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
                                Text(text = item.example!!, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }
        }
    }
}
