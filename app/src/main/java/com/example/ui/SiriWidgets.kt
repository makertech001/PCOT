package com.example.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.SiriCommand
import kotlinx.coroutines.delay
import kotlin.math.sin

// Theme Colors
val SiriDarkBg = Color(0xFF07080F)
val SiriSurfaceColor = Color(0x991C1D30)
val SiriNeonBlue = Color(0xFF00D4FF)
val SiriNeonPurple = Color(0xFFBE00FF)
val SiriNeonPink = Color(0xFFFF007C)
val SiriNeonGreen = Color(0xFF39FF14)

@Composable
fun SiriWidgetRenderer(
    command: SiriCommand,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(SiriNeonBlue.copy(alpha = 0.5f), SiriNeonPurple.copy(alpha = 0.5f))
                ),
                shape = RoundedCornerShape(18.dp)
            ),
        colors = CardDefaults.cardColors(
            containerColor = SiriSurfaceColor
        ),
        shape = RoundedCornerShape(18.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            WidgetHeader(target = command.target, template = command.ui_template)
            
            Spacer(modifier = Modifier.height(12.dp))
            
            val target = command.target?.lowercase()
            if (target != null) {
                when (target) {
                    "peripheral" -> PeripheralWidget(command)
                    "av_matrix" -> AudioVideoMatrixWidget(command)
                    "radios" -> RadiosWidget(command)
                    "power_security" -> PowerSecurityWidget(command)
                    "os_layer" -> OsLayerWidget(command)
                    else -> {
                        Text(
                            text = "Hardware Routing Frame: Target=$target",
                            color = Color.White.copy(alpha = 0.8f),
                            fontSize = 13.sp
                        )
                    }
                }
            } else {
                val template = command.ui_template ?: "disambiguation"
                when (template.lowercase()) {
                    "messaging" -> MessagingWidget(command)
                    "notification_read" -> NotificationReadWidget(command)
                    "comms_action" -> CommsActionWidget(command)
                    "system_toggle" -> SystemToggleWidget(command)
                    "system_slider" -> SystemSliderWidget(command)
                    "accessibility_route" -> AccessibilityRouteWidget(command)
                    "calendar_event" -> CalendarEventWidget(command)
                    "reminder_node" -> ReminderNodeWidget(command)
                    "timer" -> TimerWidget(command)
                    "home_toggle" -> HomeToggleWidget(command)
                    "home_slider" -> HomeSliderWidget(command)
                    "home_scene" -> HomeSceneWidget(command)
                    "media_player" -> MediaPlayerWidget(command)
                    "shazam_match" -> ShazamMatchWidget(command)
                    "media_control" -> MediaControlWidget(command)
                    "screen_anchor" -> ScreenAnchorWidget(command)
                    "in_app_action" -> InAppActionWidget(command)
                    "calculation_display" -> CalculationDisplayWidget(command)
                    "flight_status" -> FlightStatusWidget(command)
                    "translation_card" -> TranslationCardWidget(command)
                    "disambiguation" -> DisambiguationWidget(command)
                    else -> {
                        Text(
                            text = "Unsupported Template: ${command.ui_template}",
                            color = Color.White.copy(alpha = 0.5f),
                            fontSize = 13.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun WidgetHeader(target: String?, template: String?) {
    val (label, icon) = when {
        target?.lowercase() == "peripheral" -> "Peripheral Controller" to Icons.Default.Settings
        target?.lowercase() == "av_matrix" -> "Audio & Visual Matrix" to Icons.Default.PlayArrow
        target?.lowercase() == "radios" -> "Radio Transceivers" to Icons.Default.Refresh
        target?.lowercase() == "power_security" -> "Power Security Architecture" to Icons.Default.Lock
        target?.lowercase() == "os_layer" -> "OS Router Engine" to Icons.Default.Home
        else -> when (template?.lowercase()) {
            "messaging" -> "Messaging" to Icons.AutoMirrored.Filled.Send
            "notification_read" -> "Inbox" to Icons.Default.Email
            "comms_action" -> "Call Assistant" to Icons.Default.Call
            "system_toggle" -> "System Control" to Icons.Default.Build
            "system_slider" -> "Acoustic & Light" to Icons.Default.Settings
            "accessibility_route" -> "Accessibility Panel" to Icons.Default.Face
            "calendar_event" -> "Calendar Logistics" to Icons.Default.DateRange
            "reminder_node" -> "Dynamic Reminders" to Icons.Default.LocationOn
            "timer" -> "Concurrent Timers" to Icons.Default.PlayArrow
            "home_toggle" -> "Home Automation" to Icons.Default.Home
            "home_slider" -> "Climate & Lights" to Icons.Default.ThumbUp
            "home_scene" -> "HomeKit Scenes" to Icons.Default.Star
            "media_player" -> "Music Feed" to Icons.Default.PlayArrow
            "shazam_match" -> "Music ID" to Icons.Default.Search
            "media_control" -> "Media Controller" to Icons.AutoMirrored.Filled.KeyboardArrowLeft
            "screen_anchor" -> "On-Screen Context" to Icons.Default.Share
            "in_app_action" -> "Airdrop & Flows" to Icons.Default.Share
            "calculation_display" -> "Unit Conversion" to Icons.Default.Info
            "flight_status" -> "Logistical Tracker" to Icons.Default.Info
            "translation_card" -> "Linguistic Matrix" to Icons.Default.Refresh
            "disambiguation" -> "Resolve Choice" to Icons.Default.Warning
            else -> "Smart Interaction" to Icons.Default.Star
        }
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = SiriNeonBlue,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = label.uppercase(),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = SiriNeonBlue,
            letterSpacing = 1.5.sp
        )
        Spacer(modifier = Modifier.weight(1f))
        Text(
            text = "Active State",
            fontSize = 9.sp,
            color = Color.White.copy(alpha = 0.4f),
            letterSpacing = 1.sp
        )
    }
    Spacer(modifier = Modifier.height(6.dp))
    HorizontalDivider(color = Color.White.copy(alpha = 0.12f), thickness = 1.dp)
}

// 1. Messaging Node
@Composable
fun MessagingWidget(command: SiriCommand) {
    var isSent by remember { mutableStateOf(false) }
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(vertical = 4.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = when (command.platform?.uppercase()) {
                    "WHATSAPP" -> Color(0xFF25D366)
                    "TELEGRAM" -> Color(0xFF0088CC)
                    else -> SiriNeonPink
                },
                modifier = Modifier.padding(end = 6.dp)
            ) {
                Text(
                    text = command.platform ?: "SMS",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
            Text(
                text = "To: " + (command.recipient ?: "Unknown Recipient"),
                color = Color.White,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White.copy(alpha = 0.08f), RoundedCornerShape(12.dp))
                .padding(12.dp)
        ) {
            Text(
                text = command.message_payload ?: "No content",
                color = Color.White.copy(alpha = 0.9f),
                fontSize = 14.sp
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(
                onClick = {},
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White.copy(alpha = 0.7f)),
                modifier = Modifier.padding(end = 8.dp)
            ) {
                Text("Edit")
            }
            Button(
                onClick = { isSent = true },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isSent) SiriNeonGreen else SiriNeonBlue
                ),
                modifier = Modifier.testTag("messaging_send_button")
            ) {
                Icon(
                    imageVector = if (isSent) Icons.Default.Check else Icons.AutoMirrored.Filled.Send,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(if (isSent) "Sent" else "Send")
            }
        }
    }
}

// 2. Notification stream
@Composable
fun NotificationReadWidget(command: SiriCommand) {
    var replyText by remember { mutableStateOf("") }
    var hasReplied by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(SiriNeonBlue.copy(alpha = 0.2f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = (command.sender ?: "A").take(1).uppercase(),
                    color = SiriNeonBlue,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = command.sender ?: "Unknown Sender",
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                )
                Text(
                    text = "from " + (command.app_source ?: "System Notification"),
                    color = Color.White.copy(alpha = 0.5f),
                    fontSize = 12.sp
                )
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = command.snippet ?: "",
            color = Color.White.copy(alpha = 0.85f),
            fontSize = 14.sp,
            modifier = Modifier.padding(start = 4.dp)
        )
        if (command.can_reply == true) {
            Spacer(modifier = Modifier.height(12.dp))
            if (hasReplied) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = SiriNeonGreen.copy(alpha = 0.15f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Reply sent: \"$replyText\"",
                        color = SiriNeonGreen,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(10.dp),
                        fontWeight = FontWeight.Medium
                    )
                }
            } else {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    TextField(
                        value = replyText,
                        onValueChange = { replyText = it },
                        placeholder = { Text("Type rapid response...", color = Color.White.copy(alpha = 0.4f), fontSize = 13.sp) },
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.White.copy(alpha = 0.05f),
                            unfocusedContainerColor = Color.White.copy(alpha = 0.05f),
                            focusedIndicatorColor = SiriNeonBlue,
                            unfocusedIndicatorColor = Color.Transparent,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("reply_input")
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(
                        onClick = { if (replyText.isNotBlank()) hasReplied = true },
                        modifier = Modifier
                            .size(48.dp)
                            .background(SiriNeonBlue.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                            .testTag("reply_send_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send Reply", tint = SiriNeonBlue)
                    }
                }
            }
        }
    }
}

// 3. Telephony Activity
@Composable
fun CommsActionWidget(command: SiriCommand) {
    var callState by remember { mutableStateOf("Calling...") }
    val isRinging = callState == "Calling..."
    var countSeconds by remember { mutableStateOf(0) }

    LaunchedEffect(isRinging) {
        if (!isRinging) {
            while (true) {
                delay(1000)
                countSeconds++
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .size(64.dp)
                .background(SiriNeonPurple.copy(alpha = 0.15f), CircleShape)
                .border(1.5.dp, SiriNeonPurple, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (command.medium?.contains("VIDEO") == true) Icons.Default.Share else Icons.Default.Call,
                contentDescription = null,
                tint = SiriNeonPurple,
                modifier = Modifier.size(32.dp)
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = command.recipient_name ?: "Unknown Contact",
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            color = Color.White
        )
        Text(
            text = if (isRinging) "Siri " + (command.medium ?: "VOICE_CALL") else "${command.medium} • %02d:%02d".format(countSeconds / 60, countSeconds % 60),
            color = Color.White.copy(alpha = 0.5f),
            fontSize = 13.sp
        )
        Spacer(modifier = Modifier.height(16.dp))
        Row(
            horizontalArrangement = Arrangement.SpaceAround,
            modifier = Modifier.fillMaxWidth()
        ) {
            Button(
                onClick = { callState = "Declined" },
                colors = ButtonDefaults.buttonColors(containerColor = SiriNeonPink)
            ) {
                Text("Decline", color = Color.White)
            }
            if (isRinging) {
                Button(
                    onClick = { callState = "Connected" },
                    colors = ButtonDefaults.buttonColors(containerColor = SiriNeonGreen)
                ) {
                    Text("Answer", color = Color.Black)
                }
            }
        }
    }
}

// 4. System Toggles
@Composable
fun SystemToggleWidget(command: SiriCommand) {
    var isEnabled by remember {
        mutableStateOf(command.target_state?.lowercase() == "true")
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White.copy(alpha = 0.05f), RoundedCornerShape(12.dp))
            .padding(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(
                        if (isEnabled) SiriNeonGreen.copy(alpha = 0.15f) else Color.White.copy(alpha = 0.1f),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = when (command.hardware_component?.uppercase()) {
                        "WIFI" -> Icons.Default.Refresh
                        "BLUETOOTH" -> Icons.Default.Share
                        "FLASHLIGHT" -> Icons.Default.Star
                        "AIRPLANE_MODE" -> Icons.Default.Home
                        else -> Icons.Default.Settings
                    },
                    contentDescription = null,
                    tint = if (isEnabled) SiriNeonGreen else Color.White.copy(alpha = 0.4f)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = command.hardware_component ?: "TOGGLE",
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White,
                    fontSize = 15.sp
                )
                Text(
                    text = if (isEnabled) "Active Option" else "Inactive Option",
                    color = Color.White.copy(alpha = 0.4f),
                    fontSize = 12.sp
                )
            }
        }
        Switch(
            checked = isEnabled,
            onCheckedChange = { isEnabled = it },
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.Black,
                checkedTrackColor = SiriNeonGreen,
                uncheckedThumbColor = Color.White,
                uncheckedTrackColor = Color.White.copy(alpha = 0.2f)
            ),
            modifier = Modifier.testTag("system_toggle_switch")
        )
    }
}

