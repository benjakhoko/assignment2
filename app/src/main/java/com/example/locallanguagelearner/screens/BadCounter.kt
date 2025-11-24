package com.example.locallanguagelearner.screens

import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

// CORRECTED CODE - `remember` is used to preserve state across recompositions.
@Composable
fun BadCounter() {
    // By using `remember`, the `count` state will be preserved.
    // The `by` delegate provides getter/setter so you can use `count` directly.
    var count by remember { mutableStateOf(0) }

    Button(onClick = { count++ }) {
        Text(text = "Count is: ${'$'}count")
    }
}
