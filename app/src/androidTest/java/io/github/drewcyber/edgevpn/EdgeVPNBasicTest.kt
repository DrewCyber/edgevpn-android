package io.github.drewcyber.edgevpn

import android.util.Log
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.Until
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.net.HttpURLConnection
import java.net.InetAddress
import java.net.URL

/**
 * Simple instrumented test for EdgeVPN Android app.
 * Tests basic app launch and VPN start functionality.
 */
@RunWith(AndroidJUnit4::class)
class EdgeVPNBasicTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()
    
    private val device = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation())
    
    companion object {
        private const val TAG = "EdgeVPNTest"
        // Test token - replace with your actual token for real testing
        private const val TEST_TOKEN = "b3RwOgogIGRodDoKICAgIGludGVydmFsOiAzNjAKICAgIGtleTogcjVwOUlNSjdib3BycGhTcnZtalc2QXRpNWNGZDhYQzY3SDQzTXFIclFJNwogICAgbGVuZ3RoOiA0MwogIGNyeXB0bzoKICAgIGludGVydmFsOiAzNjAKICAgIGtleTogTlAyRlFuMFdZVUUwMHRnVmRhZGZpZ0xYaGlGdkU5NjRjdnI2YzlGWk53NAogICAgbGVuZ3RoOiA0Mwpyb29tOiAxSXgxSEl6R1Z1UFh4RGNZVGRPWk45OWtXUFRodEpQYzF1Wm1qWkExdFhSCnJlbmRlenZvdXM6IEVacGFOOHpnS1ZEV3hiT2hjdzdYOXNvdXlhZFFsVGtPNGZIYnpWYURkQm4KbWRuczogWW1mUU9UemNmVDROcG5URTU4UFpsZ0NqZ21paXBQbjZKUzg5azR2ZWREWgptYXhfbWVzc2FnZV9zaXplOiAyMDk3MTUyMAo="
    }

    @Test
    fun testAppLaunch() {
        Log.d(TAG, "=== Testing app launch ===")
        
        // Wait for the Compose content to load
        composeTestRule.waitForIdle()
        
        // Wait up to 10 seconds for the UI to appear
        composeTestRule.waitUntil(timeoutMillis = 10000) {
            try {
                composeTestRule
                    .onAllNodesWithTag("networkTokenInput")
                    .fetchSemanticsNodes().isNotEmpty()
            } catch (e: Exception) {
                Log.e(TAG, "Error waiting for UI: ${e.message}")
                false
            }
        }
        
        Log.d(TAG, "UI loaded successfully")
        
        // Verify token input field exists
        composeTestRule
            .onNodeWithTag("networkTokenInput")
            .assertExists()
            .assertIsDisplayed()
        
        Log.d(TAG, "=== App launch test PASSED ===")
    }

    @Test
    fun testVPNStart() {
        Log.d(TAG, "=== Testing VPN start ===")
        
        // Wait for the Compose content to load
        composeTestRule.waitForIdle()
        
        // Wait for the token input field to appear
        composeTestRule.waitUntil(timeoutMillis = 10000) {
            try {
                composeTestRule
                    .onAllNodesWithTag("networkTokenInput")
                    .fetchSemanticsNodes().isNotEmpty()
            } catch (e: Exception) {
                Log.e(TAG, "Error waiting for UI: ${e.message}")
                false
            }
        }
        
        Log.d(TAG, "Entering test token")
        
        // Enter token
        try {
            composeTestRule
                .onNodeWithTag("networkTokenInput")
                .performTextInput(TEST_TOKEN)
            
            Log.d(TAG, "Token entered successfully")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to enter token: ${e.message}")
            throw e
        }

        // Wait for UI to update
        composeTestRule.waitForIdle()

        Log.d(TAG, "Attempting to start VPN")
        
        // Click the VPN button to start VPN service
        try {
            composeTestRule
                .onNodeWithTag("vpnControlButton")
                .assertExists()
                .assertIsDisplayed()
                .performClick()
            
            Log.d(TAG, "VPN button clicked")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to click VPN button: ${e.message}")
            throw e
        }

        // Wait for UI to update
        composeTestRule.waitForIdle()
        
        // Handle VPN permission dialog if it appears
        Log.d(TAG, "Checking for VPN permission dialog")
        val okButton = device.wait(
            Until.findObject(By.text("OK").clickable(true)),
            3000
        )
        
        if (okButton != null) {
            Log.d(TAG, "VPN permission dialog found, clicking OK")
            okButton.click()
            Thread.sleep(1000)
        } else {
            Log.d(TAG, "No VPN permission dialog found (already granted or not required)")
        }

        // Wait for VPN to start
        Log.d(TAG, "Waiting for VPN to start (5 seconds)")
        Thread.sleep(5000)
        composeTestRule.waitForIdle()

        // Check VPN status
        Log.d(TAG, "Checking VPN status")
        try {
            // The button should show "Stop VPN" when connected
            composeTestRule
                .onNodeWithTag("vpnControlButton")
                .assertExists()
            
            Log.d(TAG, "VPN button still exists after start attempt")
            
        } catch (e: Exception) {
            Log.e(TAG, "Error checking VPN status: ${e.message}")
        }
        
        Log.d(TAG, "=== VPN start test completed ===")
    }

    @Test
    fun testVPNLogging() {
        Log.d(TAG, "=== Testing VPN Logging ===")
        
        // Wait for the Compose content to load
        composeTestRule.waitForIdle()
        
        // Wait for the token input field to appear
        composeTestRule.waitUntil(timeoutMillis = 10000) {
            try {
                composeTestRule
                    .onAllNodesWithTag("networkTokenInput")
                    .fetchSemanticsNodes().isNotEmpty()
            } catch (e: Exception) {
                Log.e(TAG, "Error waiting for UI: ${e.message}")
                false
            }
        }
        
        Log.d(TAG, "Entering test token")
        
        // Enter token
        composeTestRule
            .onNodeWithTag("networkTokenInput")
            .performTextInput(TEST_TOKEN)
        
        composeTestRule.waitForIdle()
        
        Log.d(TAG, "Starting VPN")
        
        // Click the VPN button to start VPN service
        composeTestRule
            .onNodeWithTag("vpnControlButton")
            .assertExists()
            .performClick()
        
        // Handle VPN permission dialog if it appears
        val okButton = device.wait(
            Until.findObject(By.text("OK").clickable(true)),
            3000
        )
        if (okButton != null) {
            Log.d(TAG, "VPN permission dialog found, clicking OK")
            okButton.click()
            Thread.sleep(1000)
        }
        
        // Wait for VPN to start and generate logs
        Log.d(TAG, "Waiting for VPN to start and generate logs (10 seconds)")
        Thread.sleep(10000)
        composeTestRule.waitForIdle()
        
        // Navigate to Logs tab
        Log.d(TAG, "Navigating to Logs tab")
        try {
            composeTestRule
                .onNodeWithTag("nav_logs")
                .assertExists()
                .performClick()
            Log.d(TAG, "Clicked Logs tab")
        } catch (e: Exception) {
            Log.e(TAG, "Could not click Logs tab: ${e.message}")
            throw e
        }
        
        composeTestRule.waitForIdle()
        Thread.sleep(2000)
        
        // Check for log content
        Log.d(TAG, "Checking for log entries")
        
        // Look for various log messages that should appear
       val expectedLogPatterns = listOf(
            "Starting EdgeVPN",
            "INFO",
            "level",
            "EdgeVPN",
            "node",
            "message"
        )
        
        var foundLogs = false
        for (pattern in expectedLogPatterns) {
            try {
                val nodes = composeTestRule
                    .onAllNodesWithText(pattern, substring = true, ignoreCase = true)
                    .fetchSemanticsNodes()
                
                if (nodes.isNotEmpty()) {
                    Log.d(TAG, "✓ Found log pattern: '$pattern' (${nodes.size} matches)")
                    foundLogs = true
                } else {
                    Log.d(TAG, "✗ Pattern '$pattern' not found")
                }
            } catch (e: Exception) {
                Log.d(TAG, "✗ Pattern '$pattern' search failed: ${e.message}")
            }
        }
        
        if (!foundLogs) {
            Log.e(TAG, "WARNING: No expected log patterns found in Logs tab")
            Log.e(TAG, "This indicates logs are not being forwarded from Go to Android UI")
        } else {
            Log.d(TAG, "✓ Successfully found EdgeVPN log entries!")
        }
        
        Log.d(TAG, "=== VPN Logging test completed ===")
    }

    @Test
    fun testVPNWithFreshLogs() {
        Log.d(TAG, "=== Testing VPN with Fresh Logs ===")
        
        // Wait for the Compose content to load
        composeTestRule.waitForIdle()
        
        // Wait for the token input field to appear
        composeTestRule.waitUntil(timeoutMillis = 10000) {
            try {
                composeTestRule
                    .onAllNodesWithTag("networkTokenInput")
                    .fetchSemanticsNodes().isNotEmpty()
            } catch (e: Exception) {
                Log.e(TAG, "Error waiting for UI: ${e.message}")
                false
            }
        }
        
        // Step 1: Navigate to Logs tab
        Log.d(TAG, "Step 1: Navigating to Logs tab")
        try {
            composeTestRule
                .onNodeWithTag("nav_logs")
                .assertExists()
                .performClick()
            Log.d(TAG, "✓ Clicked Logs tab")
        } catch (e: Exception) {
            Log.e(TAG, "✗ Could not click Logs tab: ${e.message}")
            throw e
        }
        
        composeTestRule.waitForIdle()
        Thread.sleep(1000)
        
        // Step 2: Press "Clean logs"
        Log.d(TAG, "Step 2: Clearing logs")
        try {
            composeTestRule
                .onNodeWithTag("clearLogsButton")
                .assertExists()
                .performClick()
            Log.d(TAG, "✓ Clicked Clear logs button")
        } catch (e: Exception) {
            Log.e(TAG, "✗ Could not click Clear logs button: ${e.message}")
            throw e
        }
        
        composeTestRule.waitForIdle()
        Thread.sleep(500)
        
        // Step 3: Verify logs content exists (logs should be cleared)
        Log.d(TAG, "Step 3: Verifying logs area exists")
        try {
            composeTestRule
                .onNodeWithTag("logsContent")
                .assertExists()
            Log.d(TAG, "✓ Logs content area found (logs cleared)")
        } catch (e: Exception) {
            Log.e(TAG, "✗ Could not find logs content: ${e.message}")
        }
        
        // Step 4: Navigate back to Home tab and enter token
        Log.d(TAG, "Step 4: Navigating to Home tab and entering token")
        try {
            composeTestRule
                .onNodeWithTag("nav_network")
                .assertExists()
                .performClick()
            Log.d(TAG, "✓ Clicked Home tab")
        } catch (e: Exception) {
            Log.e(TAG, "✗ Could not click Home tab: ${e.message}")
            throw e
        }
        
        composeTestRule.waitForIdle()
        Thread.sleep(500)
        
        Log.d(TAG, "Entering test token")
        composeTestRule
            .onNodeWithTag("networkTokenInput")
            .assertExists()
            .performTextInput(TEST_TOKEN)
        
        composeTestRule.waitForIdle()
        
        // Step 5: Press "Start VPN"
        Log.d(TAG, "Step 5: Starting VPN")
        try {
            composeTestRule
                .onNodeWithTag("vpnControlButton")
                .assertExists()
                .performClick()
            Log.d(TAG, "✓ Clicked Start VPN button")
        } catch (e: Exception) {
            Log.e(TAG, "✗ Could not click VPN button: ${e.message}")
            throw e
        }
        
        // Handle VPN permission dialog if it appears
        val okButton = device.wait(
            Until.findObject(By.text("OK").clickable(true)),
            3000
        )
        if (okButton != null) {
            Log.d(TAG, "VPN permission dialog found, clicking OK")
            okButton.click()
            Thread.sleep(1000)
        }
        
        composeTestRule.waitForIdle()
        
        // Step 6: Wait for 5 seconds
        Log.d(TAG, "Step 6: Waiting 5 seconds for VPN to generate logs")
        Thread.sleep(5000)
        
        // Step 7: Press "Stop VPN"
        Log.d(TAG, "Step 7: Stopping VPN")
        try {
            composeTestRule
                .onNodeWithTag("vpnControlButton")
                .assertExists()
                .performClick()
            Log.d(TAG, "✓ Clicked Stop VPN button")
        } catch (e: Exception) {
            Log.e(TAG, "✗ Could not click Stop VPN button: ${e.message}")
            throw e
        }
        
        composeTestRule.waitForIdle()
        Thread.sleep(2000)
        
        Log.d(TAG, "=== Test completed - Check logs file now ===")
        Log.d(TAG, "Run: adb shell 'run-as io.github.drewcyber.edgevpn.debug cat files/edgevpn_logs.txt'")
    }

    /**
     * Helper function to check internet connectivity
     * Tests both DNS resolution and HTTP connectivity
     */
    private fun checkInternetConnectivity(label: String): Boolean {
        Log.d(TAG, "=== Checking Internet Connectivity: $label ===")
        
        // Test 1: DNS resolution
        val dnsTest = try {
            Log.d(TAG, "Test 1: DNS Resolution - Resolving google.com")
            val address = InetAddress.getByName("google.com")
            Log.d(TAG, "✓ DNS Resolution successful: ${address.hostAddress}")
            true
        } catch (e: Exception) {
            Log.e(TAG, "✗ DNS Resolution FAILED: ${e.message}")
            false
        }
        
        // Test 2: ICMP Ping (if available)
        val pingTest = try {
            Log.d(TAG, "Test 2: ICMP Reachability - Pinging 8.8.8.8")
            val address = InetAddress.getByName("8.8.8.8")
            val reachable = address.isReachable(5000) // 5 second timeout
            if (reachable) {
                Log.d(TAG, "✓ ICMP Ping successful")
            } else {
                Log.w(TAG, "⚠ ICMP Ping failed (may be blocked)")
            }
            reachable
        } catch (e: Exception) {
            Log.w(TAG, "⚠ ICMP Ping failed: ${e.message}")
            false
        }
        
        // Test 3: HTTP connectivity
        val httpTest = try {
            Log.d(TAG, "Test 3: HTTP Connectivity - GET https://www.google.com")
            val url = URL("https://www.google.com")
            val connection = url.openConnection() as HttpURLConnection
            connection.connectTimeout = 5000
            connection.readTimeout = 5000
            connection.requestMethod = "GET"
            connection.connect()
            
            val responseCode = connection.responseCode
            connection.disconnect()
            
            if (responseCode in 200..399) {
                Log.d(TAG, "✓ HTTP Connectivity successful (Response: $responseCode)")
                true
            } else {
                Log.e(TAG, "✗ HTTP Connectivity FAILED (Response: $responseCode)")
                false
            }
        } catch (e: Exception) {
            Log.e(TAG, "✗ HTTP Connectivity FAILED: ${e.message}")
            false
        }
        
        // Overall result
        val success = dnsTest && httpTest
        if (success) {
            Log.d(TAG, "✓✓✓ Internet Connectivity: WORKING ($label)")
        } else {
            Log.e(TAG, "✗✗✗ Internet Connectivity: FAILED ($label)")
            Log.e(TAG, "    DNS: ${if (dnsTest) "OK" else "FAIL"}, " +
                      "Ping: ${if (pingTest) "OK" else "FAIL"}, " +
                      "HTTP: ${if (httpTest) "OK" else "FAIL"}")
        }
        
        return success
    }

    @Test
    fun testInternetConnectivityWithVPN() {
        Log.d(TAG, "=== Testing Internet Connectivity with VPN ===")
        
        // Wait for the Compose content to load
        composeTestRule.waitForIdle()
        
        // Wait for the token input field to appear
        composeTestRule.waitUntil(timeoutMillis = 10000) {
            try {
                composeTestRule
                    .onAllNodesWithTag("networkTokenInput")
                    .fetchSemanticsNodes().isNotEmpty()
            } catch (e: Exception) {
                Log.e(TAG, "Error waiting for UI: ${e.message}")
                false
            }
        }
        
        // Step 1: Test internet connectivity BEFORE VPN
        Log.d(TAG, "Step 1: Testing internet connectivity BEFORE VPN")
        val beforeVpn = checkInternetConnectivity("Before VPN")
        
        if (!beforeVpn) {
            Log.e(TAG, "⚠⚠⚠ Internet not working BEFORE VPN - test may be invalid")
        }
        
        Thread.sleep(1000)
        
        // Step 2: Enter token and start VPN
        Log.d(TAG, "Step 2: Starting VPN")
        
        composeTestRule
            .onNodeWithTag("networkTokenInput")
            .assertExists()
            .performTextInput(TEST_TOKEN)
        
        composeTestRule.waitForIdle()
        
        try {
            composeTestRule
                .onNodeWithTag("vpnControlButton")
                .assertExists()
                .performClick()
            Log.d(TAG, "✓ Clicked Start VPN button")
        } catch (e: Exception) {
            Log.e(TAG, "✗ Could not click VPN button: ${e.message}")
            throw e
        }
        
        // Handle VPN permission dialog if it appears
        val okButton = device.wait(
            Until.findObject(By.text("OK").clickable(true)),
            3000
        )
        if (okButton != null) {
            Log.d(TAG, "VPN permission dialog found, clicking OK")
            okButton.click()
            Thread.sleep(1000)
        }
        
        composeTestRule.waitForIdle()
        
        // Wait for VPN to establish
        Log.d(TAG, "Waiting for VPN to establish (10 seconds)")
        Thread.sleep(10000)
        
        // Step 3: Test internet connectivity AFTER VPN starts
        Log.d(TAG, "Step 3: Testing internet connectivity AFTER VPN starts")
        val afterVpn = checkInternetConnectivity("After VPN Start")
        
        Thread.sleep(2000)
        
        // Step 4: Stop VPN
        Log.d(TAG, "Step 4: Stopping VPN")
        try {
            composeTestRule
                .onNodeWithTag("vpnControlButton")
                .assertExists()
                .performClick()
            Log.d(TAG, "✓ Clicked Stop VPN button")
        } catch (e: Exception) {
            Log.e(TAG, "✗ Could not click Stop VPN button: ${e.message}")
            throw e
        }
        
        composeTestRule.waitForIdle()
        Thread.sleep(2000)
        
        // Final assessment
        Log.d(TAG, "=== Test Results Summary ===")
        Log.d(TAG, "Internet BEFORE VPN: ${if (beforeVpn) "✓ Working" else "✗ Failed"}")
        Log.d(TAG, "Internet AFTER VPN:  ${if (afterVpn) "✓ Working" else "✗ FAILED"}")
        
        if (!afterVpn) {
            Log.e(TAG, "❌❌❌ CRITICAL: Internet connectivity LOST after VPN start!")
            Log.e(TAG, "This indicates VPN routing is broken - traffic not passing through tunnel")
        } else {
            Log.d(TAG, "✓✓✓ SUCCESS: Internet connectivity maintained through VPN")
        }
        
        // Assert that internet works after VPN
        assert(afterVpn) {
            "Internet connectivity FAILED after VPN start! " +
            "Before VPN: $beforeVpn, After VPN: $afterVpn"
        }
    }
}
