package io.edgevpn.android.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import io.edgevpn.android.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LogsScreen() {
    var selectedLogLevel by remember { mutableStateOf("Info") }
    var expanded by remember { mutableStateOf(false) }
    val logLevels = listOf("Debug", "Info", "Warn", "Error")
    
    // Sample logs - in real implementation, this would come from actual log data
    var logs by remember { mutableStateOf(generateSampleLogs()) }
    
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top row with dropdown and buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Log Level Dropdown
            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = it },
                modifier = Modifier.weight(1f)
            ) {
                OutlinedTextField(
                    value = selectedLogLevel,
                    onValueChange = {},
                    readOnly = true,
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                    modifier = Modifier.menuAnchor(),
                    label = { Text("Log Level") }
                )
                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    logLevels.forEach { level ->
                        DropdownMenuItem(
                            text = { Text(level) },
                            onClick = {
                                selectedLogLevel = level
                                expanded = false
                            }
                        )
                    }
                }
            }
            
            // Share button
            FilledIconButton(
                onClick = { /* Share logs */ }
            ) {
                Icon(Icons.Filled.Share, contentDescription = "Share")
            }
            
            // Clear button
            OutlinedIconButton(
                onClick = { 
                    logs = ""
                }
            ) {
                Icon(Icons.Filled.DeleteSweep, contentDescription = "Clear")
            }
        }

        // Log display area
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(8.dp)
            ) {
                Text(
                    text = logs,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = FontFamily.Monospace
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

private fun generateSampleLogs(): String {
    return """
[2026-01-17 10:23:45] INFO: EdgeVPN service starting...
[2026-01-17 10:23:45] INFO: Node ID: 12D3KooWRW4RXSMAh7CTRsTjX7iEjU6DEU8QKJZvFjSosv7zCCeZ
[2026-01-17 10:23:46] INFO: Bootstrapping DHT...
[2026-01-17 10:23:47] INFO: Connected to peer: 12D3KooWBkxBNJ8rUESRt6UPEmfqSJ8LtPbHqgNGKECHnE8FqLpv
[2026-01-17 10:23:48] INFO: VPN interface created: edgevpn0
[2026-01-17 10:23:48] INFO: IP address assigned: 10.1.0.1/24
[2026-01-17 10:23:50] INFO: Network service registered: ssh
[2026-01-17 10:23:51] DEBUG: Peer discovery active
[2026-01-17 10:23:52] INFO: Connected to 3 peers
[2026-01-17 10:24:00] INFO: Service connection established: remote-db
[2026-01-17 10:24:15] WARN: High latency detected: 250ms
[2026-01-17 10:24:20] INFO: Bandwidth: ↓ 125 KB/s ↑ 45 KB/s
    """.trimIndent()
}
