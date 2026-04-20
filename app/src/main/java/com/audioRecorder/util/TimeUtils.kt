package com.audioRecorder.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Utility class for formatting dates and times
 */
object TimeUtils {
    
    private val dateTimeFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
    private val fileNameFormat = SimpleDateFormat("yyyy-MM-dd_HH-mm-ss", Locale.getDefault())
    private val displayDateFormat = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault())
    
    /**
     * Generates a timestamp-based filename for recordings
     */
    fun generateFileName(): String {
        return "Recording_${fileNameFormat.format(Date())}.m4a"
    }
    
    /**
     * Formats timestamp to readable date/time string
     */
    fun formatDateTime(timestamp: Long): String {
        return displayDateFormat.format(Date(timestamp))
    }
    
    /**
     * Formats duration in milliseconds to MM:SS format
     */
    fun formatDuration(durationMs: Long): String {
        val totalSeconds = durationMs / 1000
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60
        return String.format("%02d:%02d", minutes, seconds)
    }
    
    /**
     * Formats duration in milliseconds to HH:MM:SS format
     */
    fun formatDurationLong(durationMs: Long): String {
        val totalSeconds = durationMs / 1000
        val hours = totalSeconds / 3600
        val minutes = (totalSeconds % 3600) / 60
        val seconds = totalSeconds % 60
        
        return if (hours > 0) {
            String.format("%02d:%02d:%02d", hours, minutes, seconds)
        } else {
            String.format("%02d:%02d", minutes, seconds)
        }
    }
}
