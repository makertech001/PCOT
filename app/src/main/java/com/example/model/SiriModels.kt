package com.example.model

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class SiriCommand(
    val ui_template: String? = null,
    
    // New Vocal-to-Hardware Schema Field Mappings
    val target: String? = null,
    val component: String? = null,
    val action: String? = null,
    val intensity: Int? = null,
    val value: Int? = null,
    val state: String? = null,
    val package_id: String? = null,
    val intent_uri: String? = null,
    
    // Category 01: COMMUNICATION & MESSAGING INTERACTION
    val platform: String? = null,
    val recipient: String? = null,
    val message_payload: String? = null,
    val app_source: String? = null,
    val sender: String? = null,
    val snippet: String? = null,
    val can_reply: Boolean? = null,
    val medium: String? = null,
    val recipient_name: String? = null,
    val contact_id: String? = null,
    
    // Category 02: DEVICE CONTROL & ACCESSIBILITY MANAGEMENT
    val hardware_component: String? = null,
    val target_state: String? = null,
    val control_element: String? = null,
    val target_percentage: Int? = null,
    val target_panel: String? = null,
    
    // Category 03: PRODUCTIVITY & TIME LOGISTICS
    val event_title: String? = null,
    val start_time_iso: String? = null,
    val duration_minutes: Int? = null,
    val task_content: String? = null,
    val trigger_type: String? = null,
    val trigger_value: String? = null,
    val duration_label: String? = null,
    val total_seconds: Int? = null,
    val label: String? = null,
    
    // Category 04: SMART HOME AUTOMATION
    val accessory_name: String? = null,
    val room_location: String? = null,
    val parameter: String? = null,
    val current_value: Int? = null,
    val scene_name: String? = null,
    val activated_devices_count: Int? = null,
    
    // Category 05: MEDIA, ENTERTAINMENT & AUDIO ID
    val track_title: String? = null,
    val artist_name: String? = null,
    val platform_target: String? = null,
    val playback_state: String? = null,
    val identified_track: String? = null,
    val identified_artist: String? = null,
    val album_art_url: String? = null,
    
    // Category 06: ON-SCREEN CONTEXT & IN-APP AWARENESS
    val associated_app: String? = null,
    val source_url_or_id: String? = null,
    val reminder_title: String? = null,
    val source_app: String? = null,
    val action_type: String? = null,
    val target_recipient: String? = null,
    
    // Category 07: KNOWLEDGE, LOGIC & INSTRUMENTAL UTILITIES
    val expression: String? = null,
    val computed_result: String? = null,
    val airline_code: String? = null,
    val flight_number: String? = null,
    val status: String? = null,
    val gate: String? = null,
    val source_text: String? = null,
    val target_language: String? = null,
    val translated_output: String? = null,
    
    // Disambiguation
    val field: String? = null,
    val suggestions: List<String>? = null
)

data class ChatMessage(
    val id: String,
    val text: String,
    val isUser: Boolean,
    val timestamp: Long = System.currentTimeMillis(),
    val command: SiriCommand? = null,
    val commands: List<SiriCommand>? = null
)

enum class SiriState {
    IDLE,
    LISTENING,
    THINKING,
    SPEAKING
}

enum class SpeechEngineMode {
    REALTIME_MIC,
    GEMINI_CLOUD_AUDIO
}

