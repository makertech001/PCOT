package com.example.ui

import android.net.Uri
import android.widget.VideoView
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.api.TelemetryService
import com.example.api.TelemetrySeverity
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.model.ChatMessage
import com.example.model.SiriState
import com.example.model.SpeechEngineMode
import com.example.viewmodel.SiriViewModel
import kotlinx.coroutines.launch
import kotlin.math.sin

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SiriDashboard(
    viewModel: SiriViewModel,
    modifier: Modifier = Modifier
) {
    val messages by viewModel.messages.collectAsStateWithLifecycle()
    val siriState by viewModel.siriState.collectAsStateWithLifecycle()
    val apiError by viewModel.apiError.collectAsStateWithLifecycle()
    val isRecording by viewModel.isRecording.collectAsStateWithLifecycle()
    val speechEngineMode by viewModel.speechEngineMode.collectAsStateWithLifecycle()
    val liveSpeechText by viewModel.liveSpeechText.collectAsStateWithLifecycle()
    
    val handleMicToggle = {
        try {
            if (isRecording) {
                if (speechEngineMode == SpeechEngineMode.REALTIME_MIC) {
                    viewModel.stopLiveSpeechRecognition()
                } else {
                    viewModel.stopRecordingAndTranscribe()
                }
            } else {
                if (speechEngineMode == SpeechEngineMode.REALTIME_MIC) {
                    viewModel.startLiveSpeechRecognition()
                } else {
                    viewModel.startRecording()
                }
            }
        } catch (e: Exception) {
            TelemetryService.error("SiriDashboard", "Integrated mic control toggle failed: ${e.localizedMessage}")
        }
    }
    
    var inputText by remember { mutableStateOf("") }
    var showConsole by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current

    // Suggestions to tap
    val suggestionPills = listOf(
        "Siri, volume 70 percent kar do" to "Volume 70%",
        "what song is playing" to "Shazam Music ID",
        "How many kilometers is 50 miles?" to "Calculation",
        "Siri, turn on VoiceOver right now." to "VoiceOver Menu",
        "Turn on Living Room Light" to "Smart Home Toggle",
        "Set living room temperature to 24" to "Thermostat Control",
        "Activate movie mode" to "Movie Scene"
    )

    // Scroll to bottom on news
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .background(SiriDarkBg),
        containerColor = Color.Transparent,
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Live visual sound-wave feedback during voice command recording
                if (isRecording) {
                    Row(
                        modifier = Modifier
                            .height(32.dp)
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        val infinite = rememberInfiniteTransition(label = "recording_wave")
                        (1..8).forEach { index ->
                            val waveHeight by infinite.animateFloat(
                                initialValue = 8f,
                                targetValue = 30f,
                                animationSpec = infiniteRepeatable(
                                    animation = tween(300 + index * 50, easing = LinearEasing),
                                    repeatMode = RepeatMode.Reverse
                                ),
                                label = "ht_$index"
                            )
                            Box(
                                modifier = Modifier
                                    .width(4.dp)
                                    .height(waveHeight.dp)
                                    .background(
                                        Brush.verticalGradient(listOf(SiriNeonPurple, SiriNeonBlue)),
                                        RoundedCornerShape(2.dp)
                                    )
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (speechEngineMode == SpeechEngineMode.REALTIME_MIC && liveSpeechText.isNotBlank()) {
                            "“$liveSpeechText”"
                        } else {
                            "LISTENING... TAP ORB TO EXECUTE"
                        },
                        color = if (speechEngineMode == SpeechEngineMode.REALTIME_MIC && liveSpeechText.isNotBlank()) Color.White else SiriNeonPink,
                        fontSize = if (speechEngineMode == SpeechEngineMode.REALTIME_MIC && liveSpeechText.isNotBlank()) 14.sp else 9.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        fontFamily = if (speechEngineMode == SpeechEngineMode.REALTIME_MIC && liveSpeechText.isNotBlank()) FontFamily.SansSerif else FontFamily.Monospace,
                        letterSpacing = if (speechEngineMode == SpeechEngineMode.REALTIME_MIC && liveSpeechText.isNotBlank()) 0.sp else 1.sp,
                        modifier = Modifier
                            .padding(horizontal = 24.dp)
                            .padding(bottom = 6.dp)
                    )
                }

                // Glow Orb (interactive tap-to-talk)
                SiriInteractiveOrb(
                    state = siriState,
                    onClick = { handleMicToggle() }
                )
                
                Spacer(modifier = Modifier.height(12.dp))

                // Input Bar
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White.copy(alpha = 0.08f), RoundedCornerShape(26.dp))
                        .border(
                            1.dp,
                            Brush.linearGradient(
                                colors = listOf(SiriNeonBlue.copy(alpha = 0.25f), SiriNeonPurple.copy(alpha = 0.25f))
                            ),
                            RoundedCornerShape(26.dp)
                        )
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    TextField(
                        value = inputText,
                        onValueChange = { inputText = it },
                        placeholder = {
                            Text(
                                if (isRecording) "Listening... speak now" else "Type command or tap Mic/Orb...",
                                color = Color.White.copy(alpha = 0.4f),
                                fontSize = 13.sp
                            )
                        },
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("siri_input_field")
                    )
                    
                    if (inputText.isNotBlank()) {
                        IconButton(
                            onClick = { inputText = "" },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(Icons.Default.Clear, contentDescription = "Clear", tint = Color.White.copy(alpha = 0.6f))
                        }
                    }

                    if (inputText.isNotBlank()) {
                        IconButton(
                            onClick = {
                                if (inputText.isNotBlank()) {
                                    viewModel.executePhrase(inputText)
                                    inputText = ""
                                    focusManager.clearFocus()
                                }
                            },
                            modifier = Modifier
                                .size(38.dp)
                                .background(
                                    Brush.linearGradient(colors = listOf(SiriNeonBlue, SiriNeonPurple)),
                                    CircleShape
                                )
                                .testTag("siri_send_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Send,
                                contentDescription = "Send",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    } else {
                        val recordPulseColor = if (isRecording) SiriNeonPink else Color.White.copy(alpha = 0.08f)
                        val iconColor = if (isRecording) Color.White else SiriNeonBlue
                        val orbPulse by rememberInfiniteTransition(label = "mic_pulse").animateFloat(
                            initialValue = 0.95f,
                            targetValue = 1.05f,
                            animationSpec = infiniteRepeatable(
                                animation = tween(1000, easing = FastOutSlowInEasing),
                                repeatMode = RepeatMode.Reverse
                            ),
                            label = "pulse"
                        )
                        IconButton(
                            onClick = { handleMicToggle() },
                            modifier = Modifier
                                .size(38.dp)
                                .scale(if (isRecording) orbPulse else 1f)
                                .background(recordPulseColor, CircleShape)
                                .border(
                                    width = 1.dp,
                                    color = if (isRecording) SiriNeonPink else SiriNeonBlue.copy(alpha = 0.3f),
                                    shape = CircleShape
                                )
                                .testTag("siri_mic_button")
                        ) {
                            Icon(
                                imageVector = if (isRecording) Icons.Default.Clear else Icons.Default.Phone,
                                contentDescription = "Voice Command Mic",
                                tint = iconColor,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        // Space Background decoration
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(SiriNeonPurple.copy(alpha = 0.12f), SiriDarkBg),
                        center = Offset(200f, 400f)
                    )
                )
                .background(
                    Brush.radialGradient(
                        colors = listOf(SiriNeonBlue.copy(alpha = 0.08f), Color.Transparent),
                        center = Offset(800f, 1500f)
                    )
                )
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp)
            ) {
                // Top Custom Board Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "SIRI",
                                color = Color.White,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 2.sp
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = SiriNeonBlue.copy(alpha = 0.15f),
                                border = BorderStroke(1.dp, SiriNeonBlue)
                            ) {
                                Text(
                                    text = "MULTIMODAL GEMINI",
                                    color = SiriNeonBlue,
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = "Executive Siri Core running over Google intelligence",
                            color = Color.White.copy(alpha = 0.5f),
                            fontSize = 11.sp
                        )
                    }

                    // Configuration Details Indicator and Telemetry toggle
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { showConsole = !showConsole },
                            modifier = Modifier
                                .size(36.dp)
                                .background(if (showConsole) SiriNeonBlue.copy(alpha = 0.25f) else Color.White.copy(alpha = 0.08f), CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = "Telemetry Console",
                                tint = if (showConsole) SiriNeonBlue else Color.White
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        IconButton(
                            onClick = { viewModel.clearHistory() },
                            modifier = Modifier
                                .size(36.dp)
                                .background(Color.White.copy(alpha = 0.08f), CircleShape)
                        ) {
                            Icon(Icons.Default.Clear, contentDescription = "Clear Feed", tint = Color.White)
                        }
                    }
                }

                // Modern interactive Speech Engine Mode selector
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .background(Color.White.copy(alpha = 0.05f), RoundedCornerShape(12.dp))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    val modes = listOf(
                        SpeechEngineMode.REALTIME_MIC to "REALTIME SPEECH API",
                        SpeechEngineMode.GEMINI_CLOUD_AUDIO to "CLOUD AUDIO RECORDER"
                    )
                    modes.forEach { (mode, label) ->
                        val isSelected = speechEngineMode == mode
                        val bg = if (isSelected) {
                            Brush.linearGradient(listOf(SiriNeonBlue.copy(alpha = 0.4f), SiriNeonPurple.copy(alpha = 0.4f)))
                        } else {
                            Brush.linearGradient(listOf(Color.Transparent, Color.Transparent))
                        }
                        val borderColor = if (isSelected) SiriNeonBlue else Color.Transparent
                        
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(32.dp)
                                .background(bg, RoundedCornerShape(8.dp))
                                .border(1.dp, borderColor, RoundedCornerShape(8.dp))
                                .clickable { viewModel.setSpeechEngineMode(mode) },
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = if (mode == SpeechEngineMode.REALTIME_MIC) Icons.Default.PlayArrow else Icons.Default.Refresh,
                                    contentDescription = null,
                                    tint = if (isSelected) Color.White else Color.White.copy(alpha = 0.4f),
                                    modifier = Modifier.size(12.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = label,
                                    color = if (isSelected) Color.White else Color.White.copy(alpha = 0.5f),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace,
                                    letterSpacing = 0.5.sp
                                )
                            }
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(4.dp))

                // Add the breathtaking expandable Gemini Modular Creative Studio Card
                GeminiMultimodalStudioCard(viewModel = viewModel)

                // Subtitle/Instructions if history is empty
                if (messages.size <= 1) {
                    AnimatedVisibility(
                        visible = true,
                        enter = fadeIn() + expandVertically()
                    ) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.03f)),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.06f)),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = "FAST PRESET SPEECH COMMANDS",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SiriNeonBlue,
                                    letterSpacing = 1.sp,
                                    fontFamily = FontFamily.Monospace,
                                    modifier = Modifier.padding(bottom = 8.dp)
                                )
                                LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    items(suggestionPills) { (query, desc) ->
                                        Surface(
                                            modifier = Modifier.clickable {
                                                viewModel.executePhrase(query)
                                            },
                                            shape = RoundedCornerShape(14.dp),
                                            color = Color.White.copy(alpha = 0.06f),
                                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.12f))
                                        ) {
                                            Text(
                                                text = desc,
                                                color = Color.White.copy(alpha = 0.85f),
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Medium,
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Main Feed
                Box(modifier = Modifier.weight(1f)) {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(bottom = 16.dp)
                    ) {
                        items(messages) { message ->
                            ChatBubbleItem(message = message)
                        }
                    }
                }

                AnimatedVisibility(
                    visible = showConsole,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    TelemetryConsolePane(onClose = { showConsole = false })
                }
            }
        }
    }
}