// 5. System Slider volume/brightness
@Composable
fun SystemSliderWidget(command: SiriCommand) {
    var rawPercentage by remember {
        mutableStateOf((command.target_percentage ?: 50).toFloat() / 100f)
    }
    val componentText = command.control_element ?: "VOLUME"
    
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "$componentText Level",
                color = Color.White,
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp
            )
            Text(
                text = "${(rawPercentage * 100).toInt()}%",
                color = SiriNeonBlue,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = if (componentText.uppercase() == "VOLUME") Icons.Default.PlayArrow else Icons.Default.Star,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.6f),
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Slider(
                value = rawPercentage,
                onValueChange = { rawPercentage = it },
                colors = SliderDefaults.colors(
                    thumbColor = SiriNeonBlue,
                    activeTrackColor = SiriNeonBlue,
                    inactiveTrackColor = Color.White.copy(alpha = 0.2f)
                ),
                modifier = Modifier
                    .weight(1f)
                    .testTag("system_slider_control")
            )
        }
    }
}

// 6. Accessibility panel
@Composable
fun AccessibilityRouteWidget(command: SiriCommand) {
    var stateActive by remember { mutableStateOf(true) }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White.copy(alpha = 0.05f), RoundedCornerShape(12.dp))
            .padding(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                Icons.Default.Face,
                contentDescription = null,
                tint = SiriNeonPurple,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = "Route to: " + (command.target_panel ?: "ACCESSIBILITY"),
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                )
                Text(
                    text = "Triggers parameters instantaneously",
                    color = Color.White.copy(alpha = 0.4f),
                    fontSize = 12.sp
                )
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Service State", color = Color.White.copy(alpha = 0.8f), fontSize = 13.sp)
            Button(
                onClick = { stateActive = !stateActive },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (stateActive) SiriNeonPurple else Color.White.copy(alpha = 0.1f)
                ),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
            ) {
                Text(if (stateActive) "Enabled" else "Disabled")
            }
        }
    }
}

