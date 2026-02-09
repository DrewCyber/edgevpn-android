package io.github.drewcyber.edgevpn.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.drewcyber.edgevpn.R
import io.github.drewcyber.edgevpn.data.ConfigPreferences
import io.github.drewcyber.edgevpn.logging.LogStore
import io.github.drewcyber.edgevpn.vpn.EdgeVPNManager
import io.github.drewcyber.edgevpn.vpn.ConnectionState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConfigurationScreen() {
    val context = LocalContext.current
    val configPrefs = remember { ConfigPreferences(context) }
    
    var tokenInput by rememberSaveable { mutableStateOf(configPrefs.getNetworkToken()) }
    var vpnAddress by rememberSaveable { mutableStateOf(configPrefs.getVpnAddress()) }
    var apiEnabled by remember { mutableStateOf(configPrefs.getApiEnabled()) }
    val scrollState = rememberScrollState()

    val connectionState by EdgeVPNManager.connectionState.collectAsState()
    
    // Save token when it changes
    LaunchedEffect(tokenInput) {
        configPrefs.saveNetworkToken(tokenInput)
    }
    
    // Save VPN address when it changes
    LaunchedEffect(vpnAddress) {
        configPrefs.saveVpnAddress(vpnAddress)
    }
    
    // Save API setting when it changes
    LaunchedEffect(apiEnabled) {
        configPrefs.saveApiEnabled(apiEnabled)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(16.dp)
                .padding(bottom = 80.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

        // Network Token
        Card(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = stringResource(R.string.network_token),
                    style = MaterialTheme.typography.titleMedium
                )
                
                OutlinedTextField(
                    value = tokenInput,
                    onValueChange = { tokenInput = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("networkTokenInput"),
                    label = { Text(stringResource(R.string.network_token)) },
                    maxLines = 3
                )
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { /* Paste from clipboard */ },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Filled.ContentPaste, contentDescription = null)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(stringResource(R.string.paste_token))
                    }
                    OutlinedButton(
                        onClick = { /* Import file */ },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Filled.Upload, contentDescription = null)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(stringResource(R.string.import_file))
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedButton(
                    onClick = { /* Generate token */ },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.AutoAwesome, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.generate_token))
                }
            }
        }

        // VPN
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = stringResource(R.string.vpn),
                    style = MaterialTheme.typography.titleMedium
                )
                
                OutlinedTextField(
                    value = vpnAddress,
                    onValueChange = { vpnAddress = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("vpnAddressInput"),
                    label = { Text(stringResource(R.string.vpn_address)) },
                    placeholder = { Text("10.1.0.2") },
                    singleLine = true
                )
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(stringResource(R.string.api))
                    Switch(
                        checked = apiEnabled,
                        onCheckedChange = { apiEnabled = it }
                    )
                }
            }
        }
        }
        
        // Floating button with gradient
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(
                    brush = androidx.compose.ui.graphics.Brush.verticalGradient(
                        colors = listOf(
                            androidx.compose.ui.graphics.Color.Transparent,
                            MaterialTheme.colorScheme.surface
                        )
                    )
                )
                .padding(top = 16.dp)
        ) {
            Button(
                onClick = {
                    if (connectionState == ConnectionState.CONNECTED) {
                        EdgeVPNManager.stop()
                    } else {
                        LogStore.append("Starting VPN - API toggle is: $apiEnabled")
                        EdgeVPNManager.start(
                            token = tokenInput,
                            dhcp = false,  // DHCP disabled - using configured static IP
                            api = apiEnabled,
                            dataDir = "",
                            tunFd = -1
                        )
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 16.dp)
                    .testTag("vpnControlButton"),
                colors = if (connectionState == ConnectionState.CONNECTED) {
                    ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                } else {
                    ButtonDefaults.buttonColors()
                },
                enabled = (tokenInput.isNotBlank() && connectionState != ConnectionState.CONNECTING) || connectionState == ConnectionState.CONNECTED
            ) {
                Icon(
                    imageVector = if (connectionState == ConnectionState.CONNECTED) {
                        Icons.Filled.Stop
                    } else {
                        Icons.Filled.PlayArrow
                    },
                    contentDescription = null
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = when (connectionState) {
                        ConnectionState.DISCONNECTED -> stringResource(R.string.save_profile)
                        ConnectionState.CONNECTING -> "Connecting..."
                        ConnectionState.CONNECTED -> "Stop VPN"
                        ConnectionState.ERROR -> "Error"
                    }
                )
            }
        }
    }
}
