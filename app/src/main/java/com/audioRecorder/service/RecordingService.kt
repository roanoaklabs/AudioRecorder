package com.audioRecorder.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.MediaScannerConnection
import android.media.MediaRecorder
import android.os.Binder
import android.os.Build
import android.os.Environment
import android.os.IBinder
import android.os.SystemClock
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import com.audioRecorder.R
import com.audioRecorder.ui.MainActivity
import com.audioRecorder.util.TimeUtils
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.io.File

/**
 * Foreground service for audio recording that continues when app is backgrounded
 */
class RecordingService : Service() {
    
    companion object {
        const val CHANNEL_ID = "recording_channel"
        const val NOTIFICATION_ID = 1
        const val ACTION_START = "com.audioRecorder.START_RECORDING"
        const val ACTION_STOP = "com.audioRecorder.STOP_RECORDING"
        const val ACTION_PAUSE = "com.audioRecorder.PAUSE_RECORDING"
        const val ACTION_RESUME = "com.audioRecorder.RESUME_RECORDING"
        
        const val EXTRA_FILE_NAME = "file_name"
    }
    
    private val binder = RecordingBinder()
    private var mediaRecorder: MediaRecorder? = null
    private var recordingJob: Job? = null
    private val serviceScope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    
    private val _isRecording = MutableStateFlow(false)
    val isRecording: StateFlow<Boolean> = _isRecording
    
    private val _isPaused = MutableStateFlow(false)
    val isPaused: StateFlow<Boolean> = _isPaused
    
    private val _recordingDuration = MutableStateFlow(0L)
    val recordingDuration: StateFlow<Long> = _recordingDuration
    
    private val _amplitude = MutableStateFlow(0)
    val amplitude: StateFlow<Int> = _amplitude
    
    private val _currentFileName = MutableStateFlow("")
    val currentFileName: StateFlow<String> = _currentFileName
    
    private val _currentFilePath = MutableStateFlow("")
    val currentFilePath: StateFlow<String> = _currentFilePath
    
    private var recordingStartTime = 0L
    private var pausedDuration = 0L
    private var lastPauseTime = 0L
    
    inner class RecordingBinder : Binder() {
        fun getService(): RecordingService = this@RecordingService
    }
    