// 7. Calendar widget
@Composable
fun CalendarEventWidget(command: SiriCommand) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White.copy(alpha = 0.05f), RoundedCornerShape(12.dp))
            .padding(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(SiriNeonPink.copy(alpha = 0.15f), RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "17",
                    color = SiriNeonPink,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = command.event_title ?: "New Sync Schedule",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    overflow = TextOverflow.Ellipsis,
                    maxLines = 1
                )
                Text(
                    text = (command.start_time_iso ?: "Tomorrow") + " for " + (command.duration_minutes ?: 30) + " mins",
                    color = Color.White.copy(alpha = 0.5f),
                    fontSize = 12.sp
                )
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            horizontalArrangement = Arrangement.End,
            modifier = Modifier.fillMaxWidth()
        ) {
            Surface(
                color = SiriNeonPink.copy(alpha = 0.2f),
                shape = RoundedCornerShape(6.dp),
                border = BorderStroke(1.dp, SiriNeonPink)
            ) {
                Text(
                    text = (command.action ?: "CREATE").uppercase(),
                    color = SiriNeonPink,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

// 8. Reminder Node
@Composable
fun ReminderNodeWidget(command: SiriCommand) {
    var complete by remember { mutableStateOf(false) }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White.copy(alpha = 0.05f), RoundedCornerShape(12.dp))
            .padding(14.dp)
    ) {
        Checkbox(
            checked = complete,
            onCheckedChange = { complete = it },
            colors = CheckboxDefaults.colors(
                checkedColor = SiriNeonBlue,
                uncheckedColor = Color.White.copy(alpha = 0.5f)
            ),
            modifier = Modifier.testTag("reminder_checkbox")
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = command.task_content ?: "Review open anchors",
                color = if (complete) Color.White.copy(alpha = 0.4f) else Color.White,
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp
            )
            Spacer(modifier = Modifier.height(2.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = null,
                    tint = SiriNeonBlue,
                    modifier = Modifier.size(12.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Trigger: " + (command.trigger_type ?: "TIME") + " (" + (command.trigger_value ?: "Immediate") + ")",
                    fontSize = 11.sp,
                    color = Color.White.copy(alpha = 0.4f)
                )
            }
        }
    }
}

// 9. Interactive Timers
@Composable
fun TimerWidget(command: SiriCommand) {
    var timerSeconds by remember { mutableStateOf(command.total_seconds ?: 300) }
    var timerRunning by remember { mutableStateOf(false) }

    LaunchedEffect(timerRunning) {
        if (timerRunning) {
            while (timerSeconds > 0 && timerRunning) {
                delay(1000)
                timerSeconds--
            }
            if (timerSeconds == 0) timerRunning = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White.copy(alpha = 0.05f), RoundedCornerShape(12.dp))
            .padding(14.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                Text(
                    text = command.label ?: "Multi Timer",
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White,
                    fontSize = 15.sp
                )
                Text(
                    text = "%02d:%02d".format(timerSeconds / 60, timerSeconds % 60),
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = SiriNeonBlue
                )
            }
            Row {
                IconButton(
                    onClick = { timerRunning = !timerRunning },
                    modifier = Modifier
                        .size(40.dp)
                        .background(SiriNeonBlue.copy(alpha = 0.15f), CircleShape)
                        .testTag("timer_play_toggle")
                ) {
                    Icon(
                        imageVector = if (timerRunning) Icons.Default.PlayArrow else Icons.Default.PlayArrow, // Toggle play indicator
                        contentDescription = null,
                        tint = SiriNeonBlue
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                IconButton(
                    onClick = {
                        timerSeconds = command.total_seconds ?: 300
                        timerRunning = false
                    },
                    modifier = Modifier
                        .size(40.dp)
                        .background(Color.White.copy(alpha = 0.1f), CircleShape)
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = "Reset", tint = Color.White)
                }
            }
        }
    }
}

// 10. Home Toggle
@Composable
fun HomeToggleWidget(command: SiriCommand) {
    var lightOn by remember { mutableStateOf(command.target_state?.lowercase() == "on") }
    
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White.copy(alpha = 0.05f), RoundedCornerShape(12.dp))
            .padding(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(
                        if (lightOn) SiriNeonBlue.copy(alpha = 0.15f) else Color.White.copy(alpha = 0.1f),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.Home,
                    contentDescription = null,
                    tint = if (lightOn) SiriNeonBlue else Color.White.copy(alpha = 0.4f)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = command.accessory_name ?: "Main Bulb",
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White,
                    fontSize = 14.sp
                )
                Text(
                    text = command.room_location ?: "Living Room",
                    fontSize = 12.sp,
                    color = Color.White.copy(alpha = 0.4f)
                )
            }
        }
        Switch(
            checked = lightOn,
            onCheckedChange = { lightOn = it },
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.Black,
                checkedTrackColor = SiriNeonBlue,
                uncheckedThumbColor = Color.White,
                uncheckedTrackColor = Color.White.copy(alpha = 0.2f)
            ),
            modifier = Modifier.testTag("home_toggle_switch")
        )
    }
}

