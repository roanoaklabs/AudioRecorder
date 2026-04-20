# Audio Recorder - Android Application

A complete Android audio recorder application built with Kotlin and modern Android development best practices.

## Features

### Core Recording Functionality
- **Audio Recording**: Record audio using device microphone via `MediaRecorder`
- **M4A Format**: Save recordings in M4A format with AAC encoding
- **Public Storage**: Save to standard Recordings directory accessible from file managers
- **Auto-generated Filenames**: Timestamp-based naming (e.g., `Recording_2026-03-21_14-32-00.m4a`)
- **Foreground Service**: Recording continues when app is backgrounded with persistent notification
- **Android 13+ Support**: Proper handling of `RECORD_AUDIO`, `READ_MEDIA_AUDIO`, and `POST_NOTIFICATIONS` permissions

### User Interface
- **Single Main Screen**: Clean, intuitive interface with all controls on one screen
- **Record/Stop Button**: Large, prominent button that toggles recording state
- **Recording Indicator**: Animated pulsing red dot shows when recording is active
- **Live Timer**: Real-time elapsed time display in MM:SS format
- **Waveform Visualizer**: Real-time audio waveform visualization using custom Canvas view
- **Material Design**: Modern UI with Material Components and smooth animations

### Recordings Management
- **Recordings List**: Scrollable RecyclerView showing all saved recordings
- **Recording Details**: Each item displays filename, date/time, and duration
- **Inline Playback**: Play recordings directly from the list with:
  - Play/Pause button
  - Seekable progress bar
  - Elapsed/Total time display
- **Rename Recordings**: Tap filename or rename icon to change recording name
- **Delete Recordings**: Long-press or delete button with confirmation dialog
- **Auto-refresh**: List updates automatically after new recordings

### Architecture
- **MVVM Pattern**: ViewModel manages UI state with LiveData/StateFlow
- **Repository Pattern**: Abstracts MediaStore queries for clean data access
- **ViewBinding**: Type-safe view references with ViewBinding
- **Kotlin Coroutines**: All I/O operations run on background threads
- **Foreground Service**: Audio recording service for background operation

### Error Handling
- **Permission Management**: Clear UI for permission requests with re-request option
- **Storage Error Handling**: Graceful handling of storage full scenarios
- **Playback Error Handling**: User-friendly messages for corrupted or inaccessible files with toast notifications
- **Recording Error Handling**: Proper cleanup and error reporting for recording failures
- **File Access Fallback**: Uses direct file path as fallback if MediaStore URI fails

## Project Structure

```
AudioRecorder/
├── app/
│   ├── src/main/
│   │   ├── java/com/audioRecorder/
│   │   │   ├── adapter/
│   │   │   │   └── RecordingAdapter.kt          # RecyclerView adapter for recordings
│   │   │   ├── model/
│   │   │   │   ├── Recording.kt                 # Data class for audio recordings
│   │   │   │   └── RecordingState.kt           # Sealed class for recording states
│   │   │   ├── repository/
│   │   │   │   └── RecordingRepository.kt      # MediaStore operations
│   │   │   ├── service/
│   │   │   │   └── RecordingService.kt          # Foreground service for recording
│   │   │   ├── ui/
│   │   │   │   ├── MainActivity.kt              # Main activity with UI logic
│   │   │   │   └── WaveformView.kt              # Custom waveform visualization
│   │   │   ├── util/
│   │   │   │   ├── PermissionUtils.kt           # Runtime permission handling
│   │   │   │   └── TimeUtils.kt                 # Date/time formatting utilities
│   │   │   └── viewmodel/
│   │   │       └── RecordingViewModel.kt        # ViewModel for state management
│   │   ├── res/
│   │   │   ├── layout/
│   │   │   │   ├── activity_main.xml            # Main activity layout
│   │   │   │   ├── dialog_rename.xml            # Rename dialog layout
│   │   │   │   └── item_recording.xml          # RecyclerView item layout
│   │   │   ├── drawable/
│   │   │   │   ├── ic_launcher_foreground.xml   # Launcher icon foreground
│   │   │   │   ├── record_button_background.xml # Record button background
│   │   │   │   └── recording_indicator.xml      # Recording indicator drawable
│   │   │   ├── values/
│   │   │   │   ├── colors.xml                   # Color resources
│   │   │   │   ├── strings.xml                  # String resources
│   │   │   │   └── themes.xml                   # Material theme
│   │   │   └── mipmap-*/                        # Launcher icons
│   │   └── AndroidManifest.xml                  # App manifest with permissions
│   └── build.gradle                             # App-level build config
├── build.gradle                                 # Root build config
├── settings.gradle                              # Project settings
├── gradle.properties                            # Gradle properties
└── README.md                                    # This file
```

