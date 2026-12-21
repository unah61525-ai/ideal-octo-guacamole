# X-SETINGS

Android app starter built with Kotlin, Android Gradle Plugin, and Shizuku API.

## Build on GitHub
1. Create a GitHub repository and upload all files in this project.
2. Open **Actions**.
3. Run **Build X-SETINGS APK** (or push to `main`).
4. Download the `X-SETINGS-debug` artifact from the completed workflow.

## Requirements
- JDK 17
- Android SDK 36
- Gradle 8.13
- Android 8.0+ (minSdk 26)
- Shizuku installed and running

## Wireless Shizuku setup
1. Enable Developer options and Wireless debugging on the phone.
2. Open Shizuku and pair it using the pairing code shown by Android.
3. Start Shizuku.
4. Open X-SETINGS and grant its Shizuku permission.

## Important limitations
- This project is a starter implementation, not a guarantee that every OEM permits every setting.
- Refresh-rate choices are generic presets; the system may ignore unsupported values. Use Auto to restore system policy.
- Pointer speed changes Android's supported pointer-speed setting; it does not increase touchscreen sampling rate.
- RAM display reads `/proc/meminfo`; Android manages app memory automatically.
- Display size and density changes can affect layout. Use Reset Display Default if the UI becomes difficult to use.
- The app does not unlock hardware capabilities or force unsupported refresh rates.