// 11. Home Slider (climate, dimmers)
@Composable
fun HomeSliderWidget(command: SiriCommand) {
    var scaleValue by remember {
        mutableStateOf((command.current_value ?: 22).toFloat())
    }
    val scaleParam = command.parameter ?: "TEMPERATURE"
    val isTemp = scaleParam.lowercase().contains("temperature")
    
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "${command.accessory_name ?: "Thermostat"} (${command.room_location ?: "Kitchen"})",
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = if (isTemp) "${scaleValue.toInt()}°C" else "${scaleValue.toInt()}%",
                color = SiriNeonPink,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Slider(
            value = scaleValue,
            onValueChange = { scaleValue = it },
            valueRange = if (isTemp) 16f..30f else 0f..100f,
            colors = SliderDefaults.colors(
                thumbColor = SiriNeonPink,
                activeTrackColor = SiriNeonPink,
                inactiveTrackColor = Color.White.copy(alpha = 0.15f)
            ),
            modifier = Modifier.testTag("home_slider_control")
        )
    }
}

// 12. HomeScene
@Composable
fun HomeSceneWidget(command: SiriCommand) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.linearGradient(
                    colors = listOf(SiriNeonBlue.copy(alpha = 0.1f), SiriNeonPurple.copy(alpha = 0.1f))
                ),
                RoundedCornerShape(12.dp)
            )
            .padding(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                Icons.Default.Star,
                contentDescription = null,
                tint = SiriNeonPurple,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = command.scene_name ?: "Sunset Mood",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
                Text(
                    text = "${command.activated_devices_count ?: 4} accessories active",
                    color = Color.White.copy(alpha = 0.6f),
                    fontSize = 12.sp
                )
            }
        }
    }
}

