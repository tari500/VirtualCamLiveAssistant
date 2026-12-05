# VirtualCam Live Assistant

Native Android app for testing the phone camera and selecting/previewing prerecorded video clips.

## Version 0.2.0
- CameraX live camera preview
- Front/back camera switching
- Runtime camera permission handling
- Android document picker for selecting local video files
- Automatic playback when a selected video is prepared
- Play, pause, and looping controls
- Dark mobile-first interface
- No broad storage permission required

## Important WhatsApp limitation
This build does **not** replace the camera feed inside WhatsApp. The camera preview and prerecorded video player currently work inside this app only. Ordinary third-party Android apps do not have a universal public virtual-camera API. A real WhatsApp camera replacement needs a separate supported system-level route and testing on the target device. Do not claim this integration works until verified during an actual WhatsApp call.

## Build
Use JDK 17 and Android SDK 35. GitHub Actions builds a debug APK and uploads it as an artifact.

Package: com.virtualcamlive.assistant
Minimum Android: 7.0 (API 24)
Version: 0.2.0