package com.audioRecorder.repository

import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import com.audioRecorder.model.Recording
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/**
 * Repository for managing audio recordings using MediaStore API
 */
class RecordingRepository(private val context: Context) {
    
    companion object {
        private const val AUDIO_MIME_TYPE = "audio/mp4"
        private const val RECORDINGS_FOLDER = "Recordings"
        
        /**
         * Constructs the full path to the Recordings directory
         */
        fun getRecordingsDirectoryPath(): String {
            return Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MUSIC).absolutePath +
                   File.separator + RECORDINGS_FOLDER + File.separator
        }
    }
    
    /**
     * Retrieves all audio recordings from the Recordings directory
     */
    suspend fun getRecordings(): List<Recording> = withContext(Dispatchers.IO) {
        val recordings = mutableListOf<Recording>()
        
        val collection = MediaStore.Audio.Media.getContentUri(MediaStore.VOLUME_EXTERNAL)
        
        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.DISPLAY_NAME,
            MediaStore.Audio.Media.DURATION,
            MediaStore.Audio.Media.DATE_ADDED,
            MediaStore.Audio.Media.SIZE,
            MediaStore.Audio.Media.DATA // File path - critical for reliable playback
        )
        
        // Query for files in the Recordings directory
        val selection = "${MediaStore.Audio.Media.RELATIVE_PATH} LIKE ? AND " +
                       "${MediaStore.Audio.Media.MIME_TYPE} = ?"
        val selectionArgs = arrayOf("%$RECORDINGS_FOLDER%", "audio/mp4")
        val sortOrder = "${MediaStore.Audio.Media.DATE_ADDED} DESC"
        
        context.contentResolver.query(
            collection,
            projection,
            selection,
            selectionArgs,
            sortOrder
        )?.use { cursor ->
            val idColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
            val nameColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DISPLAY_NAME)
            val durationColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
            val dateAddedColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DATE_ADDED)
            val sizeColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.SIZE)
            val dataColumn = cursor.getColumnIndex(MediaStore.Audio.Media.DATA)
            
            while (cursor.moveToNext()) {
                val id = cursor.getLong(idColumn)
                val name = cursor.getString(nameColumn)
                val duration = cursor.getLong(durationColumn)
                val dateAdded = cursor.getLong(dateAddedColumn) * 1000 // Convert to milliseconds
                val size = cursor.getLong(sizeColumn)
                
                // Get file path from MediaStore or construct it ourselves
                var filePath = ""
                if (dataColumn >= 0) {
                    filePath = cursor.getString(dataColumn) ?: ""
                }
                
                // If file path is empty or doesn't exist, construct it ourselves
                if (filePath.isEmpty() || !File(filePath).exists()) {
                    filePath = getRecordingsDirectoryPath() + name
                }
                
                val contentUri = ContentUris.withAppendedId(collection, id)
                
                // Remove .m4a extension from display name if present
                val displayName = if (name.endsWith(".m4a")) {
                    name.removeSuffix(".m4a")
                } else {
                    name
                }
                
                recordings.add(
                    Recording(
                        id = id,
                        name = displayName,
                        uri = contentUri,
                        filePath = filePath,
                        duration = duration,
                        dateAdded = dateAdded,
                        size = size
                    )
                )
            }
        }
        
        recordings
    }
    
    /**
     * Finds a recording by its file path
     */
    suspend fun getRecordingByFilePath(filePath: String): Recording? = withContext(Dispatchers.IO) {
        val recordings = getRecordings()
        recordings.find { it.filePath == filePath }
    }
    
    /**
     * Creates a new recording entry in MediaStore and returns the URI
     */
    suspend fun createRecordingUri(fileName: String): Uri? = withContext(Dispatchers.IO) {
        val contentValues = ContentValues().apply {
            put(MediaStore.Audio.Media.DISPLAY_NAME, fileName)
            put(MediaStore.Audio.Media.MIME_TYPE, AUDIO_MIME_TYPE)
            put(MediaStore.Audio.Media.RELATIVE_PATH, "${Environment.DIRECTORY_MUSIC}/$RECORDINGS_FOLDER")
        }
        
        val collection = MediaStore.Audio.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
        context.contentResolver.insert(collection, contentValues)
    }
    
    /**
     * Updates the display name of a recording
     */
    suspend fun renameRecording(recording: Recording, newName: String): Boolean = 
        withContext(Dispatchers.IO) {
            try {
                val contentValues = ContentValues().apply {
                    put(MediaStore.Audio.Media.DISPLAY_NAME, "$newName.m4a")
                }
                
                val updated = context.contentResolver.update(
                    recording.uri,
                    contentValues,
                    null,
                    null
                )
                
                updated > 0
            } catch (e: Exception) {
                e.printStackTrace()
                false
            }
        }
    
    /**
     * Deletes a recording from MediaStore
     */
    suspend fun deleteRecording(recording: Recording): Boolean = withContext(Dispatchers.IO) {
        try {
            val deleted = context.contentResolver.delete(recording.uri, null, null)
            deleted > 0
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
    
    /**
     * Checks if a recording name already exists
     */
    suspend fun nameExists(name: String, excludeId: Long? = null): Boolean = 
        withContext(Dispatchers.IO) {
            val recordings = getRecordings()
            recordings.any { 
                it.name.equals(name, ignoreCase = true) && it.id != excludeId 
            }
        }
    
    /**
     * Gets the duration of a recording from its URI
     */
    suspend fun getRecordingDuration(uri: Uri): Long = withContext(Dispatchers.IO) {
        try {
            val retriever = MediaMetadataRetriever()
            retriever.setDataSource(context, uri)
            val duration = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
            retriever.release()
            duration?.toLongOrNull() ?: 0L
        } catch (e: Exception) {
            e.printStackTrace()
            0L
        }
    }
}
