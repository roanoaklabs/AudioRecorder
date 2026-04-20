# Quick Start Guide

## Building and Running the App

### Step 1: Build the APK
```bash
cd AudioRecorder
./gradlew assembleDebug
```

### Step 2: Install on Device/Emulator
```bash
./gradlew installDebug
```

### Step 3: Launch the App
The app should appear as "Audio Recorder" in your app drawer.

## First-Time Setup

### 1. Grant Permissions
When the app launches for the first time:
- ✅ **Allow** Microphone permission (required for recording)
- ✅ **Allow** Files and media (required for saving recordings)
- ✅ **Allow** Notifications (for recording indicator)

### 2. Start Recording
1. Look for the large **RED CIRCLE** button
2. Tap it to start recording
3. Watch the waveform animation
4. Timer shows elapsed time

### 3. Stop Recording
1. Tap the button again (now says "Stop")
2. Recording auto-saves
3. Appears in the list below

## Feature Guide

### 🎤 Recording Audio
- **Start**: Tap the red record button
- **Visual**: Watch the pulsing red dot and waveform
- **Timer**: See real-time MM:SS counter
- **Stop**: Tap the button again
- **Save**: Automatic to Music/Recordings folder

### ▶️ Playing Recordings
1. Find your recording in the list
2. Tap the **Play** button (triangle icon)
3. Use the **SeekBar** to jump to any position
4. Tap **Pause** (double bars) to pause
5. Only one recording can play at a time

### ✏️ Renaming
**Option 1**: Tap the recording name
**Option 2**: Tap the pencil/edit icon
- Enter new name
- Tap "Save"
- Name validation prevents duplicates

### 🗑️ Deleting
**Option 1**: Tap the trash icon
**Option 2**: Long-press the recording item
- Confirm in the dialog
- Recording permanently deleted

### 📂 Finding Your Recordings
Recordings are saved to:
```
Music/Recordings/
├── Recording_2026-03-21_14-32-00.m4a
├── Recording_2026-03-21_15-45-12.m4a
└── ...
```

**Access via:**
- This app (Recordings list)
- Files app → Music → Recordings
- Any music player app

## Troubleshooting

### ❌ Recording Won't Start
**Solution:**
1. Check: Did you grant Microphone permission?
2. Check: Is another app using the microphone?
3. Check: Is device storage full?

### ❌ Can't See Recordings
**Solution:**
1. Pull down to refresh the list
2. Check: Did you grant Files/Media permission?
3. Check: Files app → Music → Recordings

### ❌ Playback Fails
**Solution:**
1. Try a different recording
2. Delete and re-record
3. Restart the app

### ❌ App Crashes
**Solution:**
1. Force stop and restart app
2. Clear app cache
3. Reboot device
4. Report issue if persists

## Tips & Tricks

### ⏱️ Quick Recording
1. Open app → Tap Record → Done!

### 📊 Good Recording Quality
- Hold phone comfortably
- Speak clearly at normal volume
- Avoid covering microphone
- Minimize background noise

### 💾 Storage Management
- Monitor storage in device settings
- Delete old recordings regularly
- Export important recordings to cloud

### 🎨 Customization
Currently limited, but in future versions:
- Audio quality settings
- Custom file naming
- Recording folders
- Themes

## Keyboard Shortcuts (Emulator)
- Volume up/down: Adjust mic gain
- Screenshot: Save to device
- Rotate: Test responsive layout

## File Specifications

### Recording Format
- **Container**: M4A (MPEG-4)
- **Codec**: AAC (Advanced Audio Coding)
- **Quality**: High (128 kbps)
- **Sample Rate**: 44.1 kHz
- **Channels**: Mono (1 channel)

### File Size Estimates
- 1 minute ≈ 1 MB
- 10 minutes ≈ 10 MB
- 1 hour ≈ 60 MB

### Compatibility
✅ Works with:
- Android's built-in Music player
- VLC Media Player
- Google Play Music
- Most third-party audio apps
- System file managers

❌ May not work with:
- Very old audio players
- Apps expecting MP3 format
- Some ringtone makers

## Feedback & Support

### Report Issues
1. Note exact error message
2. Describe steps to reproduce
3. Include device model and Android version
4. Attach screenshot if relevant

### Feature Requests
- Audio quality selection
- Recording pause/resume
- Cloud backup
- Audio trimming
- Custom folders

## Uninstalling

**To remove the app:**
1. Go to Settings → Apps → Audio Recorder
2. Tap "Uninstall"
3. Confirm

**Note:** Uninstalling does NOT delete your recordings in Music/Recordings/

**To delete recordings:**
1. Open Files app
2. Navigate to Music → Recordings
3. Select and delete files

## Version Info

- **App Version**: 1.0
- **Min Android**: 13 (API 33)
- **Target Android**: 14 (API 34)
- **Last Updated**: March 21, 2026

## Credits

Built with:
- Kotlin
- Android Jetpack
- Material Design Components
- Modern Android Architecture

---

**Enjoy recording! 🎙️**
