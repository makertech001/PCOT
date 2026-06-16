package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.ComposeErrorBoundary
import com.example.ui.SiriDashboard
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.SiriViewModel

class MainActivity : ComponentActivity() {
  private val siriViewModel: SiriViewModel by viewModels()

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()

    // Initialize Siri system routing engine
    siriViewModel.initialize(this)

    // Proactively request permissions for microphone and camera on startup for seamless execution
    val permissionsToRequest = mutableListOf<String>()
    if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
      permissionsToRequest.add(Manifest.permission.RECORD_AUDIO)
    }
    if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
      permissionsToRequest.add(Manifest.permission.CAMERA)
    }
    if (permissionsToRequest.isNotEmpty()) {
      ActivityCompat.requestPermissions(this, permissionsToRequest.toTypedArray(), 101)
    }

    setContent {
      MyApplicationTheme {
        ComposeErrorBoundary {
          // Listen to dynamic window screen brightness changes triggered by voice commands
          val brightnessOffset by siriViewModel.screenBrightness.collectAsStateWithLifecycle()
          LaunchedEffect(brightnessOffset) {
            brightnessOffset?.let { offset ->
              val layoutParams = window.attributes
              layoutParams.screenBrightness = offset.coerceIn(0.01f, 1.0f)
              window.attributes = layoutParams
            }
          }

          Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
            SiriDashboard(
              viewModel = siriViewModel,
              modifier = Modifier.padding(innerPadding)
            )
          }
        }
      }
    }
  }
}