// Draw a beautiful custom-drawn animating Siri Voice Orb
@Composable
fun SiriInteractiveOrb(
    state: SiriState,
    onClick: () -> Unit = {}
) {
    val infiniteTransition = rememberInfiniteTransition()
    
    // Ambient Breathing Animation
    val breathScale by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        )
    )

    // Wave/Radial Pulse Cycle
    val waveOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 2 * Math.PI.toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(2500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        )
    )

    val scaleFactor = when (state) {
        SiriState.LISTENING -> breathScale * 1.25f
        SiriState.THINKING -> breathScale * 1.15f
        SiriState.SPEAKING -> breathScale * 1.25f
        SiriState.IDLE -> breathScale * 0.9f
    }

    Box(
        modifier = Modifier
            .size(72.dp)
            .padding(4.dp)
            .clickable(
                interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                indication = null
            ) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .size(64.dp)
                .testTag("siri_animated_orb")
        ) {
            val radius = size.minDimension / 2 * scaleFactor
            val center = Offset(size.width / 2, size.height / 2)

            when (state) {
                SiriState.IDLE, SiriState.SPEAKING -> {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(SiriNeonBlue.copy(alpha = 0.5f), Color.Transparent)
                        ),
                        radius = radius * 1.1f,
                        center = center
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(SiriNeonPurple.copy(alpha = 0.4f), Color.Transparent)
                        ),
                        radius = radius * 0.9f,
                        center = center
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(SiriNeonPink.copy(alpha = 0.6f), Color.Transparent)
                        ),
                        radius = radius * 0.6f,
                        center = center
                    )
                }
                SiriState.LISTENING, SiriState.THINKING -> {
                    val numPoints = 80
                    val waveHeight = if (state == SiriState.LISTENING) 15f else 8f
                    val waveFrequency = 4f
                    
                    // Wave 1: Blue
                    val pathBlue = androidx.compose.ui.graphics.Path()
                    for (i in 0..numPoints) {
                        val angle = (i.toFloat() / numPoints) * 2 * Math.PI.toFloat()
                        val r = radius + sin(angle * waveFrequency + waveOffset) * waveHeight
                        val x = center.x + r * kotlin.math.cos(angle)
                        val y = center.y + r * kotlin.math.sin(angle)
                        if (i == 0) pathBlue.moveTo(x, y) else pathBlue.lineTo(x, y)
                    }
                    pathBlue.close()

                    // Wave 2: Purple
                    val pathPurple = androidx.compose.ui.graphics.Path()
                    for (i in 0..numPoints) {
                        val angle = (i.toFloat() / numPoints) * 2 * Math.PI.toFloat()
                        val r = radius * 0.85f + sin(angle * (waveFrequency + 1.5f) - waveOffset) * (waveHeight * 0.8f)
                        val x = center.x + r * kotlin.math.cos(angle)
                        val y = center.y + r * kotlin.math.sin(angle)
                        if (i == 0) pathPurple.moveTo(x, y) else pathPurple.lineTo(x, y)
                    }
                    pathPurple.close()

                    // Wave 3: Pink
                    val pathPink = androidx.compose.ui.graphics.Path()
                    for (i in 0..numPoints) {
                        val angle = (i.toFloat() / numPoints) * 2 * Math.PI.toFloat()
                        val r = radius * 0.7f + sin(angle * (waveFrequency - 1f) + waveOffset * 1.5f) * (waveHeight * 1.2f)
                        val x = center.x + r * kotlin.math.cos(angle)
                        val y = center.y + r * kotlin.math.sin(angle)
                        if (i == 0) pathPink.moveTo(x, y) else pathPink.lineTo(x, y)
                    }
                    pathPink.close()

                    drawPath(
                        path = pathBlue,
                        brush = Brush.linearGradient(listOf(SiriNeonBlue, Color.Transparent)),
                        style = Stroke(width = 2.dp.toPx())
                    )
                    drawPath(
                        path = pathPurple,
                        brush = Brush.linearGradient(listOf(SiriNeonPurple, Color.Transparent)),
                        style = Stroke(width = 2.dp.toPx())
                    )
                    drawPath(
                        path = pathPink,
                        brush = Brush.linearGradient(listOf(SiriNeonPink, Color.Transparent)),
                        style = Stroke(width = 1.5.dp.toPx())
                    )
                }
            }
        }
    }
}

