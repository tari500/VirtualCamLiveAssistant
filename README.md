# VirtualCam Live Assistant

A native Android starter app for selecting and previewing prerecorded video clips.

## Current features
- Mobile-first dark interface with teal accent
- Android document picker for video selection
- Persistent URI read permission where supported by the selected document provider
- Local video preview
- Play, pause, stop-by-reselect, and loop toggle
- No broad storage permission required

## Important WhatsApp limitation
This build **does not replace the camera feed inside WhatsApp**. Ordinary Android apps do not have a universal virtual-camera injection API. WhatsApp camera replacement requires a supported system-level integration and device-specific compatibility testing. Do not claim WhatsApp integration is working until a real call test proves it.

## Build
Use JDK 17 and Android SDK 35. The GitHub Actions workflow builds a debug APK and uploads it as an artifact.

Package: com.virtualcamlive.assistant
Minimum Android: 7.0 (API 24)
Version: 0.1.0
