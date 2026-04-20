package com.audioRecorder.ui

import android.Manifest
import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.IBinder
import android.view.View
import android.view.animation.LinearInterpolator
import android.widget.EditText
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.audioRecorder.R
import com.audioRecorder.adapter.RecordingAdapter
import com.audioRecorder.databinding.ActivityMainBinding
import com.audioRecorder.model.Recording
import com.audioRecorder.model.RecordingState
import com.audioRecorder.service.RecordingService
import com.audioRecorder.util.PermissionUtils
import com.audioRecorder.viewmodel.RecordingViewModel
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

/**
 * Main activity for the audio recorder application
 */
class MainActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityMainBinding
    private val viewModel: RecordingViewModel by viewModels()
       
    private var recordingService: RecordingService? = null
    private var serviceBound = false
    
    private lateinit var recordingAdapter: RecordingAdapter
    
    // Recording indicator animation
    private var recordingAnimator: ObjectAnimator? = null
    
    private val serviceConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            val binder = service as RecordingService.RecordingBinder
            recordingService = binder.getService()
            serviceBound = true
            observeServiceState()
        }
        
        override fun onServiceDisconnected(name: ComponentName?) {
            recordingService = null
            serviceBound = false
        }
    }
    
    // Permission request launcher
    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val allGranted = permissions.all { it.value }
        if (allGranted) {
            viewModel.setHasPermissions(true)
            showMainContent()
        } else {
            viewModel.setHasPermissions(false)
            showPermissionRequest()
        }
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        setupRecyclerView()
        setupClickListeners()
        observeViewModel()
        checkPermissions()
    }
    
    override fun onStart() {
        super.onStart()
        // Bind to recording service
        Intent(this, RecordingService::class.java).also { intent ->
            bindService(intent, serviceConnection, Context.BIND_AUTO_CREATE)
        }
    }
    
    override fun onStop() {
        super.onStop()
        if (serviceBound) {
            unbindService(serviceConnection)
            serviceBound = false
        }
    }
    
    /**
     * Sets up the RecyclerView for recordings list
     */
    private fun setupRecyclerView() {
        recordingAdapter = RecordingAdapter(
            onRenameClick = { recording -> showRenameDialog(recording) },
            onDeleteClick = { recording -> showDeleteConfirmation(recording) }
        )
        
        binding.recordingsRecyclerView.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = recordingAdapter
        }
    }
    
    /**
     * Sets up click listeners for UI elements
     */
    private fun setupClickListeners() {
        binding.recordButton.setOnClickListener {
            if (viewModel.recordingState.value is RecordingState.Recording) {
                stopRecording()
            } else {
                startRecording()
            }
        }
        
        binding.pauseButton.setOnClickListener {
            if (viewModel.recordingState.value is RecordingState.Paused) {
                resumeRecording()
            } else {
                pauseRecording()
            }
        }
        
        binding.grantPermissionButton.setOnClickListener {
            requestPermissions()
        }
    }
    
    /**
     * Observes ViewModel state changes
     */
    private fun observeViewModel() {
        lifecycleScope.launch {
            viewModel.recordings.collectLatest { recordings ->
                recordingAdapter.submitList(recordings)
                binding.noRecordingsText.visibility = 
                    if (recordings.isEmpty()) View.VISIBLE else View.GONE
            }
        }
        
        lifecycleScope.launch {
            viewModel.errorMessage.collectLatest { error ->
                error?.let {
                    Toast.makeText(this@MainActivity, it, Toast.LENGTH_SHORT).show()
                    viewModel.clearError()
                }
            }
        }
        
        lifecycleScope.launch {
            viewModel.recordingDuration.collectLatest { duration ->
                binding.timerText.text = viewModel.getFormattedDuration()
            }
        }
        
        lifecycleScope.launch {
            viewModel.amplitude.collectLatest { amplitude ->
                binding.waveformView.updateAmplitude(amplitude)
            }
        }
    }
    
    /**
     * Observes recording service state
     */
    private fun observeServiceState() {
        var isInitialObservation = true
        
        recordingService?.let { service ->
            lifecycleScope.launch {
                service.isRecording.collectLatest { isRecording ->
                    if (isInitialObservation) {
                        isInitialObservation = false
                        if (isRecording) {
                            viewModel.setRecordingState(RecordingState.Recording)
                            updateRecordingUI(true, service.isPaused.value)
                        }
                    } else if (isRecording) {
                        viewModel.setRecordingState(RecordingState.Recording)
                        updateRecordingUI(true, service.isPaused.value)
                    } else {
                        viewModel.setRecordingState(RecordingState.Idle)
                        updateRecordingUI(false)
                        // Wait for MediaScanner to complete before loading recordings
                        kotlinx.coroutines.delay(2500)
                        viewModel.loadRecordings()
                        Toast.makeText(this@MainActivity, "Recording saved", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            
            lifecycleScope.launch {
                service.isPaused.collectLatest { isPaused ->
                    if (service.isRecording.value) {
                        if (isPaused) {
                            viewModel.setRecordingState(RecordingState.Paused)
                        } else {
                            viewModel.setRecordingState(RecordingState.Recording)
                        }
                        updateRecordingUI(true, isPaused)
                    }
                }
            }
            
            lifecycleScope.launch {
                service.recordingDuration.collectLatest { duration ->
                    viewModel.setRecordingDuration(duration)
                }
            }
            
            lifecycleScope.launch {
                service.amplitude.collectLatest { amplitude ->
                    viewModel.setAmplitude(amplitude)
                }
            }
        }
    }
    
    /**
     * Updates UI based on recording state
     */
    private fun updateRecordingUI(isRecording: Boolean, isPaused: Boolean = false) {
        if (isRecording) {
            binding.recordButton.text = getString(R.string.stop)
            binding.recordButton.setIconResource(android.R.drawable.ic_menu_close_clear_cancel)
            binding.recordingIndicator.visibility = View.VISIBLE
            binding.waveformView.setRecording(true)
            binding.pauseButton.visibility = View.VISIBLE
            
            if (isPaused) {
                binding.pauseButton.text = getString(R.string.resume)
                binding.pauseButton.setIconResource(android.R.drawable.ic_media_play)
                binding.recordingIndicator.visibility = View.INVISIBLE
                binding.waveformView.setRecording(false)
            } else {
                binding.pauseButton.text = getString(R.string.pause)
                binding.pauseButton.setIconResource(android.R.drawable.ic_media_pause)
            }
            
            startRecordingAnimation()
        } else {
            binding.recordButton.text = getString(R.string.record)
            binding.recordButton.setIconResource(android.R.drawable.ic_btn_speak_now)
            binding.recordingIndicator.visibility = View.INVISIBLE
            binding.waveformView.setRecording(false)
            binding.pauseButton.visibility = View.GONE
            stopRecordingAnimation()
            binding.timerText.text = "00:00"
        }
    }
    
    /**
     * Starts pulsing animation for recording indicator
     */
    private fun startRecordingAnimation() {
        recordingAnimator = ObjectAnimator.ofFloat(
            binding.recordingIndicator,
            View.ALPHA,
            1f, 0.3f, 1f
        ).apply {
            duration = 1000
            repeatCount = ValueAnimator.INFINITE
            interpolator = LinearInterpolator()
            start()
        }
    }
    
    /**
     * Stops recording indicator animation
     */
    private fun stopRecordingAnimation() {
        recordingAnimator?.cancel()
        recordingAnimator = null
        binding.recordingIndicator.alpha = 1f
    }
    
    /**
     * Starts audio recording
     */
    private fun startRecording() {
        if (!PermissionUtils.hasAudioPermission(this)) {
            Toast.makeText(this, R.string.permission_audio_message, Toast.LENGTH_SHORT).show()
            requestPermissions()
            return
        }
        
        val fileName = viewModel.generateFileName()
        
        // Start foreground service
        val intent = Intent(this, RecordingService::class.java).apply {
            action = RecordingService.ACTION_START
            putExtra(RecordingService.EXTRA_FILE_NAME, fileName)
        }
        ContextCompat.startForegroundService(this, intent)
        
        // Bind to service if not already bound
        if (!serviceBound) {
            bindService(intent, serviceConnection, Context.BIND_AUTO_CREATE)
        }
    }
    
    /**
     * Stops audio recording
     */
    private fun stopRecording() {
        recordingService?.stopRecording()
    }
    
    /**
     * Pauses audio recording
     */
    private fun pauseRecording() {
        recordingService?.pauseRecording()
    }
    
    /**
     * Resumes paused audio recording
     */
    private fun resumeRecording() {
        recordingService?.resumeRecording()
    }
    
    /**
     * Checks if required permissions are granted
     */
    private fun checkPermissions() {
        if (PermissionUtils.hasRequiredPermissions(this)) {
            viewModel.setHasPermissions(true)
            showMainContent()
        } else {
            viewModel.setHasPermissions(false)
            showPermissionRequest()
        }
    }
    
    /**
     * Requests required permissions
     */
    private fun requestPermissions() {
        permissionLauncher.launch(PermissionUtils.getRequiredPermissions())
    }
    
    /**
     * Shows the main content view
     */
    private fun showMainContent() {
        binding.permissionLayout.visibility = View.GONE
        binding.mainContent.visibility = View.VISIBLE
        viewModel.loadRecordings()
    }
    
    /**
     * Shows the permission request view
     */
    private fun showPermissionRequest() {
        binding.permissionLayout.visibility = View.VISIBLE
        binding.mainContent.visibility = View.GONE
        
        // Update message based on which permission is missing
        binding.permissionMessage.text = if (!PermissionUtils.hasAudioPermission(this)) {
            getString(R.string.permission_audio_message)
        } else {
            getString(R.string.permission_storage_message)
        }
    }
    
    /**
     * Shows rename dialog for a recording
     */
    private fun showRenameDialog(recording: Recording) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_rename, null)
        val editText = dialogView.findViewById<EditText>(R.id.renameEditText)
        editText.setText(recording.name)
        editText.selectAll()
        
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.rename_recording)
            .setView(dialogView)
            .setPositiveButton(R.string.save) { dialog, _ ->
                val newName = editText.text.toString()
                if (newName.isNotBlank()) {
                    viewModel.renameRecording(recording, newName)
                    Toast.makeText(this, "Recording renamed", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, R.string.error_name_empty, Toast.LENGTH_SHORT).show()
                }
                dialog.dismiss()
            }
            .setNegativeButton(R.string.cancel) { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }
    
    /**
     * Shows delete confirmation dialog
     */
    private fun showDeleteConfirmation(recording: Recording) {
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.delete_confirmation)
            .setMessage(getString(R.string.delete_confirmation_message, recording.name))
            .setPositiveButton(R.string.delete) { dialog, _ ->
                recordingAdapter.stopPlayback() // Stop playback before deletion
                viewModel.deleteRecording(recording)
                Toast.makeText(this, "Recording deleted", Toast.LENGTH_SHORT).show()
                dialog.dismiss()
            }
            .setNegativeButton(R.string.cancel) { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }
    
    override fun onDestroy() {
        super.onDestroy()
        recordingAdapter.stopPlayback()
    }
}