    override fun onBind(intent: Intent?): IBinder = binder
    
    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }
    
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START -> {
                val fileName = intent.getStringExtra(EXTRA_FILE_NAME) ?: TimeUtils.generateFileName()
                startRecording(fileName)
            }
            ACTION_STOP -> {
                stopRecording()
            }
            ACTION_PAUSE -> {
                pauseRecording()
            }
            ACTION_RESUME -> {
                resumeRecording()
            }
        }
        return START_NOT_STICKY
    }
    
    override fun onDestroy() {
        super.onDestroy()
        stopRecording()
        serviceScope.cancel()
    }
    
    /**
     * Creates the notification channel for the foreground service
     */
    private fun createNotificationChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            getString(R.string.notification_channel_name),
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = getString(R.string.notification_channel_description)
            setShowBadge(false)
        }
        
        val notificationManager = getSystemService(NotificationManager::class.java)
        notificationManager.createNotificationChannel(channel)
    }
    
    /**
     * Creates the foreground notification
     */
    private fun createNotification(): Notification {
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        val elapsedTime = formatElapsedTime(_recordingDuration.value)
        
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle(getString(R.string.notification_title))
            .setContentText("Duration: $elapsedTime")
            .setSmallIcon(android.R.drawable.ic_btn_speak_now)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .setSilent(true)
            .build()
    }
    
    /**
     * Starts audio recording
     */
    fun startRecording(fileName: String) {
        if (_isRecording.value) return
        
        try {
            // Prepare MediaRecorder
            mediaRecorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(this)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }.apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setAudioEncodingBitRate(128000)
                setAudioSamplingRate(44100)
                
                // Set output file path in Recordings directory
                val recordingsDir = File(
                    Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MUSIC),
                    "Recordings"
                )
                if (!recordingsDir.exists()) {
                    recordingsDir.mkdirs()
                }
                
                val outputFile = File(recordingsDir, fileName)
                setOutputFile(outputFile.absolutePath)
                
                prepare()
                start()
            }
            
            _currentFileName.value = fileName
            _currentFilePath.value = File(
                Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MUSIC),
                "Recordings"
            ).absolutePath + "/" + fileName
            _isRecording.value = true
            recordingStartTime = SystemClock.elapsedRealtime()
            pausedDuration = 0L
            
            // Start foreground service with notification
            val notification = createNotification()
            ServiceCompat.startForeground(
                this,
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE
            )
            
            // Start timer and amplitude updates
            startTimerAndAmplitude()
            
        } catch (e: Exception) {
            e.printStackTrace()
            _isRecording.value = false
            mediaRecorder?.release()
            mediaRecorder = null
        }
    }
    
    /**
     * Stops the current recording
     */
    fun stopRecording() {
        if (!_isRecording.value) return
        
        val outputFilePath = getOutputFilePath()
        
        try {
            recordingJob?.cancel()
            mediaRecorder?.apply {
                stop()
                release()
            }
            mediaRecorder = null
            
            // Scan the file into MediaStore so it appears in the system
            if (outputFilePath.isNotEmpty()) {
                MediaScannerConnection.scanFile(
                    this,
                    arrayOf(outputFilePath),
                    arrayOf("audio/mp4"),
                    null
                )
            }
            
            _isRecording.value = false
            _isPaused.value = false
            _recordingDuration.value = 0L
            _amplitude.value = 0
            
            // Stop foreground service
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf()
            
            // Add delay to ensure MediaScanner completes indexing
            // This gives the system time to register the file in MediaStore
            serviceScope.launch {
                delay(2000) // Wait 2 seconds for MediaScanner to complete
                _currentFilePath.value = "" // Clear after delay
            }
            
        } catch (e: Exception) {
            e.printStackTrace()
            _isRecording.value = false
            _isPaused.value = false
            mediaRecorder?.release()
            mediaRecorder = null
        }
    }
    
    /**
     * Pauses the current recording
     */
    fun pauseRecording() {
        if (!_isRecording.value || _isPaused.value) return
        
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                mediaRecorder?.pause()
                lastPauseTime = SystemClock.elapsedRealtime()
                _isPaused.value = true
                updateNotification()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
    
    /**
     * Resumes a paused recording
     */
    fun resumeRecording() {
        if (!_isRecording.value || !_isPaused.value) return
        
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                mediaRecorder?.resume()
                pausedDuration += SystemClock.elapsedRealtime() - lastPauseTime
                _isPaused.value = false
                updateNotification()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
    
    /**
     * Updates the notification (used when pausing/resuming)
     */
    private fun updateNotification() {
        val notification = createNotification()
        val notificationManager = getSystemService(NotificationManager::class.java)
        notificationManager.notify(NOTIFICATION_ID, notification)
    }
    
    /**
     * Starts the timer and amplitude monitoring coroutine
     */
    private fun startTimerAndAmplitude() {
        recordingJob = serviceScope.launch {
            while (isActive && _isRecording.value) {
                // Update recording duration
                val currentTime = SystemClock.elapsedRealtime()
                _recordingDuration.value = currentTime - recordingStartTime - pausedDuration
                
                // Update notification with current duration
                val notification = createNotification()
                val notificationManager = getSystemService(NotificationManager::class.java)
                notificationManager.notify(NOTIFICATION_ID, notification)
                
                // Get amplitude from MediaRecorder
                try {
                    val amp = mediaRecorder?.maxAmplitude ?: 0
                    _amplitude.value = amp
                } catch (e: Exception) {
                    _amplitude.value = 0
                }
                
                delay(100) // Update every 100ms
            }
        }
    }
    
    /**
     * Formats elapsed time as MM:SS
     */
    private fun formatElapsedTime(millis: Long): String {
        val totalSeconds = millis / 1000
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60
        return String.format("%02d:%02d", minutes, seconds)
    }
    
    /**
     * Gets the output file path for the current recording
     */
    fun getOutputFilePath(): String {
        val fileName = _currentFileName.value.ifEmpty { TimeUtils.generateFileName() }
        val recordingsDir = File(
            Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MUSIC),
            "Recordings"
        )
        return File(recordingsDir, fileName).absolutePath
    }
}
