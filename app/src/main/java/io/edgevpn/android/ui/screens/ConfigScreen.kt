package io.edgevpn.android.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.edgevpn.android.R

@Composable
fun ConfigurationScreen(onNavigateToAdvanced: () -> Unit = {}) {
    var profileName by remember { mutableStateOf("My Network") }
    var token by remember { mutableStateOf("") }
    var vpnEnabled by remember { mutableStateOf(false) }
    var vpnAddress by remember { mutableStateOf("10.1.0.1/24") }
    var interfaceName by remember { mutableStateOf("edgevpn0") }
    var portForwardingEnabled by remember { mutableStateOf(true) }
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = stringResource(R.string.simple_config),
            style = MaterialTheme.typography.headlineSmall
        )

        // Profile Name
        OutlinedTextField(
            value = "Default Profile",
            onValueChange = { },
            label = { Text(stringResource(R.string.profile_name)) },
            modifier = Modifier.fillMaxWidth()
        )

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
                    value = "eyJvdHAiOnsiZGh0Ijp7ImludGVydmFsIjozNjAsImtleSI6IjNuQmNWMUVFWnhkaFA0dkZmWndTdWk2...",
                    onValueChange = { },
                    modifier = Modifier.fillMaxWidth(),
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

        // Connection Modes
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = stringResource(R.string.connection_modes),
                    style = MaterialTheme.typography.titleMedium
                )
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(stringResource(R.string.enable_vpn))
                    Switch(
                        checked = vpnEnabled,
                        onCheckedChange = { vpnEnabled = it }
                    )
                }
                
                if (vpnEnabled) {
                    OutlinedTextField(
                        value = vpnAddress,
                        onValueChange = { vpnAddress = it },
                        label = { Text(stringResource(R.string.vpn_address)) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(stringResource(R.string.enable_port_forwarding))
                    Switch(
                        checked = portForwardingEnabled,
                        onCheckedChange = { portForwardingEnabled = it }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = onNavigateToAdvanced,
                modifier = Modifier.weight(1f)
            ) {
                Text(stringResource(R.string.advanced_settings))
            }
            Button(
                onClick = { /* Save profile */ },
                modifier = Modifier.weight(1f)
            ) {
                Text(stringResource(R.string.save_profile))
            }
        }
    }
}