@Composable
fun TelemetryConsolePane(
    modifier: Modifier = Modifier,
    onClose: () -> Unit
) {
    val logs by TelemetryService.logs.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()

    LaunchedEffect(logs.size) {
        if (logs.isNotEmpty()) {
            listState.animateScrollToItem(logs.size - 1)
        }
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0C0F17)),
        border = BorderStroke(1.dp, SiriNeonBlue.copy(alpha = 0.3f)),
        shape = RoundedCornerShape(16.dp),
        modifier = modifier
            .fillMaxWidth()
            .height(230.dp)
            .padding(top = 8.dp, bottom = 4.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White.copy(alpha = 0.04f))
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = SiriNeonBlue,
                    modifier = Modifier.size(6.dp)
                ) {}
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "HARDWARE CORE TELEMETRY",
                    fontSize = 10.sp,
                    color = Color.White.copy(alpha = 0.9f),
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "CLEAR TRACE",
                    fontSize = 10.sp,
                    color = SiriNeonPink.copy(alpha = 0.8f),
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    modifier = Modifier
                        .clickable { TelemetryService.clear() }
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                )
                Text(
                    text = "CLOSE",
                    fontSize = 10.sp,
                    color = Color.White.copy(alpha = 0.6f),
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    modifier = Modifier
                        .clickable { onClose() }
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(8.dp)
            ) {
                if (logs.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "[No trace triggers captured]",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            color = Color.White.copy(alpha = 0.25f)
                        )
                    }
                } else {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        items(logs) { entry ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Start
                            ) {
                                val color = when (entry.severity) {
                                    TelemetrySeverity.INFO -> SiriNeonBlue
                                    TelemetrySeverity.WARNING -> Color(0xFFFBC02D)
                                    TelemetrySeverity.ERROR -> SiriNeonPink
                                    TelemetrySeverity.SEVERE -> Color(0xFFFF5252)
                                }
                                val symbol = when (entry.severity) {
                                    TelemetrySeverity.INFO -> "[INFO]"
                                    TelemetrySeverity.WARNING -> "[WARN]"
                                    TelemetrySeverity.ERROR -> "[ERR]"
                                    TelemetrySeverity.SEVERE -> "[CRIT]"
                                }
                                Text(
                                    text = "${entry.timestamp} $symbol: ",
                                    color = color,
                                    fontSize = 10.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = entry.message,
                                    color = Color.White.copy(alpha = 0.85f),
                                    fontSize = 10.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ChatBubbleItem(message: ChatMessage) {
    val isUser = message.isUser
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalAlignment = if (isUser) Alignment.End else Alignment.Start
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (isUser) "YOU" else "SIRI CORE",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = if (isUser) SiriNeonPurple else SiriNeonBlue,
                letterSpacing = 1.sp
            )
        }
        Spacer(modifier = Modifier.height(3.dp))
        
        Surface(
            color = if (isUser) SiriNeonPurple.copy(alpha = 0.15f) else Color.White.copy(alpha = 0.05f),
            shape = RoundedCornerShape(
                topStart = 16.dp,
                topEnd = 16.dp,
                bottomStart = if (isUser) 16.dp else 2.dp,
                bottomEnd = if (isUser) 2.dp else 16.dp
            ),
            border = BorderStroke(
                width = 1.dp,
                color = if (isUser) SiriNeonPurple.copy(alpha = 0.4f) else Color.White.copy(alpha = 0.08f)
            ),
            modifier = Modifier
                .widthIn(max = 290.dp)
                .testTag(if (isUser) "user_message_bubble" else "siri_message_bubble")
        ) {
            Text(
                text = message.text,
                color = if (isUser) Color.White else Color.White.copy(alpha = 0.95f),
                fontSize = 14.sp,
                lineHeight = 20.sp,
                modifier = Modifier.padding(12.dp)
            )
        }

        if (!isUser) {
            val listToRender = message.commands ?: listOfNotNull(message.command)
            listToRender.forEach { cmd ->
                SiriWidgetRenderer(
                    command = cmd,
                    modifier = Modifier
                        .widthIn(max = 340.dp)
                        .align(Alignment.Start)
                        .padding(top = 4.dp)
                )
            }
        }
    }
}

