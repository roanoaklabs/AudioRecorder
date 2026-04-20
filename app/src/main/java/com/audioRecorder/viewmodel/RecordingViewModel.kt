package com.audioRecorder.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.audioRecorder.model.Recording
import com.audioRecorder.model.RecordingState
import com.audioRecorder.repository.RecordingRepository
import com.audioRecorder.util.TimeUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel for managing recording state and recordings list
 */
class RecordingViewModel(application: Application) : AndroidViewModel(application) {
    
    private val repository = RecordingRepository(application)
    
    // Recording state
    private val _recordingState = MutableStateFlow<RecordingState>(RecordingState.Idle)
    val recordingState: StateFlow<RecordingState> = _recordingState
    
    // Current recording duration
    private val _recordingDuration = MutableStateFlow(0L)
    val recordingDuration: StateFlow<Long> = _recordingDuration
    
    // Current amplitude
    private val _amplitude = MutableStateFlow(0)
    val amplitude: StateFlow<Int> = _amplitude
    
    // List of recordings
    private val _recordings = MutableStateFlow<List<Recording>>(emptyList())
    val recordings: StateFlow<List<Recording>> = _recordings
    
    // Error messages
    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage
    
    // Permission state
    private val _hasPermissions = MutableStateFlow(false)
    val hasPermissions: StateFlow<Boolean> = _hasPermissions
    
    // Current recording filename
    private val _currentFileName = MutableStateFlow("")
    val currentFileName: StateFlow<String> = _currentFileName
    
    init {
        loadRecordings()
    }
    
    /**
     * Generates a new filename for recording
     */
    fun generateFileName(): String {
        val fileName = TimeUtils.generateFileName()
        _currentFileName.value = fileName
        return fileName
    }
    
    /**
     * Updates recording state
     */
    fun setRecordingState(state: RecordingState) {
        _recordingState.value = state
    }
    
    /**
     * Updates recording duration
     */
    fun setRecordingDuration(duration: Long) {
        _recordingDuration.value = duration
    }
    
    /**
     * Updates amplitude
     */
    fun setAmplitude(amplitude: Int) {
        _amplitude.value = amplitude
    }
    
    /**
     * Updates permission state
     */
    fun setHasPermissions(has: Boolean) {
        _hasPermissions.value = has
    }
    
    /**
     * Loads all recordings from storage
     */
    fun loadRecordings() {
        viewModelScope.launch {
            try {
                val recordingList = repository.getRecordings()
                _recordings.value = recordingList
            } catch (e: Exception) {
                e.printStackTrace()
                _errorMessage.value = "Failed to load recordings"
            }
        }
    }
    
    /**
     * Renames a recording
     */
    fun renameRecording(recording: Recording, newName: String) {
        viewModelScope.launch {
            try {
                // Check if name is empty
                if (newName.isBlank()) {
                    _errorMessage.value = "Name cannot be empty"
                    return@launch
                }
                
                // Check for duplicate names
                if (repository.nameExists(newName, recording.id)) {
                    _errorMessage.value = "A recording with this name already exists"
                    return@launch
                }
                
                // Perform rename
                val success = repository.renameRecording(recording, newName.trim())
                if (success) {
                    loadRecordings() // Refresh the list
                } else {
                    _errorMessage.value = "Failed to rename recording"
                }
            } catch (e: Exception) {
                e.printStackTrace()
                _errorMessage.value = "Failed to rename recording"
            }
        }
    }
    
    /**
     * Deletes a recording
     */
    fun deleteRecording(recording: Recording) {
        viewModelScope.launch {
            try {
                val success = repository.deleteRecording(recording)
                if (success) {
                    loadRecordings() // Refresh the list
                } else {
                    _errorMessage.value = "Failed to delete recording"
                }
            } catch (e: Exception) {
                e.printStackTrace()
                _errorMessage.value = "Failed to delete recording"
            }
        }
    }
    
    /**
     * Clears error message
     */
    fun clearError() {
        _errorMessage.value = null
    }
    
    /**
     * Gets formatted duration string
     */
    fun getFormattedDuration(): String {
        return TimeUtils.formatDuration(_recordingDuration.value)
    }
}
