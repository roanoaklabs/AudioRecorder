package com.audioRecorder.adapter

import android.media.MediaPlayer
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ProgressBar
import android.widget.SeekBar
import android.widget.TextView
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
        mediaPlayer?.apply {
            if (isPlaying) {
                stop()
            }
            release()
        }
        mediaPlayer = null
        currentlyPlayingId = null
        currentPosition = 0
        notifyDataSetChanged()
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
                mediaPlayer = MediaPlayer().apply {
                    setDataSource(itemView.context, recording.uri)
                    prepare()
                    start()
                    
                    setOnCompletionListener {
                        stopPlayback()
                    }
                }
                
                currentlyPlayingId = recording.id
                currentPosition = 0
                
                // Start progress updates
                updateProgress(recording)
                
                notifyDataSetChanged()
                
            } catch (e: Exception) {
                e.printStackTrace()
                stopPlayback()
            }
        }
        
        private fun togglePlayPause() {
            mediaPlayer?.let { player ->
                if (player.isPlaying) {
                    player.pause()
                    currentPosition = player.currentPosition
                } else {
                    player.start()
                }
                notifyDataSetChanged()
            }
        }
        
        private fun updateProgress(recording: Recording) {
            val handler = android.os.Handler(android.os.Looper.getMainLooper())
            val updateRunnable = object : Runnable {
                override fun run() {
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
                            stopPlayback()
                        }
                    }
                }
            }
            handler.post(updateRunnable)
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
