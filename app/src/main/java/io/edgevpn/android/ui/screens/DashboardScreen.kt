package io.edgevpn.android.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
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
import io.edgevpn.android.data.ConnectionStatus
import io.edgevpn.android.data.ConnectionState

@Composable
fun DashboardScreen() {
    var connectionState by remember {
        mutableStateOf(
            ConnectionState(
                status = ConnectionStatus.DISCONNECTED,
                peerCount = 0
            )
        )
    }
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Connection Status Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = when (connectionState.status) {
                    ConnectionStatus.CONNECTED -> MaterialTheme.colorScheme.primaryContainer
                    ConnectionStatus.CONNECTING -> MaterialTheme.colorScheme.secondaryContainer
                    ConnectionStatus.DISCONNECTED -> MaterialTheme.colorScheme.surfaceVariant
                }
            )
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = when (connectionState.status) {
                        ConnectionStatus.CONNECTED -> Icons.Filled.CheckCircle
                        ConnectionStatus.CONNECTING -> Icons.Filled.Refresh
                        ConnectionStatus.DISCONNECTED -> Icons.Filled.Cancel
                    },
                    contentDescription = null,
                    modifier = Modifier.size(64.dp),
                    tint = when (connectionState.status) {
                        ConnectionStatus.CONNECTED -> MaterialTheme.colorScheme.primary
                        ConnectionStatus.CONNECTING -> MaterialTheme.colorScheme.secondary
                        ConnectionStatus.DISCONNECTED -> MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = when (connectionState.status) {
                        ConnectionStatus.CONNECTED -> stringResource(R.string.status_connected)
                        ConnectionStatus.CONNECTING -> stringResource(R.string.status_connecting)
                        ConnectionStatus.DISCONNECTED -> stringResource(R.string.status_disconnected)
                    },
                    style = MaterialTheme.typography.headlineMedium
                )
            }
        }

        // Stats Grid
        if (connectionState.status == ConnectionStatus.CONNECTED) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatCard(
                    modifier = Modifier.weight(1f),
                    label = stringResource(R.string.peers_connected),
                    value = connectionState.peerCount.toString()
                )
                StatCard(
                    modifier = Modifier.weight(1f),
                    label = stringResource(R.string.uptime),
                    value = connectionState.uptime
                )
            }

            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = stringResource(R.string.bandwidth),
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("↑ ${connectionState.bandwidthUp}")
                            Text("↓ ${connectionState.bandwidthDown}")
                        }
                    }
                }
            }
        }

        // Connect/Disconnect Button
        Button(
            onClick = {
                connectionState = when (connectionState.status) {
                    ConnectionStatus.DISCONNECTED -> connectionState.copy(
                        status = ConnectionStatus.CONNECTING
                    )
                    ConnectionStatus.CONNECTING -> connectionState.copy(
                        status = ConnectionStatus.CONNECTED,
                        peerCount = 3,
                        uptime = "00:05:23",
                        bandwidthUp = "125 KB/s",
                        bandwidthDown = "87 KB/s"
                    )
                    ConnectionStatus.CONNECTED -> connectionState.copy(
                        status = ConnectionStatus.DISCONNECTED,
                        peerCount = 0
                    )
                }
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(8.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (connectionState.status == ConnectionStatus.CONNECTED)
                    MaterialTheme.colorScheme.error
                else
                    MaterialTheme.colorScheme.primary
            )
        ) {
            Text(
                text = if (connectionState.status == ConnectionStatus.CONNECTED)
                    stringResource(R.string.disconnect)
                else
                    stringResource(R.string.connect),
                modifier = Modifier.padding(8.dp)
            )
        }

        // API Dashboard Button
        if (connectionState.status == ConnectionStatus.CONNECTED) {
            OutlinedButton(
                onClick = { /* Open browser to localhost:8080 */ },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(Icons.Filled.OpenInBrowser, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(stringResource(R.string.open_api_dashboard))
            }
        }
    }
}

@Composable
fun StatCard(
    modifier: Modifier = Modifier,
    label: String,
    value: String
) {
    Card(modifier = modifier) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
