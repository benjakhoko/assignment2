package com.example.locallanguagelearner

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import com.example.locallanguagelearner.ui.AppNavGraph
import com.example.locallanguagelearner.ui.theme.LocalLanguageLearnerTheme

class MainActivity : ComponentActivity() {

    // Permissions we want to ensure are granted for audio recording features.
    private val requiredPermissions = arrayOf(
        Manifest.permission.RECORD_AUDIO
    )

    // Launcher for requesting multiple permissions at once.
    private val requestPermissionsLauncher =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { result ->
            // result is Map<String, Boolean> where value = granted
            // You can examine the result and show UI or a dialog if permissions were denied.
            // For this starter app we simply continue — UI components should check permissions
            // right before recording and show a rationale if needed.
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Make the activity draw edge-to-edge (status/navigation bars translucent)
        enableEdgeToEdge()

        // Request any missing runtime permissions
        requestMissingPermissionsIfNeeded()

        setContent {
            LocalLanguageLearnerTheme {
                AppNavGraph()
            }
        }
    }

    /**
     * Request any permissions from [requiredPermissions] that are not already granted.
     * We do a minimal single-shot request here — individual screens should still re-check
     * permission state before attempting to record.
     */
    private fun requestMissingPermissionsIfNeeded() {
        val missing = requiredPermissions.filter { perm ->
            ContextCompat.checkSelfPermission(this, perm) != PackageManager.PERMISSION_GRANTED
        }

        if (missing.isNotEmpty()) {
            requestPermissionsLauncher.launch(missing.toTypedArray())
        }
    }
}
