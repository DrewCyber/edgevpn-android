package io.edgevpn.android

import android.app.Activity
import android.content.Intent
import android.net.VpnService
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import io.edgevpn.android.ui.navigation.EdgeVPNApp
import io.edgevpn.android.ui.theme.EdgeVPNTheme
import io.edgevpn.android.vpn.EdgeVPNManager
import io.edgevpn.android.logging.LogStore

class MainActivity : ComponentActivity() {
    
    private val vpnPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            EdgeVPNManager.onVpnPermissionGranted()
        } else {
            EdgeVPNManager.onVpnPermissionDenied()
        }
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        // Initialize LogStore with application context for persistent logging
        LogStore.initialize(applicationContext)
        
        // Initialize EdgeVPNManager with application context and permission launcher
        EdgeVPNManager.initialize(this) { intent ->
            vpnPermissionLauncher.launch(intent)
        }
        
        setContent {
            EdgeVPNTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    EdgeVPNApp()
                }
            }
        }
    }
}
