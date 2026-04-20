#!/bin/bash

# ============================================================
#  Git Push Script for Audio Recorder Repository
# ============================================================
# 
#  This script will:
#  1. Add all files to git
#  2. Commit with a descriptive message
#  3. Push to remote repository
#
#  Usage: ./PUSH_TO_GIT.sh
#
# ============================================================

echo "=========================================="
echo "Git Push - Audio Recorder"
echo "=========================================="
echo ""

# Check if remote exists
if ! git remote -v | grep -q "origin"; then
    echo "❌ No remote 'origin' found!"
    echo ""
    echo "Please set up your remote repository first:"
    echo "1. Create a new repository on GitHub/GitLab"
    echo "2. Copy the repository URL"
    echo "3. Run: git remote add origin <YOUR_REPO_URL>"
    echo ""
    exit 1
fi

echo "✅ Remote repository found"
echo ""

# Add all files
echo "📦 Adding all files to git..."
git add .
echo ""

# Show what will be committed
echo "📋 Files to be committed:"
git status --short
echo ""

# Commit
echo "💾 Creating commit..."
git commit -m "Initial commit: Complete Android audio recorder with MVVM architecture

Features:
- MediaRecorder with AAC encoding
- Real-time waveform visualization
- Foreground service for background recording
- MediaStore integration
- Android 13+ permissions
- Material Design UI
- RecyclerView with inline playback
- Rename/Delete functionality

Architecture:
- MVVM with ViewModel
- StateFlow for state management
- Repository pattern
- ViewBinding
- Kotlin Coroutines

Documentation:
- README with complete project guide
- Implementation summary
- Quick start guide
- Security practices
- Contributing guidelines
- MIT License"
echo ""

# Push
echo "🚀 Pushing to remote repository..."
git push -u origin main
echo ""

echo "=========================================="
echo "✅ Successfully pushed to repository!"
echo "=========================================="
echo ""
echo "Next steps:"
echo "1. Verify repository on GitHub/GitLab"
echo "2. Enable features (issues, wiki, etc.)"
echo "3. Add collaborators if needed"
echo "4. Create a release (optional)"
echo ""

