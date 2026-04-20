package com.audioRecorder.model

/**
 * Sealed class representing recording state
 */
sealed class RecordingState {
    object Idle : RecordingState()
    object Recording : RecordingState()
    object Paused : RecordingState()
    data class Error(val message: String) : RecordingState()
}