// 13. Music Feed
@Composable
fun MediaPlayerWidget(command: SiriCommand) {
    var playingState by remember { mutableStateOf(command.playback_state ?: "PLAYING") }
    val isPlaying = playingState.uppercase() == "PLAYING"
    
    // Animation for rotating album art
    val infiniteTransition = rememberInfiniteTransition()
    val rotationAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(8000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        )
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White.copy(alpha = 0.05f), RoundedCornerShape(14.dp))
            .padding(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            // Simulated Rotating Vinyl
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .background(Color.Black, CircleShape)
                    .border(1.dp, SiriNeonPurple.copy(alpha = 0.5f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .background(
                            Brush.sweepGradient(
                                colors = listOf(SiriNeonBlue, SiriNeonPink, SiriNeonPurple, SiriNeonBlue)
                            ),
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .background(Color.Black, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .background(Color.White, CircleShape)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = command.track_title ?: "Ambient Synth",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = command.artist_name ?: "Unknown Synthesis",
                    color = Color.White.copy(alpha = 0.5f),
                    fontSize = 12.sp,
                    maxLines = 1
                )
                Text(
                    text = "on " + (command.platform_target ?: "Spotify"),
                    color = SiriNeonPink,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            IconButton(onClick = {}) {
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Back", tint = Color.White)
            }
            IconButton(
                onClick = { playingState = if (isPlaying) "PAUSED" else "PLAYING" },
                modifier = Modifier
                    .size(44.dp)
                    .background(SiriNeonPink.copy(alpha = 0.15f), CircleShape)
                    .testTag("media_play_pause")
            ) {
                Icon(
                    imageVector = if (isPlaying) Icons.Default.PlayArrow else Icons.Default.PlayArrow,
                    contentDescription = "Play/Pause",
                    tint = SiriNeonPink
                )
            }
            IconButton(onClick = {}) {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Next", tint = Color.White) // Mock next icon
            }
        }
    }
}

// 14. Shazam Matching
@Composable
fun ShazamMatchWidget(command: SiriCommand) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xFF007BFF).copy(alpha = 0.12f), SiriNeonBlue.copy(alpha = 0.12f))
                ),
                RoundedCornerShape(14.dp)
            )
            .padding(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(54.dp)
                .background(Color(0xFF007BFF), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Default.Search,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(30.dp)
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = "AUDIO IDENTIFIED",
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF007BFF),
            letterSpacing = 1.sp
        )
        Text(
            text = command.identified_track ?: "Spectre Dynamics",
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            textAlign = TextAlign.Center
        )
        Text(
            text = "by " + (command.identified_artist ?: "Gemini Core"),
            color = Color.White.copy(alpha = 0.5f),
            fontSize = 13.sp,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(10.dp))
        Button(
            onClick = {},
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF007BFF))
        ) {
            Text("Play in Apple Music")
        }
    }
}

// 15. Media control row
@Composable
fun MediaControlWidget(command: SiriCommand) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "Executing command: " + (command.playback_state ?: "SYNC"),
            color = Color.White,
            fontWeight = FontWeight.Medium,
            fontSize = 13.sp
        )
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            horizontalArrangement = Arrangement.SpaceAround,
            modifier = Modifier.fillMaxWidth()
        ) {
            IconButton(
                onClick = {},
                modifier = Modifier.background(Color.White.copy(alpha = 0.08f), CircleShape)
            ) {
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Rewind", tint = SiriNeonBlue)
            }
            IconButton(
                onClick = {},
                modifier = Modifier.background(SiriNeonBlue.copy(alpha = 0.15f), CircleShape)
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = "Pause", tint = SiriNeonBlue)
            }
            IconButton(
                onClick = {},
                modifier = Modifier.background(Color.White.copy(alpha = 0.08f), CircleShape)
            ) {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Skip", tint = SiriNeonBlue) // Mock skip
            }
        }
    }
}

// 16. On screen context
@Composable
fun ScreenAnchorWidget(command: SiriCommand) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White.copy(alpha = 0.05f), RoundedCornerShape(12.dp))
            .padding(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                Icons.Default.Share,
                contentDescription = null,
                tint = SiriNeonPink,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Anchored: " + (command.associated_app ?: "SAFARI"),
                color = SiriNeonPink,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                letterSpacing = 1.sp
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = command.reminder_title ?: "Follow up on anchored asset",
            color = Color.White,
            fontWeight = FontWeight.SemiBold,
            fontSize = 15.sp
        )
        Text(
            text = "Source Reference: " + (command.source_url_or_id ?: "N/A"),
            color = Color.White.copy(alpha = 0.5f),
            fontSize = 12.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

// 17. In app share action
@Composable
fun InAppActionWidget(command: SiriCommand) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White.copy(alpha = 0.05f), RoundedCornerShape(12.dp))
            .padding(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                Icons.Default.Share,
                contentDescription = null,
                tint = SiriNeonBlue,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    text = (command.action_type ?: "SHARE") + " " + (command.source_app ?: "FILES"),
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                Text(
                    text = "To: " + (command.target_recipient ?: "Nearby Contacts"),
                    fontSize = 12.sp,
                    color = Color.White.copy(alpha = 0.5f)
                )
            }
        }
    }
}

// 18. Calculation and unit conversions
@Composable
fun CalculationDisplayWidget(command: SiriCommand) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White.copy(alpha = 0.05f), RoundedCornerShape(12.dp))
            .padding(14.dp)
    ) {
        Text(
            text = command.expression ?: "Math expression",
            color = Color.White.copy(alpha = 0.5f),
            fontSize = 13.sp,
            fontFamily = FontFamily.Monospace
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = command.computed_result ?: "0",
            color = SiriNeonGreen,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace
        )
    }
}

// 19. Flight Status Tracker
@Composable
fun FlightStatusWidget(command: SiriCommand) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White.copy(alpha = 0.05f), RoundedCornerShape(12.dp))
            .padding(14.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                Text(
                    text = (command.airline_code ?: "UA") + " " + (command.flight_number ?: "000"),
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    fontSize = 16.sp
                )
                Text(
                    text = "Gate " + (command.gate ?: "TBA"),
                    fontSize = 13.sp,
                    color = Color.White.copy(alpha = 0.5f)
                )
            }
            Surface(
                color = when (command.status?.uppercase()) {
                    "ON_TIME" -> SiriNeonGreen.copy(alpha = 0.15f)
                    "DELAYED" -> SiriNeonPink.copy(alpha = 0.15f)
                    else -> Color.White.copy(alpha = 0.1f)
                },
                border = BorderStroke(
                    1.dp,
                    when (command.status?.uppercase()) {
                        "ON_TIME" -> SiriNeonGreen
                        "DELAYED" -> SiriNeonPink
                        else -> Color.White.copy(alpha = 0.3f)
                    }
                ),
                shape = RoundedCornerShape(6.dp)
            ) {
                Text(
                    text = command.status ?: "UNKNOWN",
                    color = when (command.status?.uppercase()) {
                        "ON_TIME" -> SiriNeonGreen
                        "DELAYED" -> SiriNeonPink
                        else -> Color.White
                    },
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    }
}

