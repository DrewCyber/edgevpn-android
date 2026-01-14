# EdgeVPN Android - Mockup App

This is a mockup version of the EdgeVPN Android application. It contains all UI screens but no actual EdgeVPN functionality.

## Build Instructions

### Prerequisites
- JDK 17 or higher
- Android SDK (API 24-34)
- Android Studio (optional, recommended: Hedgehog or newer)

### Build Debug APK

#### Using Gradle Wrapper (Command Line):

```bash
# Navigate to project directory
cd edgevpn-android

# Make gradlew executable (Unix/Mac)
chmod +x gradlew

# Build debug APK
./gradlew assembleDebug

# On Windows:
# gradlew.bat assembleDebug
```

The generated APK will be located at:
```
app/build/outputs/apk/debug/app-debug.apk
```

#### Using Android Studio:

1. Open the project in Android Studio
2. Wait for Gradle sync to complete
3. Select `Build` → `Build Bundle(s) / APK(s)` → `Build APK(s)`
4. Once complete, click "locate" in the notification

### Install on Device/Emulator

```bash
# Install via adb
adb install app/build/outputs/apk/debug/app-debug.apk
```

## Supported Architectures

The debug APK supports all Android architectures:
- ARM64 (arm64-v8a)
- ARMv7 (armeabi-v7a)
- x86
- x86_64

## Minimum Requirements

- Android 7.0 (API 24) or higher
- ~20MB storage space

## Features (Mockup)

✅ Dashboard with connection status
✅ Services management (Expose/Connect/Discover)
✅ Configuration screen (Simple & Advanced)
✅ Settings and profile management
✅ Material Design 3 UI
✅ Dark/Light theme support

⚠️ **Note**: This is a UI mockup only. No actual networking or VPN functionality is implemented.

## Project Structure

```
app/
├── src/main/
│   ├── java/io/edgevpn/android/
│   │   ├── MainActivity.kt
│   │   ├── data/
│   │   │   └── Models.kt
│   │   └── ui/
│   │       ├── navigation/
│   │       │   └── Navigation.kt
│   │       ├── screens/
│   │       │   ├── DashboardScreen.kt
│   │       │   ├── ServicesScreen.kt
│   │       │   ├── ConfigScreen.kt
│   │       │   └── SettingsScreen.kt
│   │       ├── theme/
│   │       │   ├── Color.kt
│   │       │   ├── Theme.kt
│   │       │   └── Type.kt
│   │       └── viewmodel/
│   │           └── DashboardViewModel.kt
│   └── res/
│       ├── values/
│       │   ├── strings.xml
│       │   ├── colors.xml
│       │   └── themes.xml
│       └── ...
└── build.gradle.kts
```

## Next Steps

To add actual EdgeVPN functionality:

1. Create gomobile bindings from EdgeVPN Go library
2. Build AAR file: `gomobile bind -target=android -o edgevpn.aar`
3. Add AAR to project and update dependencies
4. Implement EdgeVPN integration in ViewModels
5. Add VpnService for VPN mode
6. Implement background service for connection management

## License

See main EdgeVPN project for license information.
