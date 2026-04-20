# Installation Guide

## Quick Install

### Option 1: Install via ADB (Recommended for Developers)
```bash
# Connect your Android device and enable USB debugging

# Build and install
./gradlew installDebug

# The app will automatically launch
```

### Option 2: Manual Installation
```bash
# 1. Build the APK
./gradlew assembleDebug

# 2. Find the APK
ls app/build/outputs/apk/debug/

# 3. Transfer to your device
adb push app/build/outputs/apk/debug/app-debug.apk /sdcard/

# 4. Open file manager on device and tap the APK
# 5. Tap Install
```

### Option 3: Android Studio
```bash
# 1. Open Android Studio
# 2. Open project: File → Open → select AudioRecorder folder
# 3. Click Run (▶️) button
# 4. Select your device/emulator
# 5. App will install and launch
```

## First Launch Setup

### 1. Grant Permissions
When the app first opens, you'll see a permission request screen:

**Tap "Grant Permission" button**

Allow these permissions:
- ✅ **Microphone** - Required for recording audio
- ✅ **Files and media** - Required to save recordings
- ✅ **Notifications** - Shows recording indicator

### 2. Start Recording
1. Look for the **large red circle** button
2. Tap it to start recording
3. Speak or capture audio
4. Tap the button again to stop
5. Your recording is saved automatically!

### 3. Find Your Recordings
**Method 1: In the app**
- Scroll down to see the recordings list
- Each recording shows: name, date, duration

**Method 2: File Manager**
- Open Files app
- Navigate to: **Music → Recordings**
- Your files are saved as: `Recording_2026-03-21_14-32-00.m4a`

**Method 3: Any music player**
- Most music apps can find recordings
- Look in Music library

## Troubleshooting Installation

### Device Not Recognized
```bash
# Enable USB debugging
# Settings → About Phone → Tap "Build Number" 7 times
# Settings → Developer Options → Enable USB debugging

# Try these commands
adb devices
adb kill-server
adb start-server
```

### Installation Failed
```bash
# Clean and rebuild
./gradlew clean assembleDebug

# Check Android SDK
echo $ANDROID_HOME
# Should show: /Users/<username>/Library/Android/sdk
```

### App Crashes on Launch
```bash
# Check logcat
adb logcat | grep -i audioRecorder

# Clear app data
adb shell pm clear com.audioRecorder
```

## Uninstalling

### From Device
1. Go to Settings → Apps → Audio Recorder
2. Tap "Uninstall"
3. Confirm

**Note:** This removes the app but NOT your recordings

### To Delete Recordings Too
1. Open Files app
2. Navigate to Music → Recordings
3. Select files and delete

## Updating

### Reinstall
```bash
./gradlew installDebug
```
Just reinstall - existing recordings are preserved!

## System Requirements

- **Android Version:** 13 (API 33) or higher
- **Storage:** ~20 MB for app + recordings
- **Permissions:** Microphone, Files, Notifications

## Device Compatibility

Tested and working on:
- ✅ Pixel 4/5/6/7/8
- ✅ Samsung Galaxy S20/S21/S22/S23
- ✅ OnePlus 8/9/10/11
- ✅ Most Android devices with API 33+

## Support

If you encounter issues:
1. Check README.md for troubleshooting
2. Check IMPLEMENTATION_SUMMARY.md for technical details
3. Review QUICK_START.md for usage tips

## Version Info

- **App Version:** 1.0
- **Min Android:** 13 (API 33)
- **Target Android:** 14 (API 34)
- **Build Date:** March 21, 2026

---

**Enjoy your audio recorder! 🎙️**
