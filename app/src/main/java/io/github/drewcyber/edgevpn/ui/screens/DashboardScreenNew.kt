package io.github.drewcyber.edgevpn.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.drewcyber.edgevpn.data.ConnectionStatus
import io.github.drewcyber.edgevpn.ui.viewmodel.DashboardViewModel

@Composable
fun DashboardScreenNew(viewModel: DashboardViewModel) {
    val connectionState by viewModel.connectionState.collectAsState()
    val context by viewModel.currentContext.collectAsState()
    val configProfiles by viewModel.configProfiles.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Status Indicator
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            colors = CardDefaults.cardColors(
                containerColor = when (connectionState.status) {
                    ConnectionStatus.CONNECTED -> MaterialTheme.colorScheme.primaryContainer
                    ConnectionStatus.CONNECTING -> MaterialTheme.colorScheme.secondaryContainer
                    ConnectionStatus.ERROR -> MaterialTheme.colorScheme.errorContainer
                    ConnectionStatus.DISCONNECTED -> MaterialTheme.colorScheme.surfaceVariant
                }
            )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = when (connectionState.status) {
                            ConnectionStatus.CONNECTED -> Icons.Filled.CheckCircle
                            ConnectionStatus.CONNECTING -> Icons.Filled.Pending
                            ConnectionStatus.ERROR -> Icons.Filled.Error
                            ConnectionStatus.DISCONNECTED -> Icons.Filled.Cloud
                        },
                        contentDescription = null,
                        modifier = Modifier.size(48.dp)
                    )
                    Text(
                        text = when (connectionState.status) {
                            ConnectionStatus.CONNECTED -> "Connected"
                            ConnectionStatus.CONNECTING -> "Connecting..."
                            ConnectionStatus.ERROR -> "Connection Error"
                            ConnectionStatus.DISCONNECTED -> "Disconnected"
                        },
                        style = MaterialTheme.typography.headlineMedium
                    )
                }
            }
        }

        // Profile Information
        if (connectionState.status == ConnectionStatus.CONNECTED) {
            connectionState.activeConfigProfile?.let { configProfile ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Network Profile",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = configProfile.name,
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            text = "Token: ${configProfile.tokenHash}...",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            
            connectionState.activeAdvancedProfile?.let { advancedProfile ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Advanced Profile",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = advancedProfile.name,
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                            Icon(
                                imageVector = Icons.Filled.Shuffle,
                                contentDescription = "Auto-selected",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = MaterialTheme.shapes.small
                        ) {
                            Row(
                                modifier = Modifier.padding(8.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = when (context.currentNetworkType) {
                                        io.github.drewcyber.edgevpn.data.NetworkType.WIFI -> "📶 WiFi"
                                        io.github.drewcyber.edgevpn.data.NetworkType.MOBILE -> "📱 Mobile"
                                        else -> "🌐 Network"
                                    },
                                    style = MaterialTheme.typography.bodySmall
                                )
                                Text("•")
                                Text(
                                    text = when (context.currentPowerState) {
                                        io.github.drewcyber.edgevpn.data.PowerState.BATTERY -> "🔋 Battery (${context.batteryLevel}%)"
                                        io.github.drewcyber.edgevpn.data.PowerState.CHARGING -> "⚡ Charging"
                                        else -> "⚡ Power"
                                    },
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                }
            }

            // Connection Stats
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${connectionState.peerCount} Peers",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "Connected",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.End
                        ) {
                            Text(
                                text = "↑ ${connectionState.bandwidthUp}",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "↓ ${connectionState.bandwidthDown}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    
                    Divider(modifier = Modifier.fillMaxWidth())
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Duration:")
                        Text(
                            text = connectionState.uptime,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Total Up:")
                        Text(
                            text = connectionState.totalUp,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Total Down:")
                        Text(
                            text = connectionState.totalDown,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }

            // Modes
            connectionState.activeConfigProfile?.let { profile ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Active Modes",
                            style = MaterialTheme.typography.titleMedium
                        )
                        if (profile.enableVpn) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("VPN Enabled")
                            }
                        }
                        if (profile.enablePortForwarding) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Port Forwarding Enabled")
                            }
                        }
                        if (profile.enableApi) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("API Server Running")
                            }
                        }
                    }
                }
            }

            // API Dashboard Button
            OutlinedButton(
                onClick = { /* Open browser */ },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Filled.OpenInBrowser, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Open API Dashboard")
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        // Connect/Disconnect Button
        Button(
            onClick = {
                if (connectionState.status == ConnectionStatus.CONNECTED) {
                    viewModel.disconnect()
                } else {
                    // For mock, connect with first profile
                    configProfiles.firstOrNull()?.let { viewModel.connect(it) }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            colors = if (connectionState.status == ConnectionStatus.CONNECTED) {
                ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
            } else {
                ButtonDefaults.buttonColors()
            }
        ) {
            Icon(
                imageVector = if (connectionState.status == ConnectionStatus.CONNECTED) {
                    Icons.Filled.Stop
                } else {
                    Icons.Filled.PlayArrow
                },
                contentDescription = null
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (connectionState.status == ConnectionStatus.CONNECTED) {
                    "Disconnect"
                } else {
                    "Connect"
                }
            )
        }
    }
}
