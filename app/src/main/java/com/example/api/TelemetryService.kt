package com.example.api

import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class TelemetrySeverity {
    INFO, WARNING, ERROR, SEVERE
}

data class TelemetryEntry(
    val timestamp: String,
    val tag: String,
    val severity: TelemetrySeverity,
    val message: String,
    val throwable: Throwable? = null
)

object TelemetryService {
    private const val MAX_LOGS_RETAINED = 100
    private val dateFormat = SimpleDateFormat("HH:mm:ss.SSS", Locale.getDefault())
    
    private val _logs = MutableStateFlow<List<TelemetryEntry>>(emptyList())
    val logs: StateFlow<List<TelemetryEntry>> = _logs.asStateFlow()

    fun log(tag: String, severity: TelemetrySeverity, message: String, throwable: Throwable? = null) {
        val entry = TelemetryEntry(
            timestamp = dateFormat.format(Date()),
            tag = tag,
            severity = severity,
            message = message,
            throwable = throwable
        )
        
        // Print to the Android system console / Logcat
        val logMsg = "[${entry.timestamp}] $tag: $message"
        when (severity) {
            TelemetrySeverity.INFO -> Log.i(tag, logMsg, throwable)
            TelemetrySeverity.WARNING -> Log.w(tag, logMsg, throwable)
            TelemetrySeverity.ERROR -> Log.e(tag, logMsg, throwable)
            TelemetrySeverity.SEVERE -> Log.e(tag, "🚨 CRITICAL: $logMsg", throwable)
        }

        // Thread-safe update of live telemetry stream
        synchronized(this) {
            val newList = _logs.value.toMutableList()
            newList.add(entry)
            if (newList.size > MAX_LOGS_RETAINED) {
                newList.removeAt(0)
            }
            _logs.value = newList
        }
    }

    fun info(tag: String, message: String) = log(tag, TelemetrySeverity.INFO, message)
    fun warn(tag: String, message: String, throwable: Throwable? = null) = log(tag, TelemetrySeverity.WARNING, message, throwable)
    fun error(tag: String, message: String, throwable: Throwable? = null) = log(tag, TelemetrySeverity.ERROR, message, throwable)
    fun severe(tag: String, message: String, throwable: Throwable? = null) = log(tag, TelemetrySeverity.SEVERE, message, throwable)

    fun clear() {
        synchronized(this) {
            _logs.value = emptyList()
        }
    }
}
