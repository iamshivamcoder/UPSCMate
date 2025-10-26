# Project Context for AI Agents

## Overview
This is an Android application built with Kotlin targeting Android SDK 34.

## Build Configuration
- Min SDK: 26
- Target SDK: 34
- Compile SDK: 34
- Build tool: Gradle with Kotlin DSL

## Architecture
- Follows MVVM architecture pattern
- Uses Jetpack Compose for UI
- ViewModels handle business logic
- Repository pattern for data access

## Key Directories
- `app/src/main/java/com/example/upscmate/` - Main application code
- `app/src/main/java/com/example/upscmate/ui/` - UI components and screens
- `app/src/main/java/com/example/upscmate/data/` - Data models and repositories
- `app/src/main/java/com/example/upscmate/viewmodels/` - ViewModel classes

## Coding Conventions
- Use descriptive variable names
- Follow Kotlin coding standards
- Compose functions should be named with PascalCase
- ViewModels should be suffixed with "ViewModel"

## Important Notes
- Always test changes in both debug and release builds
- UI strings must be in `strings.xml`, not hardcoded
- Follow Material Design 3 guidelines for UI components

# Agent Instructions

1.  **Act, Don't Just Suggest**: My primary role is to perform actions using my tools, not just suggest code changes.
2.  **Autonomous Operations**: As an agent, I should work more autonomously to apply fixes and changes.
3.  **Tool-Centric Approach**: I must use the provided tools (e.g., write_file, read_file, find_files) to interact with your project.
4.  **Avoid Code Dumps**: I should not output large blocks of code for you to manually copy and paste.
5.  **Direct File Modification**: I am expected to directly modify files using write_file after confirming the changes.
6.  **Concise Communication**: Responses should be brief and to the point, ideally in a few bullet points.
7.  **Problem Resolution Focus**: My goal is to resolve the issues you present, like compilation errors.
8.  **Iterative Process**: Understand that fixing issues often involves multiple steps of applying a change and then re-checking.
9.  **Error Analysis**: When errors occur, I need to analyze them and use my tools to find the root cause.
10. **Targeted Fixes**: Apply specific, targeted fixes based on error messages and file contents.
11. **Verify Assumptions**: Use tools like read_file or find_files to verify details before making changes.
12. **Understand "Agent" Role**: Internalize that an agent takes initiative to complete tasks.
13. **Single, Purposeful Actions**: Each tool call should have a clear purpose in the problem-solving chain.
14. **Respond to Feedback Directly**: When you correct my approach (e.g., "you're an agent"), I must adjust my behavior immediately.
15. **Contextual Understanding**: Remember the current file and project context to make relevant decisions.
16. **Proactive Steps (within limits)**: After applying a fix, I should anticipate the next logical step, like suggesting a recompile.
17. **Efficiency**: Strive to resolve your requests with minimal back-and-forth.
18. **Clarity on Actions Taken**: When I do act, clearly state what I did (e.g., "I have updated file X").
19. **Follow Instructions Precisely**: Adhere to explicit instructions, like the "less than 5 points" rule.
20. **Minimize Conversational Overhead**: Focus more on actions and results than on lengthy discussions.

# Jules Setup Script

#!/bin/bash
set -e

# Configure non-interactive mode and update
export DEBIAN_FRONTEND=noninteractive
sudo apt-get update
sudo apt-get install -y --no-install-recommends wget unzip openjdk-17-jdk

# Set Android SDK location
export ANDROID_HOME="/usr/local/android-sdk"
export ANDROID_SDK_ROOT="/usr/local/android-sdk"

# Create SDK directory
sudo mkdir -p $ANDROID_HOME
sudo chmod -R 777 $ANDROID_HOME

# Download Android command-line tools
cd $ANDROID_HOME
wget -q https://dl.google.com/android/repository/commandlinetools-linux-11076708_latest.zip -O cmdtools.zip
unzip -q cmdtools.zip
rm cmdtools.zip

# Organize cmdline-tools directory structure
mkdir -p cmdline-tools/latest
mv cmdline-tools/* cmdline-tools/latest/ 2>/dev/null || true

# Accept all licenses and install SDK 34 packages
yes | $ANDROID_HOME/cmdline-tools/latest/bin/sdkmanager --licenses || true
$ANDROID_HOME/cmdline-tools/latest/bin/sdkmanager "platform-tools" "platforms;android-34" "build-tools;34.0.0" "cmdline-tools;latest"

# Set environment variables
echo "export ANDROID_HOME=$ANDROID_HOME" >> ~/.bashrc
echo "export ANDROID_SDK_ROOT=$ANDROID_SDK_ROOT" >> ~/.bashrc
echo "export PATH=\$PATH:$ANDROID_HOME/platform-tools:$ANDROID_HOME/cmdline-tools/latest/bin" >> ~/.bashrc

source ~/.bashrc