## Technical Implementation Details

### MediaRecorder Configuration
- **Audio Source**: `MediaRecorder.AudioSource.MIC`
- **Output Format**: `MPEG_4`
- **Audio Encoder**: `AAC`
- **Bit Rate**: 128,000 bps
- **Sample Rate**: 44,100 Hz

### MediaStore Integration
- Uses ContentResolver for query operations
- Files stored in `Music/Recordings/` directory
- MIME type: `audio/mp4`
- Supports Android 13+ MediaStore API
- **MediaScanner Registration**: After recording, files are scanned into MediaStore using `MediaScannerConnection.scanFile()` to ensure proper system integration
- **Fallback File Path**: Recording data class includes direct file path for reliable playback access

### User Feedback & Notifications
- **Toast Messages**: User-friendly notifications for all operations:
  - "Recording saved" - when recording completes successfully
  - "Recording renamed" - after successful rename
  - "Recording deleted" - after successful deletion
  - Error messages for failures with helpful guidance
- **Auto-refresh**: Recording list automatically updates after recording stops

### Permission Flow
```
1. Check permissions on app start
2. If not granted, show permission request UI
3. Request permissions using ActivityResultContracts
4. Handle grant/deny with appropriate UI updates
5. Guide user to settings if permanently denied
```

### Waveform Visualization
- Samples amplitude from MediaRecorder every 100ms
- Normalizes amplitude (0-32767) to (0.0-1.0)
- Maintains rolling history of last 100 samples
- Draws mirrored waveform centered on canvas
- Updates smoothly with 10 FPS minimum

## Building the Project

### Prerequisites
- Android Studio Hedgehog (2023.1.1) or newer
- JDK 17 or newer
- Android SDK with API level 34
- Gradle 8.7 or newer (managed by wrapper)

### Build Commands
```bash
# Build debug APK
./gradlew assembleDebug

# Build release APK
./gradlew assembleRelease

# Clean build
./gradlew clean

# Run with more info
./gradlew assembleDebug --info
```

### Output Location
- Debug APK: `app/build/outputs/apk/debug/app-debug.apk`
- Release APK: `app/build/outputs/apk/release/app-release-unsigned.apk`

## Installation

1. **Build the APK**: Run `./gradlew assembleDebug`
2. **Install on Device**:
   - Connect Android device or emulator
   - Run `./gradlew installDebug`
   - Or manually transfer `app-debug.apk` to device

3. **Grant Permissions**: On first launch, grant:
   - Microphone permission (required)
   - Storage/Audio files permission (required for Android 13+)
   - Notification permission (for recording indicator)

## Usage

### Recording Audio
1. Tap the large Record button (red circle)
2. Speak or capture audio
3. Watch the real-time waveform visualization
4. Timer shows elapsed recording time
5. Tap Stop to finish recording
6. Recording saved automatically to Recordings folder

### Playing Recordings
1. Scroll down to recordings list
2. Tap Play button on any recording
3. Use progress bar to seek
4. Tap again to pause/resume

### Renaming Recordings
1. Tap on recording name OR rename icon
2. Enter new name in dialog
3. Tap Save to confirm

### Deleting Recordings
1. Tap delete icon OR long-press recording
2. Confirm deletion in dialog
3. Recording permanently removed

## Dependencies

### Core Android
- `androidx.core:core-ktx:1.12.0`
- `androidx.appcompat:appcompat:1.6.1`
- `com.google.android.material:material:1.11.0`
- `androidx.constraintlayout:constraintlayout:2.1.4`