// 20. Translators
@Composable
fun TranslationCardWidget(command: SiriCommand) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White.copy(alpha = 0.05f), RoundedCornerShape(12.dp))
            .padding(14.dp)
    ) {
        Text(
            text = "Source English",
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = SiriNeonPurple
        )
        Text(
            text = command.source_text ?: "Type inquiry...",
            color = Color.White.copy(alpha = 0.7f),
            fontSize = 13.sp
        )
        Spacer(modifier = Modifier.height(10.dp))
        HorizontalDivider(color = Color.White.copy(alpha = 0.08f))
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = "Translated to " + (command.target_language ?: "Hindi"),
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = SiriNeonBlue
        )
        Text(
            text = command.translated_output ?: "Translated Output",
            color = SiriNeonBlue,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

// 21. Disambiguation Picker
@Composable
fun DisambiguationWidget(command: SiriCommand) {
    var selectedOption by remember { mutableStateOf<String?>(null) }
    
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "Which " + (command.field ?: "Item") + "?",
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp
        )
        Spacer(modifier = Modifier.height(8.dp))
        (command.suggestions ?: listOf("Suggestion A", "Suggestion B")).forEach { option ->
            val isSelected = selectedOption == option
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (isSelected) SiriNeonBlue.copy(alpha = 0.15f) else Color.White.copy(alpha = 0.04f)
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .clickable { selectedOption = option }
                    .border(
                        1.dp,
                        if (isSelected) SiriNeonBlue else Color.Transparent,
                        RoundedCornerShape(10.dp)
                    )
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (isSelected) Icons.Default.Check else Icons.Default.Star,
                        contentDescription = null,
                        tint = if (isSelected) SiriNeonBlue else Color.White.copy(alpha = 0.3f),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = option,
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                    )
                }
            }
        }
    }
}

// ==========================================
// NEW VOCAL-TO-HARDWARE CONTROL ENGINE WIDGETS
// ==========================================

@Composable
fun PeripheralWidget(command: SiriCommand) {
    val component = command.component ?: "FLASHLIGHT"
    val action = command.action ?: "ON"
    val intensityValue = command.intensity ?: 100
    
    var localStateOn by remember { mutableStateOf(action == "ON" || action == "LAUNCH") }
    var localIntensity by remember { mutableStateOf(intensityValue.toFloat()) }
    var lensFactor by remember { mutableStateOf("1.0x") }

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = component.uppercase().replace("_", " "),
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
                Text(
                    text = if (localStateOn) "Status: Enabled / Operational" else "Status: Disabled / Idle",
                    color = if (localStateOn) SiriNeonGreen else Color.White.copy(alpha = 0.5f),
                    fontSize = 12.sp
                )
            }
            
            Switch(
                checked = localStateOn,
                onCheckedChange = { localStateOn = it },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = SiriNeonBlue,
                    uncheckedThumbColor = Color.White.copy(alpha = 0.4f),
                    uncheckedTrackColor = Color.White.copy(alpha = 0.1f)
                )
            )
        }
        
        Spacer(modifier = Modifier.height(12.dp))
        
        if (component.uppercase() == "FLASHLIGHT") {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = null,
                    tint = if (localStateOn) SiriNeonGreen else Color.White.copy(alpha = 0.4f),
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Emitter intensity: ${localIntensity.toInt()}%",
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 11.sp
                    )
                    Slider(
                        value = localIntensity,
                        onValueChange = { localIntensity = it },
                        valueRange = 0f..100f,
                        colors = SliderDefaults.colors(
                            thumbColor = SiriNeonBlue,
                            activeTrackColor = SiriNeonBlue,
                            inactiveTrackColor = Color.White.copy(alpha = 0.12f)
                        ),
                        enabled = localStateOn
                    )
                }
            }
            
            if (localStateOn) {
                Spacer(modifier = Modifier.height(8.dp))
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(30.dp)
                ) {
                    val width = size.width
                    val height = size.height
                    val beamPath = androidx.compose.ui.graphics.Path().apply {
                        moveTo(10f, height / 2)
                        lineTo(width - 10f, 0f)
                        lineTo(width - 10f, height)
                        close()
                    }
                    drawPath(
                        path = beamPath,
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                SiriNeonGreen.copy(alpha = 0.4f * (localIntensity / 100f)),
                                Color.Transparent
                            )
                        )
                    )
                }
            }
        } else {
            Text(
                text = "Dual-Aperture Focal Point Array:",
                color = Color.White.copy(alpha = 0.7f),
                fontSize = 11.sp,
                modifier = Modifier.padding(bottom = 6.dp)
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                listOf("0.5x", "1.0x", "2.0x", "5.0x").forEach { zoom ->
                    val isSelected = lensFactor == zoom
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .background(
                                color = if (isSelected) SiriNeonBlue.copy(alpha = 0.25f) else Color.White.copy(alpha = 0.05f),
                                shape = RoundedCornerShape(8.dp)
                            )
                            .border(
                                width = 1.dp,
                                color = if (isSelected) SiriNeonBlue else Color.Transparent,
                                shape = RoundedCornerShape(8.dp)
                            )
                            .clickable { lensFactor = zoom }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = zoom,
                            color = if (isSelected) SiriNeonBlue else Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AudioVideoMatrixWidget(command: SiriCommand) {
    val component = command.component ?: "SYSTEM_VOLUME"
    val action = command.action ?: "SET_VALUE"
    val initialValue = command.value ?: 50
    
    var valueState by remember { mutableStateOf(initialValue.toFloat()) }
    var isMuted by remember { mutableStateOf(action == "MUTE") }

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(
                imageVector = when (component.uppercase()) {
                    "SYSTEM_VOLUME" -> Icons.Default.PlayArrow
                    "MIC_GAIN" -> Icons.Default.Lock
                    else -> Icons.Default.Build
                },
                contentDescription = null,
                tint = SiriNeonPurple,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = component.uppercase().replace("_", " "),
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                Text(
                    text = if (isMuted) "Muted / Suppressed" else "Gain level: ${valueState.toInt()}%",
                    color = if (isMuted) SiriNeonPink else Color.White.copy(alpha = 0.6f),
                    fontSize = 11.sp
                )
            }
            
            IconButton(
                onClick = { isMuted = !isMuted },
                modifier = Modifier
                    .background(
                        if (isMuted) SiriNeonPink.copy(alpha = 0.15f) else Color.White.copy(alpha = 0.06f),
                        CircleShape
                    )
                    .size(36.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Mute",
                    tint = if (isMuted) SiriNeonPink else Color.White.copy(alpha = 0.6f),
                    modifier = Modifier.size(16.dp)
                )
            }
        }
        
        Spacer(modifier = Modifier.height(12.dp))
        
        Slider(
            value = if (isMuted) 0f else valueState,
            onValueChange = { if (!isMuted) valueState = it },
            valueRange = 0f..100f,
            colors = SliderDefaults.colors(
                thumbColor = SiriNeonPurple,
                activeTrackColor = SiriNeonPurple,
                inactiveTrackColor = Color.White.copy(alpha = 0.12f)
            ),
            enabled = !isMuted
        )
        
        if (!isMuted) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                val activeSegments = (valueState / 10).toInt()
                for (i in 0..9) {
                    val isActive = i < activeSegments
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .background(
                                color = if (isActive) SiriNeonPurple.copy(alpha = 0.8f) else Color.White.copy(alpha = 0.1f),
                                shape = RoundedCornerShape(2.dp)
                            )
                    )
                }
            }
        }
    }
}

