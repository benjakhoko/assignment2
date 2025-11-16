// app/src/main/java/com/example/locallanguagelearner/ui/screens/SettingsScreen.kt
package com.example.locallanguagelearner.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.compose.runtime.saveable.rememberSaveable

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(navController: NavController) {
    // In a full app these would be saved in DataStore / SharedPreferences.
    var phoneticEnabled by rememberSaveable { mutableStateOf(true) }
    var audioAutoplay by rememberSaveable { mutableStateOf(false) }
    var selectedLanguage by rememberSaveable { mutableStateOf("Chichewa") } // allow other languages later

    Scaffold(
        topBar = { CenterAlignedTopAppBar(title = { Text("Settings") }) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Show phonetic transcription", style = MaterialTheme.typography.bodyLarge)
                Switch(checked = phoneticEnabled, onCheckedChange = { phoneticEnabled = it })
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Auto-play audio on item open", style = MaterialTheme.typography.bodyLarge)
                Switch(checked = audioAutoplay, onCheckedChange = { audioAutoplay = it })
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text("Target language", style = MaterialTheme.typography.titleMedium)

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { selectedLanguage = "Chichewa" }) { Text("Chichewa") }
                Button(onClick = { selectedLanguage = "Other" }) { Text("Other") }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text("Selected: $selectedLanguage", style = MaterialTheme.typography.bodyMedium)

            Spacer(modifier = Modifier.height(24.dp))
            Button(onClick = { navController.popBackStack() }) { Text("Back") }
        }
    }
}
