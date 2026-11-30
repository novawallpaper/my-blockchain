# TAZVIRA AI — Android Assistant

This repository is being repurposed from an educational blockchain experiment into a native Android voice-assistant project.

## Current prototype
- Native Android app using Kotlin and Jetpack Compose
- Dark TAZVIRA AI home screen
- Microphone permission flow
- Hindi speech recognition through Android's installed speech-recognition service
- Spoken placeholder response using Android TextToSpeech

## Not implemented yet
- Always-on "Hey TAZVIRA" wake-word detection
- Speaker verification (recognizing only the owner's voice)
- Connected AI model / internet answer engine
- Phone actions, calls, messages, alarms, and reminders
- Background microphone service and battery-conscious operation

The current prototype listens only after the user taps the microphone button. This is intentional; always-on listening needs a separately designed foreground service, visible notification, explicit consent, and careful battery/privacy testing.

## Build
Open this repository in Android Studio, allow Gradle sync, then run the app on an Android device with microphone permission enabled.

A compatible Android SDK and Gradle environment are required. This repository does not yet contain a Gradle wrapper or a built APK.
