# VirtualCam Live Assistant (Android starter)

This is the first Android MVP for selecting and previewing prerecorded videos.

## Included
- Android video document picker (no broad storage permission)
- Persistent read access where the selected document provider supports it
- Video preview
- Play, pause, stop and loop toggle
- Dark mobile UI
- GitHub Actions workflow that builds a debug APK

## Important integration limitation
This version **does not replace the camera feed inside WhatsApp**. Android does not expose a general-purpose virtual-camera API to ordinary third-party apps, and WhatsApp does not provide a supported public interface for injecting prerecorded video as its camera. The app currently previews the selected clip locally.

The next engineering milestone is to investigate supported device/system-level camera integration and test it on the target phone. Do not advertise WhatsApp camera replacement until a real call test confirms it.

## Build
- Open this folder in Android Studio with JDK 17 and Android SDK 35 installed, then build the `app` module.
- Or push the folder contents to a GitHub repository. The included Actions workflow builds `app-debug.apk` on pushes to `main` or via **Actions > Build Android APK > Run workflow**.

Package: `com.virtualcamlive.assistant`
Version: `0.1.0`
Minimum Android: 7.0 (API 24)
