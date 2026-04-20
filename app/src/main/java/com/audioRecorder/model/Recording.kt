package com.audioRecorder.model

import android.net.Uri

/**
 * Data class representing an audio recording
 */
data class Recording(
    val id: Long,
    val name: String,
    val uri: Uri,
    val filePath: String, // Direct file path as fallback for playback
    val duration: Long, // Duration in milliseconds
    val dateAdded: Long, // Timestamp when recording was added
    val size: Long // File size in bytes
) {
    /**
     * Returns formatted duration as MM:SS
     */
    fun getFormattedDuration(): String {
        val totalSeconds = duration / 1000
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60
        return String.format("%02d:%02d", minutes, seconds)
    }
    
    /**
     * Returns formatted file size
     */
    fun getFormattedSize(): String {
        return when {
            size < 1024 -> "$size B"
            size < 1024 * 1024 -> String.format("%.1f KB", size / 1024.0)
            else -> String.format("%.1f MB", size / (1024.0 * 1024.0))
        }
    }
}
