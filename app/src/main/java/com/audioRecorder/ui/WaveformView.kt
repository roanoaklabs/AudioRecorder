package com.audioRecorder.ui

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.util.AttributeSet
import android.view.View
import com.audioRecorder.R
import kotlin.math.abs

/**
 * Custom view for displaying real-time audio waveform visualization
 */
class WaveformView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {
    
    private val waveformPaint = Paint().apply {
        color = context.getColor(R.color.waveform_color)
        strokeWidth = 4f
        style = Paint.Style.STROKE
        isAntiAlias = true
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    
    private val gridPaint = Paint().apply {
        color = context.getColor(R.color.text_secondary)
        strokeWidth = 1f
        style = Paint.Style.STROKE
        alpha = 50
    }
    
    private val path = Path()
    private val amplitudeHistory = mutableListOf<Float>()
    private val maxHistorySize = 100
    
    private var isRecording = false
    
    /**
     * Updates the view with new amplitude data
     */
    fun updateAmplitude(amplitude: Int) {
        if (!isRecording) return
        
        // Normalize amplitude to 0-1 range (amplitude typically ranges 0-32767)
        val normalizedAmplitude = (amplitude / 32767f).coerceIn(0f, 1f)
        
        amplitudeHistory.add(normalizedAmplitude)
        if (amplitudeHistory.size > maxHistorySize) {
            amplitudeHistory.removeAt(0)
        }
        
        invalidate()
    }
    
    /**
     * Sets whether the view is in recording mode
     */
    fun setRecording(recording: Boolean) {
        isRecording = recording
        if (!recording) {
            amplitudeHistory.clear()
        }
        invalidate()
    }
    
    /**
     * Resets the waveform view
     */
    fun reset() {
        amplitudeHistory.clear()
        invalidate()
    }
    
    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        
        val centerY = height / 2f
        val maxAmplitude = height / 3f
        
        // Draw center line
        canvas.drawLine(0f, centerY, width.toFloat(), centerY, gridPaint)
        
        if (!isRecording || amplitudeHistory.isEmpty()) {
            // Draw flat line when not recording
            canvas.drawLine(0f, centerY, width.toFloat(), centerY, waveformPaint)
            return
        }
        
        // Build waveform path
        path.reset()
        val pointSpacing = width.toFloat() / maxHistorySize
        
        for (i in amplitudeHistory.indices) {
            val x = i * pointSpacing
            val amplitude = amplitudeHistory[i] * maxAmplitude
            
            // Mirror wave around center line
            val topY = centerY - amplitude
            val bottomY = centerY + amplitude
            
            if (i == 0) {
                path.moveTo(x, centerY)
                path.lineTo(x, topY)
            } else {
                path.lineTo(x, topY)
            }
        }
        
        // Complete the path by mirroring back
        for (i in amplitudeHistory.indices.reversed()) {
            val x = i * pointSpacing
            val amplitude = amplitudeHistory[i] * maxAmplitude
            val bottomY = centerY + amplitude
            path.lineTo(x, bottomY)
        }
        
        path.close()
        
        // Draw filled waveform
        val fillPaint = Paint(waveformPaint).apply {
            style = Paint.Style.FILL
            alpha = 100
        }
        canvas.drawPath(path, fillPaint)
        
        // Draw outline
        canvas.drawPath(path, waveformPaint)
    }
}
