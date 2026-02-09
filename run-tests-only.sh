#!/bin/bash
# Run instrumented tests WITHOUT reinstalling the main app
# This preserves your installed EdgeVPN app while running tests
#
# Usage: ./run-tests-only.sh [test-class]
# Example: ./run-tests-only.sh io.edgevpn.android.EdgeVPNBasicTest#testInternetConnectivityWithVPN

set -e

# Default to all tests if no class specified
TEST_CLASS="${1:-io.edgevpn.android.EdgeVPNBasicTest}"

echo "=== Running Tests Without Reinstalling App ==="
echo "Test Class: $TEST_CLASS"
echo ""

# Step 1: Build the test APK only (not the main app)
echo "Step 1: Building test APK..."
./gradlew assembleDebugAndroidTest --quiet

# Step 2: Install ONLY the test APK (keeps main app as-is)
echo "Step 2: Installing test APK..."
adb install -r -t app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk

# Step 3: Run the tests via adb
echo "Step 3: Running tests..."
echo ""
adb shell am instrument -w \
    -e class "$TEST_CLASS" \
    io.github.drewcyber.edgevpn.debug.test/androidx.test.runner.AndroidJUnitRunner

echo ""
echo "=== Test Complete ==="
echo "Your app is still installed and unchanged!"
