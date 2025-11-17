package com.example.locallanguagelearner.screens

import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

// BEST PRACTICE - Using property delegates for cleaner state access
@Composable
fun BestCounter() {
    // The `by` keyword delegates the getter/setter to the MutableState object
    var count by remember { mutableStateOf(0) }

    Button(onClick = { count++ }) { // No .value needed
        Text(text = "Count is: ${count}") // No .value needed
    }
}