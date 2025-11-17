package com.example.locallanguagelearner.screens

import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf

// INCORRECT CODE - This will trigger the warning
@Composable
fun BadCounter() {
    // ⚠️ WARNING: Creating a state object during composition without using `remember`
    var count = mutableStateOf(0) // This line is the problem

    Button(onClick = { count.value++ }) {
        Text(text = "Count is: ${count.value}")
    }
}