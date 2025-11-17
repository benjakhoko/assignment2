package com.example.locallanguagelearner.screens

import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember

// CORRECT CODE - Using `remember` to preserve state
@Composable
fun GoodCounter() {
    // The `count` variable will now be remembered across recompositions
    val count = remember { mutableStateOf(0) }

    Button(onClick = { count.value++ }) {
        Text(text = "Count is: ${count.value}")
    }
}