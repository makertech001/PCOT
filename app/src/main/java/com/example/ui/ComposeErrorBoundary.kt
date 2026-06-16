package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.api.TelemetryService

// CompositionLocal to securely bubble errors up the tree to catch UI crashes
val LocalErrorBoundary = staticCompositionLocalOf { ErrorBoundaryController() }

class ErrorBoundaryController {
    var hasError by mutableStateOf(false)
    var errorMessage by mutableStateOf<String?>(null)

    fun triggerError(message: String) {
        hasError = true
        errorMessage = message
        TelemetryService.error("ErrorBoundary", "Explicitly triggered error recovery: $message")
    }

    fun clear() {
        hasError = false
        errorMessage = null
    }
}

@Composable
fun ComposeErrorBoundary(
    modifier: Modifier = Modifier,
    controller: ErrorBoundaryController = remember { ErrorBoundaryController() },
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalErrorBoundary provides controller) {
        if (controller.hasError) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(SiriDarkBg),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF16091D)),
                    border = BorderStroke(1.dp, SiriNeonPink),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp)
                        .wrapContentHeight()
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = "Fault",
                            tint = SiriNeonPink,
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "CORE COMPOSER RUNTIME INSTABILITY DETECTED",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = controller.errorMessage ?: "A runtime thread exception occurred. The error boundary has successfully isolated the view layer.",
                            color = Color.White.copy(alpha = 0.7f),
                            fontSize = 11.sp,
                            lineHeight = 16.sp,
                            textAlign = TextAlign.Center,
                            fontFamily = FontFamily.Monospace
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                        Button(
                            onClick = {
                                controller.clear()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = SiriNeonBlue),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Reset Stream & Recover Core", color = Color.Black, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        } else {
            content()
        }
    }
}