// Custom Tab Item Helper to bypass array component destructuring
data class StudioTabItem(
    val label: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
)

// --- GEMINI MULTIMODAL HUB COMPONENT ---

@Composable
fun GeminiMultimodalStudioCard(
    viewModel: SiriViewModel,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    var activeTab by remember { mutableStateOf(0) } // 0: INTELLIGENCE, 1: IMAGES, 2: VEO VIDEO, 3: TRANSCRIBER

    val tabs = listOf(
        StudioTabItem("Intelligence", Icons.Default.Info),
        StudioTabItem("Image Render", Icons.Default.Edit),
        StudioTabItem("Veo Video", Icons.Default.PlayArrow),
        StudioTabItem("Voice Solver", Icons.Default.Phone)
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .border(
                1.dp,
                Brush.linearGradient(
                    colors = if (expanded) listOf(SiriNeonBlue, SiriNeonPink) else listOf(SiriNeonBlue.copy(0.3f), Color.Transparent)
                ),
                RoundedCornerShape(20.dp)
            ),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xDD0D0F1A)
        ),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded }
                    .padding(vertical = 4.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = "Studio",
                    tint = SiriNeonBlue,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "GEMINI MULTIMODAL STUDIO",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        letterSpacing = 1.sp,
                        fontFamily = FontFamily.Monospace
                    )
                    Text(
                        text = if (expanded) "Tap to close modular studio drawers." else "Run image generation, Veo loops, Map grounding & voice solvers",
                        fontSize = 9.sp,
                        color = Color.White.copy(alpha = 0.5f)
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = "Toggle",
                    tint = Color.White.copy(alpha = 0.6f),
                    modifier = Modifier.size(20.dp)
                )
            }

            if (expanded) {
                Spacer(modifier = Modifier.height(12.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    tabs.forEachIndexed { index, tab ->
                        val selected = activeTab == index
                        Surface(
                            shape = RoundedCornerShape(28.dp),
                            color = if (selected) SiriNeonBlue.copy(alpha = 0.15f) else Color.White.copy(alpha = 0.04f),
                            border = BorderStroke(1.dp, if (selected) SiriNeonBlue else Color.White.copy(alpha = 0.08f)),
                            modifier = Modifier
                                .weight(1f)
                                .clickable { activeTab = index }
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(vertical = 6.dp, horizontal = 2.dp)
                            ) {
                                Icon(
                                    imageVector = tab.icon,
                                    contentDescription = tab.label,
                                    tint = if (selected) SiriNeonBlue else Color.White.copy(alpha = 0.6f),
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = tab.label,
                                    fontSize = 7.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selected) Color.White else Color.White.copy(alpha = 0.5f),
                                    maxLines = 1,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                when (activeTab) {
                    0 -> IntelligenceGroundingTab(viewModel)
                    1 -> ImageRenderingTab(viewModel)
                    2 -> VeoVideoTab(viewModel)
                    3 -> AcousticTranscribingTab(viewModel)
                }
            }
        }
    }
}

@Composable
fun IntelligenceGroundingTab(viewModel: SiriViewModel) {
    val searchOn by viewModel.isUsingSearch.collectAsStateWithLifecycle()
    val mapsOn by viewModel.isUsingMaps.collectAsStateWithLifecycle()
    val isAnalyzing by viewModel.isAnalyzingIntelligence.collectAsStateWithLifecycle()
    val aiResponse by viewModel.intelligentResponse.collectAsStateWithLifecycle()

    var textInput by remember { mutableStateOf("") }
    var selectedModel by remember { mutableStateOf("gemini-3.5-flash") }

    val errorBoundary = LocalErrorBoundary.current

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "AI INTELLIGENCE & GROUNDING CONFIGURATIONS",
            fontSize = 9.sp,
            color = SiriNeonBlue,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace
        )
        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            val models = listOf(
                "gemini-3.1-flash-lite-preview" to "Flash Lite (Fast)",
                "gemini-3.5-flash" to "Flash 3.5 (Gen)",
                "gemini-3.1-pro-preview" to "Pro 3.1 (Complex)"
            )
            models.forEach { (modelId, display) ->
                val isSel = selectedModel == modelId
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (isSel) SiriNeonPurple.copy(alpha = 0.15f) else Color.White.copy(alpha = 0.03f),
                    border = BorderStroke(1.dp, if (isSel) SiriNeonPurple else Color.White.copy(alpha = 0.06f)),
                    modifier = Modifier
                        .weight(1f)
                        .clickable { selectedModel = modelId }
                ) {
                    Text(
                        text = display,
                        fontSize = 7.5.sp,
                        color = if (isSel) Color.White else Color.White.copy(alpha = 0.5f),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 6.dp, horizontal = 2.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .weight(1f)
                    .background(Color.White.copy(alpha = 0.03f), RoundedCornerShape(8.dp))
                    .clickable { viewModel.toggleSearch() }
                    .padding(horizontal = 8.dp, vertical = 6.dp)
            ) {
                Icon(Icons.Default.Search, contentDescription = "Search", tint = if (searchOn) SiriNeonBlue else Color.White.copy(0.4f), modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Search Ground", fontSize = 8.sp, color = Color.White, modifier = Modifier.weight(1f))
                Switch(
                    checked = searchOn,
                    onCheckedChange = { viewModel.toggleSearch() },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = SiriNeonBlue,
                        checkedTrackColor = SiriNeonBlue.copy(alpha = 0.2f)
                    ),
                    modifier = Modifier.scale(0.6f)
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .weight(1f)
                    .background(Color.White.copy(alpha = 0.03f), RoundedCornerShape(8.dp))
                    .clickable { viewModel.toggleMaps() }
                    .padding(horizontal = 8.dp, vertical = 6.dp)
            ) {
                Icon(Icons.Default.Star, contentDescription = "Pin", tint = if (mapsOn) SiriNeonPink else Color.White.copy(0.4f), modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Maps Ground", fontSize = 8.sp, color = Color.White, modifier = Modifier.weight(1f))
                Switch(
                    checked = mapsOn,
                    onCheckedChange = { viewModel.toggleMaps() },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = SiriNeonPink,
                        checkedTrackColor = SiriNeonPink.copy(alpha = 0.2f)
                    ),
                    modifier = Modifier.scale(0.6f)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White.copy(alpha = 0.05f), RoundedCornerShape(12.dp))
                .padding(horizontal = 10.dp)
        ) {
            TextField(
                value = textInput,
                onValueChange = { textInput = it },
                placeholder = { Text("Ask grounded intelligence...", color = Color.White.copy(alpha = 0.4f), fontSize = 11.sp) },
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                ),
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            IconButton(
                onClick = {
                    if (textInput.isNotBlank()) {
                        try {
                            viewModel.askGeminiIntelligence(textInput, selectedModel)
                        } catch (e: Exception) {
                            errorBoundary.triggerError("Intelligence process exception: ${e.localizedMessage}")
                        }
                    }
                },
                enabled = !isAnalyzing,
                modifier = Modifier
                    .size(30.dp)
                    .background(SiriNeonBlue, CircleShape)
            ) {
                if (isAnalyzing) {
                    CircularProgressIndicator(strokeWidth = 1.dp, color = Color.Black, modifier = Modifier.size(12.dp))
                } else {
                    Icon(Icons.Default.KeyboardArrowUp, contentDescription = "Ask", tint = Color.Black, modifier = Modifier.size(14.dp))
                }
            }
        }

        if (aiResponse != null || isAnalyzing) {
            Spacer(modifier = Modifier.height(10.dp))
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF04060A)),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f)),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth().heightIn(min = 60.dp, max = 150.dp)
            ) {
                Box(modifier = Modifier.padding(10.dp).verticalScroll(rememberScrollState())) {
                    if (isAnalyzing) {
                        Text("Streaming secure routing solution trace...", color = SiriNeonBlue.copy(alpha = 0.6f), fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                    } else {
                        Text(aiResponse ?: "", color = Color.White.copy(alpha = 0.9f), fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                    }
                }
            }
        }
    }
}

