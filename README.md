# VCR Sim

VCR Sim is an Android app that applies a configurable VHS/VCR-style video and audio simulation. It can process an imported video or use the camera for a live preview/recording. The image-processing engine is C++ (JNI); the Android UI, camera, decoding, and encoding pipeline are Java.

## Build

Requirements:

- JDK 17
- Android SDK with API 34
- Android NDK and CMake 3.22.1 (Android Studio can install these components)
- Gradle 8.7

From the repository root, build with:

```sh
gradle assembleDebug
```

The debug APK is written to `app/build/outputs/apk/debug/`. For a release build, run:

```sh
gradle assembleRelease
```

Release APKs are intentionally unsigned in this repository. Sign a release with a private, production keystore before distributing it; do not use the Android debug key for public releases. The GitHub Actions build runs for pushes, pull requests, and manual dispatch, and uploads debug and release APK artifacts for verification.

## Notes

- The app currently targets Android 10 (API 29) and newer.
- The native engine builds for `arm64-v8a` and `armeabi-v7a`.
- Camera and microphone permissions are used for live capture and audio recording; selecting an existing video does not require camera access.
- Enable **VCR on-screen display** in Output to choose a tracking scale/slider, blue tape-status screen, or camcorder viewfinder. Configure font, color, channel, counter format, and remaining-time readout. Optional transport indicators, a battery/zoom/focus/date-time viewfinder, and a brief tracking meter on track adjustments are also available.
- Font assets and the bundled PocketFFT header include their respective license/readme files in `app/src/main/assets/` and `app/src/main/cpp/`.
