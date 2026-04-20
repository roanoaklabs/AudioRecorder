package com.audioRecorder.adapter

import android.media.MediaPlayer
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ProgressBar
import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.audioRecorder.R
import com.audioRecorder.model.Recording
import com.audioRecorder.util.TimeUtils

/**
 * Adapter for displaying recordings in a RecyclerView with inline playback
 */
class RecordingAdapter(
    private val onRenameClick: (Recording) -> Unit,
    private val onDeleteClick: (Recording) -> Unit
) : ListAdapter<Recording, RecordingAdapter.RecordingViewHolder>(RecordingDiffCallback()) {
    
    private var currentlyPlayingId: Long? = null
    private var mediaPlayer: MediaPlayer? = null
    private var currentPosition = 0
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecordingViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_recording, parent, false)
        return RecordingViewHolder(view)
    }
    
    override fun onViewRecycled(holder: RecordingViewHolder) {
        super.onViewRecycled(holder)
        if (holder.recordingId == currentlyPlayingId) {
            stopPlayback()
        }
    }
    
    override fun onBindViewHolder(holder: RecordingViewHolder, position: Int) {
        val recording = getItem(position)
        holder.bind(recording)
    }
    
    /**
     * Stops any currently playing audio and releases resources
     */
    fun stopPlayback() {
        try {
            mediaPlayer?.let { player ->
                if (player.isPlaying) {
                    try {
                        player.stop()
                    } catch (e: Exception) {
                        // Ignore stop errors
                    }
                }
                try {
                    player.release()
                } catch (e: Exception) {
                    // Ignore release errors
                }
            }
        } catch (e: Exception) {
            // Ignore any errors during cleanup
        } finally {
            mediaPlayer = null
            currentlyPlayingId = null
            currentPosition = 0
            try {
                notifyDataSetChanged()
            } catch (e: Exception) {
                // Ignore if adapter is detached
            }
        }
    }
    
    inner class RecordingViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val nameText: TextView = itemView.findViewById(R.id.recordingName)
        private val dateText: TextView = itemView.findViewById(R.id.recordingDate)
        private val durationText: TextView = itemView.findViewById(R.id.recordingDuration)
        private val playPauseButton: ImageButton = itemView.findViewById(R.id.playPauseButton)
        private val progressBar: SeekBar = itemView.findViewById(R.id.progressBar)
        private val progressText: TextView = itemView.findViewById(R.id.progressText)
        private val renameButton: ImageButton = itemView.findViewById(R.id.renameButton)
        private val deleteButton: ImageButton = itemView.findViewById(R.id.deleteButton)
        
        var recordingId: Long = -1
        
        fun bind(recording: Recording) {
            recordingId = recording.id
            nameText.text = recording.name
            dateText.text = TimeUtils.formatDateTime(recording.dateAdded)
            durationText.text = recording.getFormattedDuration()
            
            // Update play/pause button based on playback state
            val isThisPlaying = currentlyPlayingId == recording.id && 
                                mediaPlayer?.isPlaying == true
            
            playPauseButton.setImageResource(
                if (isThisPlaying) android.R.drawable.ic_media_pause 
                else android.R.drawable.ic_media_play
            )
            
            // Set up progress bar
            if (currentlyPlayingId == recording.id && mediaPlayer != null) {
                progressBar.max = recording.duration.toInt()
                progressBar.progress = currentPosition
                progressText.text = "${TimeUtils.formatDuration(currentPosition.toLong())} / ${recording.getFormattedDuration()}"
            } else {
                progressBar.progress = 0
                progressText.text = "00:00 / ${recording.getFormattedDuration()}"
            }
            
            // Play/Pause button click
            playPauseButton.setOnClickListener {
                if (currentlyPlayingId == recording.id) {
                    togglePlayPause()
                } else {
                    playRecording(recording)
                }
            }
            
            // SeekBar change listener
            progressBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                    if (fromUser && currentlyPlayingId == recording.id) {
                        mediaPlayer?.seekTo(progress)
                        currentPosition = progress
                    }
                }
                
                override fun onStartTrackingTouch(seekBar: SeekBar?) {}
                override fun onStopTrackingTouch(seekBar: SeekBar?) {}
            })
            
            // Rename button
            renameButton.setOnClickListener {
                onRenameClick(recording)
            }
            
            // Delete button
            deleteButton.setOnClickListener {
                onDeleteClick(recording)
            }
            
            // Long press on name to rename
            nameText.setOnLongClickListener {
                onRenameClick(recording)
                true
            }
        }
        
        private fun playRecording(recording: Recording) {
            // Stop any currently playing audio
            stopPlayback()
            
            try {
                // Create new MediaPlayer instance
                mediaPlayer = MediaPlayer()
                
                // Try multiple approaches to set data source
                var dataSourceSet = false
                var lastError = ""
                
                // Approach 1: Try file path
                if (recording.filePath.isNotEmpty()) {
                    try {
                        mediaPlayer?.setDataSource(recording.filePath)
                        dataSourceSet = true
                    } catch (e: Exception) {
                        lastError = "File path failed: ${e.message}"
                    }
                }
                
                // Approach 2: Try URI if file path didn't work
                if (!dataSourceSet) {
                    try {
                        mediaPlayer?.setDataSource(itemView.context, recording.uri)
                        dataSourceSet = true
                        lastError = ""
                    } catch (e: Exception) {
                        lastError = "URI failed: ${e.message}"
                    }
                }
                
                // If we couldn't set data source, show error and stop
                if (!dataSourceSet || mediaPlayer == null) {
                    showPlaybackError("Unable to access recording: $lastError")
                    stopPlayback()
                    return
                }
                
                // Use prepareAsync() for better performance and error handling
                mediaPlayer?.setOnPreparedListener { mp ->
                    try {
                        mp.start()
                        currentlyPlayingId = recording.id
                        currentPosition = 0
                        updateProgress(recording)
                        notifyDataSetChanged()
                    } catch (e: Exception) {
                        showPlaybackError("Playback failed to start")
                        stopPlayback()
                    }
                }
                
                mediaPlayer?.setOnCompletionListener {
                    stopPlayback()
                }
                
                mediaPlayer?.setOnErrorListener { _, what, extra ->
                    showPlaybackError("Playback error: code=$what, extra=$extra")
                    stopPlayback()
                    true
                }
                
                // Prepare asynchronously - this might fail, so we handle errors
                try {
                    mediaPlayer?.prepareAsync()
                } catch (e: Exception) {
                    showPlaybackError("Failed to prepare recording: ${e.message}")
                    stopPlayback()
                }
                
            } catch (e: Exception) {
                showPlaybackError("Failed to play recording: ${e.message}")
                stopPlayback()
            }
        }
        
        private fun showPlaybackError(message: String) {
            try {
                itemView.context.let { ctx ->
                    Toast.makeText(ctx, message, Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                // Ignore toast errors
            }
        }
        
        private fun togglePlayPause() {
            try {
                mediaPlayer?.let { player ->
                    try {
                        if (player.isPlaying) {
                            player.pause()
                            currentPosition = player.currentPosition
                        } else {
                            player.start()
                        }
                        notifyDataSetChanged()
                    } catch (e: Exception) {
                        showPlaybackError("Playback error")
                        stopPlayback()
                    }
                }
            } catch (e: Exception) {
                stopPlayback()
            }
        }
        
        private fun updateProgress(recording: Recording) {
            val handler = android.os.Handler(android.os.Looper.getMainLooper())
            val updateRunnable = object : Runnable {
                override fun run() {
                    try {
                        if (mediaPlayer != null && currentlyPlayingId == recording.id) {
                            try {
                                currentPosition = mediaPlayer!!.currentPosition
                                progressBar.progress = currentPosition
                                progressText.text = 
                                    "${TimeUtils.formatDuration(currentPosition.toLong())} / ${recording.getFormattedDuration()}"
                                
                                if (mediaPlayer!!.isPlaying) {
                                    handler.postDelayed(this, 100)
                                }
                            } catch (e: Exception) {
                                // MediaPlayer might have been released
                                stopPlayback()
                            }
                        }
                    } catch (e: Exception) {
                        // Catch any other errors
                        stopPlayback()
                    }
                }
            }
            try {
                handler.post(updateRunnable)
            } catch (e: Exception) {
                // Handler might not be valid
                stopPlayback()
            }
        }
    }
    
    class RecordingDiffCallback : DiffUtil.ItemCallback<Recording>() {
        override fun areItemsTheSame(oldItem: Recording, newItem: Recording): Boolean {
            return oldItem.id == newItem.id
        }
        
        override fun areContentsTheSame(oldItem: Recording, newItem: Recording): Boolean {
            return oldItem == newItem
        }
    }
}
