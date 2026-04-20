# Contributing to Audio Recorder

Thank you for your interest in contributing to this project!

## How to Contribute

### Reporting Bugs
1. Check if the bug has already been reported
2. Use the issue templates when available
3. Include:
   - Android version and device model
   - Steps to reproduce the bug
   - Expected vs actual behavior
   - Logcat output if relevant

### Suggesting Features
1. Open a discussion first to gauge interest
2. Describe the feature and its use case
3. Explain why it would benefit the project
4. Consider backward compatibility

### Pull Requests

#### Before Starting
- Comment on the issue to avoid duplicate work
- Fork the repository
- Create a new branch: `feature/your-feature-name`

#### Development Setup
```bash
# Clone your fork
git clone https://github.com/your-username/AudioRecorder.git

# Add upstream remote
git remote add upstream https://github.com/RoanoakLabs/AudioRecorder.git

# Create a feature branch
git checkout -b feature/your-feature-name

# Make your changes
# ... edit code ...

# Run tests (if any)
./gradlew test

# Build the project
./gradlew assembleDebug

# Commit your changes
git add .
git commit -m "Add your feature or fix"
```

#### Code Style
- Follow Kotlin coding conventions
- Use meaningful variable names
- Add comments for non-obvious logic
- Keep functions small and focused
- Use Material Design guidelines

#### Pull Request Guidelines
1. **Title**: Clear and descriptive
2. **Description**: Explain what and why
3. **Screenshots**: For UI changes
4. **Testing**: Describe how you tested
5. **Checklist**:
   - [ ] Code follows the style guide
   - [ ] Tests pass
   - [ ] New features are documented
   - [ ] No hardcoded values or secrets

#### What Makes a Good PR?
- ✅ Addresses a specific issue
- ✅ Does one thing well
- ✅ Includes tests (if applicable)
- ✅ Updates documentation
- ✅ Has no unrelated changes
- ✅ Builds successfully

### Code Review Process
1. Maintainers review PRs
2. May request changes
3. Address feedback in new commits
4. Once approved, maintainers merge
5. Your contribution is credited!

## Development Guidelines

### Architecture
- Follow MVVM pattern
- Use Repository pattern for data access
- Keep business logic in ViewModel/Repository
- UI logic in Activities/Fragments
- Use ViewBinding for type-safe views

### Testing
- Test recording functionality manually
- Test on different Android versions
- Test with various audio formats
- Test permission handling
- Test error scenarios

### Performance
- Minimize allocations in hot paths
- Use Coroutines for async operations
- Profile before optimizing
- Consider battery impact

### Accessibility
- Use content descriptions for images
- Ensure sufficient color contrast
- Support screen readers
- Test with TalkBack

## Project Structure

```
AudioRecorder/
├── app/src/main/
│   ├── java/com/audioRecorder/
│   │   ├── adapter/      # RecyclerView adapters
│   │   ├── model/        # Data models
│   │   ├── repository/   # Data access layer
│   │   ├── service/     # Android services
│   │   ├── ui/         # Activities, Fragments, Views
│   │   ├── util/       # Utilities
│   │   └── viewmodel/   # ViewModels
│   └── res/
│       ├── layout/      # XML layouts
│       ├── drawable/    # Graphics
│       └── values/      # Resources
├── build.gradle         # Root build file
└── app/build.gradle     # App build file
```

## Resources

### Android Development
- [Android Developers](https://developer.android.com/)
- [Kotlin Docs](https://kotlinlang.org/docs/home.html)
- [Material Design](https://material.io/)

### This Project
- [README.md](README.md) - Project overview
- [SECURITY.md](SECURITY.md) - Security practices
- [QUICK_START.md](QUICK_START.md) - Getting started

## Community

- Be respectful and inclusive
- Help others learn
- Share knowledge
- Follow the code of conduct

## License

By contributing, you agree that your contributions will be licensed under the MIT License.

## Questions?

Feel free to:
- Open an issue for questions
- Start a discussion
- Contact maintainers

Thank you for making this project better! 🙏

---

**Happy Contributing! 🎉**