@Composable
fun ImageRenderingTab(viewModel: SiriViewModel) {
    val generatedImage by viewModel.generatedImageUrl.collectAsStateWithLifecycle()
    val isGenerating by viewModel.isGeneratingImage.collectAsStateWithLifecycle()

    var prompt by remember { mutableStateOf("") }
    var size by remember { mutableStateOf("1K") }
    var aspectRatio by remember { mutableStateOf("1:1") }
    var sourceBase64 by remember { mutableStateOf<String?>(null) }

    val errorBoundary = LocalErrorBoundary.current

    val textureOptions = listOf(
        "None" to null,
        "Nebula" to "iVBORw0KGgoAAAANSUhEUgAAAGAAAABgCAIAAAAn78goAAAARElEQVR42u3BAQEAAACAkP6v7ggKAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAHswE4AABA387bAAAAABJRU5ErkJggg==",
        "Slate" to "iVBORw0KGgoAAAANSUhEUgAAAGAAAABgCAIAAAAn78goAAAARElEQVR42u3BAQEAAACAkP6v7ggKAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAHswE4AABA387bAAAAABJRU5ErkJggg==",
        "Neon" to "iVBORw0KGgoAAAANSUhEUgAAAGAAAABgCAIAAAAn78goAAAARElEQVR42u3BAQEAAACAkP6v7ggKAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAHswE4AABA387bAAAAABJRU5ErkJggg=="
    )

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "GEMINI IMAGE STUDIO (HQ IMAGES & EDITS)",
            fontSize = 9.sp,
            color = SiriNeonPink,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace
        )
        Spacer(modifier = Modifier.height(8.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Model Size: ", color = Color.White.copy(0.6f), fontSize = 8.5.sp, fontFamily = FontFamily.Monospace)
            Spacer(modifier = Modifier.width(4.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                listOf("1K", "2K", "4K").forEach { s ->
                    val sel = size == s
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = if (sel) SiriNeonPink.copy(0.15f) else Color.White.copy(0.04f),
                        border = BorderStroke(1.dp, if (sel) SiriNeonPink else Color.White.copy(0.06f)),
                        modifier = Modifier.clickable { size = s }
                    ) {
                        Text(s, color = if (sel) Color.White else Color.White.copy(0.5f), fontSize = 8.sp, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Text("Aspect: ", color = Color.White.copy(0.6f), fontSize = 8.5.sp, fontFamily = FontFamily.Monospace)
            Spacer(modifier = Modifier.width(4.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                listOf("1:1", "16:9", "9:16").forEach { ar ->
                    val sel = aspectRatio == ar
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = if (sel) SiriNeonPink.copy(0.15f) else Color.White.copy(0.04f),
                        border = BorderStroke(1.dp, if (sel) SiriNeonPink else Color.White.copy(0.06f)),
                        modifier = Modifier.clickable { aspectRatio = ar }
                    ) {
                        Text(ar, color = if (sel) Color.White else Color.White.copy(0.5f), fontSize = 8.sp, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Edit Texture: ", color = Color.White.copy(0.6f), fontSize = 8.sp, fontFamily = FontFamily.Monospace)
            Spacer(modifier = Modifier.width(4.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                textureOptions.forEach { (label, base64) ->
                    val sel = sourceBase64 == base64
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = if (sel) SiriNeonPurple.copy(0.15f) else Color.White.copy(0.04f),
                        border = BorderStroke(1.dp, if (sel) SiriNeonPurple else Color.White.copy(0.06f)),
                        modifier = Modifier.clickable { sourceBase64 = base64 }
                    ) {
                        Text(label, color = if (sel) Color.White else Color.White.copy(0.5f), fontSize = 7.5.sp, modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp))
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White.copy(alpha = 0.05f), RoundedCornerShape(12.dp))
                .padding(horizontal = 10.dp)
        ) {
            TextField(
                value = prompt,
                onValueChange = { prompt = it },
                placeholder = { Text(if (sourceBase64 != null) "Describe modifications to texture..." else "A cyber lotus blossom...", color = Color.White.copy(alpha = 0.4f), fontSize = 11.sp) },
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                ),
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            IconButton(
                onClick = {
                    if (prompt.isNotBlank()) {
                        try {
                            viewModel.generateImage(prompt, size, aspectRatio, sourceBase64)
                        } catch (e: Exception) {
                            errorBoundary.triggerError("Rendering crash: ${e.localizedMessage}")
                        }
                    }
                },
                enabled = !isGenerating,
                modifier = Modifier
                    .size(30.dp)
                    .background(SiriNeonPink, CircleShape)
            ) {
                if (isGenerating) {
                    CircularProgressIndicator(strokeWidth = 1.dp, color = Color.White, modifier = Modifier.size(12.dp))
                } else {
                    Icon(Icons.Default.Edit, contentDescription = "Render", tint = Color.White, modifier = Modifier.size(14.dp))
                }
            }
        }

        if (generatedImage != null || isGenerating) {
            Spacer(modifier = Modifier.height(12.dp))
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.Black),
                border = BorderStroke(1.dp, SiriNeonPink.copy(0.2f)),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
            ) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    if (isGenerating) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(color = SiriNeonPink)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Rendering digital pigment traces...", color = Color.White.copy(0.6f), fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                        }
                    } else {
                        androidx.compose.foundation.Image(
                            painter = coil.compose.rememberAsyncImagePainter(model = generatedImage),
                            contentDescription = "Generated View",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = androidx.compose.ui.layout.ContentScale.Fit
                        )

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color.Black.copy(0.6f),
                            border = BorderStroke(1.dp, SiriNeonBlue),
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(10.dp)
                                .clickable {
                                    try {
                                        viewModel.generateVideo("Animate image beautifully into infinite galactic neon warp", "16:9", generatedImage)
                                        TelemetryService.info("SiriDashboard", "Dispatched render to Veo: Image transferred.")
                                    } catch (e: Exception) {
                                        errorBoundary.triggerError("Veo dispatch crash: ${e.localizedMessage}")
                                    }
                                }
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)) {
                                Icon(Icons.Default.PlayArrow, contentDescription = "Veo", tint = SiriNeonBlue, modifier = Modifier.size(12.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Animate to Video", color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun VeoVideoTab(viewModel: SiriViewModel) {
    val maybeVideo by viewModel.generatedVideoUrl.collectAsStateWithLifecycle()
    val isGenerating by viewModel.isGeneratingVideo.collectAsStateWithLifecycle()
    
    var prompt by remember { mutableStateOf("") }
    var aspectRatio by remember { mutableStateOf("16:9") }

    val errorBoundary = LocalErrorBoundary.current

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "VEO 3 HIGH-QUALITY CINEMATIC VIDEO GENERATOR",
            fontSize = 9.sp,
            color = SiriNeonBlue,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace
        )
        Spacer(modifier = Modifier.height(8.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Frame Format: ", color = Color.White.copy(0.6f), fontSize = 8.5.sp, fontFamily = FontFamily.Monospace)
            Spacer(modifier = Modifier.width(6.dp))
            listOf("16:9" , "9:16").forEach { ratio ->
                val sel = aspectRatio == ratio
                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = if (sel) SiriNeonBlue.copy(0.15f) else Color.White.copy(0.04f),
                    border = BorderStroke(1.dp, if (sel) SiriNeonBlue else Color.White.copy(0.06f)),
                    modifier = Modifier
                        .padding(end = 4.dp)
                        .clickable { aspectRatio = ratio }
                ) {
                    Text(ratio, color = if (sel) Color.White else Color.White.copy(0.5f), fontSize = 8.sp, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White.copy(alpha = 0.05f), RoundedCornerShape(12.dp))
                .padding(horizontal = 10.dp)
        ) {
            TextField(
                value = prompt,
                onValueChange = { prompt = it },
                placeholder = { Text("Describe cinematic video scene...", color = Color.White.copy(alpha = 0.4f), fontSize = 11.sp) },
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                ),
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            IconButton(
                onClick = {
                    if (prompt.isNotBlank()) {
                        try {
                            viewModel.generateVideo(prompt, aspectRatio)
                        } catch (e: Exception) {
                            errorBoundary.triggerError("Veo video exception: ${e.localizedMessage}")
                        }
                    }
                },
                enabled = !isGenerating,
                modifier = Modifier
                    .size(30.dp)
                    .background(SiriNeonBlue, CircleShape)
            ) {
                if (isGenerating) {
                    CircularProgressIndicator(strokeWidth = 1.dp, color = Color.Black, modifier = Modifier.size(12.dp))
                } else {
                    Icon(Icons.Default.PlayArrow, contentDescription = "Render", tint = Color.Black, modifier = Modifier.size(14.dp))
                }
            }
        }

        if (maybeVideo != null || isGenerating) {
            Spacer(modifier = Modifier.height(12.dp))
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.Black),
                border = BorderStroke(1.dp, SiriNeonBlue.copy(0.2f)),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
            ) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    if (isGenerating) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(color = SiriNeonBlue)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Calculating temporal space vector parameters...", color = Color.White.copy(0.5f), fontSize = 9.sp, fontFamily = FontFamily.Monospace)
                        }
                    } else {
                        VideoPlayer(
                            videoUrl = maybeVideo!!,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun VideoPlayer(videoUrl: String, modifier: Modifier = Modifier) {
    AndroidView(
        factory = { context ->
            VideoView(context).apply {
                setVideoURI(Uri.parse(videoUrl))
                setOnPreparedListener { mediaParser ->
                    mediaParser.isLooping = true
                    start()
                }
            }
        },
        update = { videoView ->
            videoView.setVideoURI(Uri.parse(videoUrl))
            videoView.start()
        },
        modifier = modifier
    )
}

@Composable
fun AcousticTranscribingTab(viewModel: SiriViewModel) {
    val recording by viewModel.isRecording.collectAsStateWithLifecycle()
    val transcribing by viewModel.isTranscribing.collectAsStateWithLifecycle()
    val resultText by viewModel.transcribedText.collectAsStateWithLifecycle()
    val errTrace by viewModel.transcriptionError.collectAsStateWithLifecycle()

    val errorBoundary = LocalErrorBoundary.current

    Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = "ACOUSTIC MICROPHONE CAPTURE & TRANSCRIBE",
            fontSize = 9.sp,
            color = SiriNeonPurple,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
            modifier = Modifier.align(Alignment.Start)
        )
        Spacer(modifier = Modifier.height(10.dp))

        if (recording) {
            Row(
                modifier = Modifier.height(40.dp).padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                val infinite = rememberInfiniteTransition()
                (1..8).forEach { index ->
                    val waveHeight by infinite.animateFloat(
                        initialValue = 10f,
                        targetValue = 40f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(300 + index * 60, easing = LinearEasing),
                            repeatMode = RepeatMode.Reverse
                        )
                    )
                    Box(
                        modifier = Modifier
                            .width(5.dp)
                            .height(waveHeight.dp)
                            .background(Brush.verticalGradient(listOf(SiriNeonPurple, SiriNeonBlue)), RoundedCornerShape(2.dp))
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text("Intake recording channel streaming. Speak...", color = Color.White, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
        }

        Spacer(modifier = Modifier.height(10.dp))

        Button(
            onClick = {
                try {
                    if (recording) {
                        viewModel.stopRecordingAndTranscribe()
                    } else {
                        viewModel.startRecording()
                    }
                } catch (e: Exception) {
                    errorBoundary.triggerError("Physical mic controller crash: ${e.localizedMessage}")
                }
            },
            colors = ButtonDefaults.buttonColors(containerColor = if (recording) SiriNeonPink else SiriNeonPurple),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().height(48.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (recording) Icons.Default.Clear else Icons.Default.Phone,
                    contentDescription = "Mic",
                    tint = Color.White
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (recording) "STOP CAPTURE & RESOLVE" else if (transcribing) "TRANSCRIBING AUDIO..." else "RECORD SPEECH WAVE",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    fontFamily = FontFamily.Monospace
                )
            }
        }

        if (errTrace != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Text("LOG INFO: $errTrace", color = SiriNeonPink, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
        }

        if (resultText != null || transcribing) {
            Spacer(modifier = Modifier.height(12.dp))
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0F081B)),
                border = BorderStroke(1.dp, SiriNeonPurple.copy(0.2f)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("TRANSCRIPTION SOLVER (GEMINI 3.5 FLASH)", fontSize = 8.sp, color = SiriNeonPurple, fontFamily = FontFamily.Monospace)
                    Spacer(modifier = Modifier.height(6.dp))
                    if (transcribing) {
                        CircularProgressIndicator(strokeWidth = 1.dp, color = SiriNeonPurple, modifier = Modifier.size(16.dp).align(Alignment.CenterHorizontally))
                    } else {
                        Text(resultText ?: "", color = Color.White, fontSize = 12.sp, fontFamily = FontFamily.Monospace)
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = SiriNeonPurple.copy(0.2f),
                                border = BorderStroke(1.dp, SiriNeonPurple),
                                modifier = Modifier.clickable {
                                    resultText?.let {
                                        viewModel.executePhrase(it)
                                        TelemetryService.info("SiriDashboard", "Transcribed phrase feed successfully injected to core assistant.")
                                    }
                                }
                            ) {
                                Text("Feed to Siri Input", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}