### Lifecycle & ViewModel
- `androidx.lifecycle:lifecycle-viewmodel-ktx:2.7.0`
- `androidx.lifecycle:lifecycle-livedata-ktx:2.7.0`
- `androidx.lifecycle:lifecycle-runtime-ktx:2.7.0`

### Activity & Fragment
- `androidx.activity:activity-ktx:1.8.2`
- `androidx.fragment:fragment-ktx:1.6.2`

### Coroutines
- `org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3`
- `org.jetbrains.kotlinx:kotlinx-coroutines-core:1.7.3`

### RecyclerView
- `androidx.recyclerview:recyclerview:1.3.2`

## Configuration

### Target SDK
- **Min SDK**: 33 (Android 13)
- **Target SDK**: 34 (Android 14)
- **Compile SDK**: 34

### Build Variants
- Debug: Development build with debugging enabled
- Release: Production build (requires signing)

## Known Issues & Limitations

1. **Background Recording**: Recording stops if app is force-closed
2. **File Access**: Files accessible via MediaStore to other apps with proper permissions
3. **Waveform**: Visualizer uses amplitude sampling, not actual waveform
4. **No Audio Quality Settings**: Fixed at 128kbps AAC

## Recent Bug Fixes (v1.1)

### Fixed: Recordings Not Appearing in List
- **Issue**: Recordings saved to `Music/Recordings/` but not showing in app's recordings list
- **Root Cause**: Files were created on filesystem but not registered with MediaStore database
- **Fix**: Added `MediaScannerConnection.scanFile()` to scan files into MediaStore after recording stops
- **Result**: Recordings now appear immediately in the app and are accessible to other apps

### Fixed: Playback Crashing
- **Issue**: Tapping play on recordings caused app to crash
- **Root Cause**: MediaPlayer couldn't access files when using content URI
- **Fix**: 
  - Added file path field to Recording data class as fallback
  - MediaPlayer now tries file path first, then falls back to content URI
  - Added error listener with user-friendly toast message
- **Result**: Playback works reliably with error messages if file is inaccessible

### Fixed: List Not Auto-Refreshing
- **Issue**: Had to force-close and reopen app to see new recordings
- **Root Cause**: Recording list wasn't being refreshed after recording stopped
- **Fix**: Added automatic `viewModel.loadRecordings()` call when recording state changes to idle
- **Result**: List updates immediately after stopping recording

### Improved: User Feedback
- **Added Toast Messages**: Clear notifications for all operations:
  - "Recording saved" - success confirmation
  - "Recording renamed" - rename confirmation
  - "Recording deleted" - deletion confirmation
  - Error messages with helpful guidance
- **Better Error Handling**: Playback errors show "Failed to play recording. File may be corrupted." with suggestion to re-record

## Future Enhancements

- Audio quality selection (bitrate, format)
- Recording pause/resume
- Background download/upload
- Audio file trimming
- Recording metadata editing
- Cloud backup integration
- Audio visualization options

## Troubleshooting

### Recording Won't Start
- Check microphone permission
- Check storage permission
- Ensure device has available storage
- Check if another app is using microphone

### Files Not Showing
- Grant READ_MEDIA_AUDIO permission
- Check if files exist in Music/Recordings via file manager
- Try refreshing the app (swipe app away from recent apps and reopen)
- If files exist in file manager but not in app, try restarting the app
- Check that you're using Android 13+ (API 33+)

### Playback Fails
- File may be corrupted (toast message will appear)
- Check file size (should be > 0 bytes)
- Ensure file is in supported format (M4A/AAC)
- Try deleting and re-recording
- If playback repeatedly fails, the file may be corrupted - delete and record again

## License

This project is for educational purposes and can be freely modified and distributed.

## Author

Created as a demonstration of modern Android development practices with MVVM architecture, Kotlin, and Jetpack components.

## Version

- **Current Version**: 1.1
- **Last Updated**: March 21, 2026

### Changelog
- **v1.1** (2026-03-21): Bug fixes and user feedback improvements
  - Fixed MediaStore registration for proper file visibility
  - Fixed playback crashes with fallback mechanism
  - Added auto-refresh for recording list
  - Added toast notifications for user feedback
- **v1.0** (2026-03-21): Initial release