@Composable
fun RadiosWidget(command: SiriCommand) {
    val targetComponent = command.component ?: "WIFI"
    val targetAction = command.action ?: "TRUE"
    val isTrueFlow = targetAction.uppercase() == "TRUE"
    
    var wifiState by remember { mutableStateOf(if (targetComponent == "WIFI") isTrueFlow else true) }
    var bluetoothState by remember { mutableStateOf(if (targetComponent == "BLUETOOTH") isTrueFlow else false) }
    var cellDataState by remember { mutableStateOf(if (targetComponent == "CELL_DATA") isTrueFlow else true) }
    var hotspotState by remember { mutableStateOf(if (targetComponent == "HOTSPOT") isTrueFlow else false) }
    var gpsState by remember { mutableStateOf(if (targetComponent == "GPS") isTrueFlow else true) }

    val radioItems = listOf(
        Triple("WIFI", "Wi-Fi", wifiState),
        Triple("BLUETOOTH", "Bluetooth", bluetoothState),
        Triple("CELL_DATA", "Cellular", cellDataState),
        Triple("HOTSPOT", "Hotspot", hotspotState),
        Triple("GPS", "GPS Location", gpsState)
    )

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "TRANSCEIVER RADIO ARRAY",
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White.copy(alpha = 0.4f),
            letterSpacing = 1.2.sp,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            radioItems.take(3).forEach { (compKey, label, isEnabled) ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .background(
                            color = if (isEnabled) SiriNeonGreen.copy(alpha = 0.12f) else Color.White.copy(alpha = 0.05f),
                            shape = RoundedCornerShape(12.dp)
                        )
                        .border(
                            width = 1.dp,
                            color = if (isEnabled) SiriNeonGreen.copy(alpha = 0.6f) else Color.White.copy(alpha = 0.08f),
                            shape = RoundedCornerShape(12.dp)
                        )
                        .clickable {
                            when (compKey) {
                                "WIFI" -> wifiState = !wifiState
                                "BLUETOOTH" -> bluetoothState = !bluetoothState
                                "CELL_DATA" -> cellDataState = !cellDataState
                            }
                        }
                        .padding(vertical = 12.dp, horizontal = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = when (compKey) {
                                "WIFI" -> Icons.Default.Share
                                "BLUETOOTH" -> Icons.Default.Refresh
                                else -> Icons.Default.Phone
                            },
                            contentDescription = label,
                            tint = if (isEnabled) SiriNeonGreen else Color.White.copy(alpha = 0.3f),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = label,
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = if (isEnabled) "CONNECTED" else "MUTED",
                            color = if (isEnabled) SiriNeonGreen else Color.White.copy(alpha = 0.4f),
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            radioItems.drop(3).forEach { (compKey, label, isEnabled) ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .background(
                            color = if (isEnabled) SiriNeonGreen.copy(alpha = 0.12f) else Color.White.copy(alpha = 0.05f),
                            shape = RoundedCornerShape(12.dp)
                        )
                        .border(
                            width = 1.dp,
                            color = if (isEnabled) SiriNeonGreen.copy(alpha = 0.6f) else Color.White.copy(alpha = 0.08f),
                            shape = RoundedCornerShape(12.dp)
                        )
                        .clickable {
                            when (compKey) {
                                "HOTSPOT" -> hotspotState = !hotspotState
                                "GPS" -> gpsState = !gpsState
                            }
                        }
                        .padding(vertical = 12.dp, horizontal = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = when (compKey) {
                                "HOTSPOT" -> Icons.Default.Share
                                else -> Icons.Default.Place
                            },
                            contentDescription = label,
                            tint = if (isEnabled) SiriNeonGreen else Color.White.copy(alpha = 0.3f),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = label,
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = if (isEnabled) "BROADCASTING" else "IDLE",
                            color = if (isEnabled) SiriNeonGreen else Color.White.copy(alpha = 0.4f),
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PowerSecurityWidget(command: SiriCommand) {
    val action = command.action ?: "LOW_POWER_MODE"
    val state = command.state ?: "ACTIVE"
    
    var lowPowerActive by remember { mutableStateOf(action == "LOW_POWER_MODE" && state == "ACTIVE") }
    var executionSuccess by remember { mutableStateOf<String?>(null) }

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "POWER & BIOSECURITY",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White.copy(alpha = 0.5f),
                    letterSpacing = 1.2.sp
                )
                Text(
                    text = when (action) {
                        "LOW_POWER_MODE" -> "Optimizing hardware profiles..."
                        "REBOOT" -> "Shutting down system core..."
                        else -> "Encrypting active kernel memory..."
                    },
                    color = Color.White.copy(alpha = 0.6f),
                    fontSize = 11.sp
                )
            }
            
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .padding(4.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(
                        color = Color.White.copy(alpha = 0.08f),
                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 4.dp.toPx())
                    )
                    drawArc(
                        color = if (lowPowerActive) Color.Yellow else SiriNeonGreen,
                        startAngle = -90f,
                        sweepAngle = if (lowPowerActive) 120f else 270f,
                        useCenter = false,
                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 4.dp.toPx())
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = if (lowPowerActive) "35%" else "75%",
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "CAP",
                        color = Color.White.copy(alpha = 0.4f),
                        fontSize = 7.sp
                    )
                }
            }
        }
        
        Spacer(modifier = Modifier.height(14.dp))
        
        if (action == "LOW_POWER_MODE") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White.copy(alpha = 0.04f), RoundedCornerShape(10.dp))
                    .clickable { lowPowerActive = !lowPowerActive }
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = null,
                    tint = if (lowPowerActive) Color.Yellow else Color.White.copy(alpha = 0.4f),
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Low Power Mode (Governor limits active)",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = if (lowPowerActive) "Active: Backlight scaled and backgrounds suspended." else "Inactive: System operating at peak frequencies.",
                        color = Color.White.copy(alpha = 0.5f),
                        fontSize = 10.sp
                    )
                }
            }
        } else {
            Button(
                onClick = { executionSuccess = "System action initiated successfully!" },
                colors = ButtonDefaults.buttonColors(
                    containerColor = SiriNeonPink.copy(alpha = 0.2f),
                    contentColor = Color.White
                ),
                border = BorderStroke(1.dp, SiriNeonPink),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (action == "LOCK_SCREEN") Icons.Default.Lock else Icons.Default.Refresh,
                        contentDescription = null,
                        tint = SiriNeonPink,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (action == "LOCK_SCREEN") "TRIGGER HARD LOCK" else "INITIATE COLD REBOOT",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                }
            }
            executionSuccess?.let { txt ->
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = txt,
                    color = SiriNeonPink,
                    fontSize = 11.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
fun OsLayerWidget(command: SiriCommand) {
    val action = command.action ?: "DEEP_LINK"
    val packageId = command.package_id ?: "com.android.settings"
    val intentUri = command.intent_uri ?: "settings://"
    
    var launching by remember { mutableStateOf(false) }

    LaunchedEffect(launching) {
        if (launching) {
            delay(1500)
            launching = false
        }
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(
                imageVector = Icons.Default.PlayArrow,
                contentDescription = null,
                tint = SiriNeonBlue,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "DEEP ROUTE DECOUPLER",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White.copy(alpha = 0.5f),
                    letterSpacing = 1.2.sp
                )
                Text(
                    text = "Bypassing intermediate app segment menus...",
                    color = Color.White.copy(alpha = 0.6f),
                    fontSize = 11.sp
                )
            }
        }
        
        Spacer(modifier = Modifier.height(10.dp))
        
        Surface(
            color = Color.Black.copy(alpha = 0.4f),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(8.dp))
                .padding(10.dp)
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "PKG:",
                        color = SiriNeonBlue,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier.width(42.dp)
                    )
                    Text(
                        text = packageId,
                        color = Color.White,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "URI:",
                        color = SiriNeonPurple,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier.width(42.dp)
                    )
                    Text(
                        text = intentUri,
                        color = Color.White,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
        
        Spacer(modifier = Modifier.height(12.dp))
        
        Button(
            onClick = { launching = true },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (launching) SiriNeonGreen.copy(alpha = 0.2f) else SiriNeonBlue.copy(alpha = 0.12f),
                contentColor = Color.White
            ),
            border = BorderStroke(1.dp, if (launching) SiriNeonGreen else SiriNeonBlue)
        ) {
            if (launching) {
                CircularProgressIndicator(
                    modifier = Modifier.size(16.dp),
                    color = SiriNeonGreen,
                    strokeWidth = 2.dp
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    "LAUNCHING ROUTE...",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = SiriNeonGreen,
                    letterSpacing = 1.sp
                )
            } else {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Send,
                    contentDescription = null,
                    tint = SiriNeonBlue,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    "DISPATCH HARDWARE INTENT",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = SiriNeonBlue,
                    letterSpacing = 1.sp
                )
            }
        }
    }
}
