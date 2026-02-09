# Running Tests Without Reinstalling the App

## Problem
When you run `./gradlew connectedDebugAndroidTest`, Gradle:
1. Rebuilds both app and test APKs
2. **Uninstalls the existing app** from the device
3. Installs fresh APKs
4. Runs tests
5. Sometimes uninstalls everything after tests

This is problematic when you want to keep your configured app on the device.

## Solution: Use `run-tests-only.sh`

The `run-tests-only.sh` script runs tests **without touching your installed app**.

### Usage

```bash
# Run all tests (keeps app installed)
./run-tests-only.sh

# Run specific test class
./run-tests-only.sh io.edgevpn.android.EdgeVPNBasicTest

# Run specific test method
./run-tests-only.sh io.edgevpn.android.EdgeVPNBasicTest#testInternetConnectivityWithVPN
```

### What It Does

1. ✅ Builds ONLY the test APK (not the main app)
2. ✅ Installs/updates ONLY the test APK
3. ✅ Runs your tests via `adb shell am instrument`
4. ✅ **Leaves your app completely untouched**

### First Time Setup

If the app isn't installed yet, install it once:

```bash
# Install app (only needed once)
./gradlew assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk

# Now run tests without reinstalling
./run-tests-only.sh
```

### Comparison

| Command | Reinstalls App? | Use When |
|---------|----------------|----------|
| `./gradlew connectedDebugAndroidTest` | ✗ **YES** (removes app) | First time or after code changes |
| `./run-tests-only.sh` | ✅ **NO** (preserves app) | Testing repeatedly with configured app |

### Example Workflow

```bash
# Day 1: Initial setup
./gradlew assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk

# Configure your VPN token in the app...

# Run tests multiple times without losing configuration
./run-tests-only.sh io.github.drewcyber.edgevpn.EdgeVPNBasicTest#testInternetConnectivityWithVPN
./run-tests-only.sh io.github.drewcyber.edgevpn.EdgeVPNBasicTest#testVPNWithFreshLogs
./run-tests-only.sh  # Run all tests

# Your app with token is STILL installed! ✅
```

### Benefits

- 🚀 **Faster**: Only rebuilds test APK
- 💾 **Preserves state**: Keeps app data, configuration, tokens
- 🔧 **Convenient**: Test repeatedly without reconfiguring
- 📱 **Device-friendly**: Doesn't disrupt running app

### Manual Alternative

If you prefer manual control:

```bash
# Build test APK
./gradlew assembleDebugAndroidTest

# Install test APK only
adb install -r app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk

# Run specific test
adb shell am instrument -w \
  -e class io.github.drewcyber.edgevpn.EdgeVPNBasicTest#testInternetConnectivityWithVPN \
  io.github.drewcyber.edgevpn.debug.test/androidx.test.runner.AndroidJUnitRunner
```
