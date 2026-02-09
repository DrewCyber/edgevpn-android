package io.github.drewcyber.edgevpn.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.ui.unit.dp
import io.github.drewcyber.edgevpn.R

@Composable
fun AdvancedSettingsScreen() {
    val scrollState = rememberScrollState()
    
    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(16.dp)
                .padding(bottom = 80.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = stringResource(R.string.advanced_settings),
                style = MaterialTheme.typography.headlineSmall
            )
            
            // Manual Parameters - moved to top and expanded by default
            ExpandableSection(title = "Manual Parameters", initiallyExpanded = true) {
                OutlinedTextField(
                    value = "",
                    onValueChange = {},
                    label = { Text("Custom CLI parameters") },
                    placeholder = { Text("e.g., --max-connections=500 --timeout=30") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3
                )
                
                Text(
                    text = "Advanced: Enter CLI parameters directly. These will override other settings.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                
                Button(
                    onClick = { /* Validate parameters */ },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.Check, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Parse & Validate")
                }
            }
            // Connection Settings
            ExpandableSection(title = "Connection Settings") {
                OutlinedTextField(
                    value = "edgevpn0",
                    onValueChange = {},
                    label = { Text("Interface name") },
                    modifier = Modifier.fillMaxWidth()
                )
                
                OutlinedTextField(
                    value = "1420",
                    onValueChange = {},
                    label = { Text("MTU") },
                    modifier = Modifier.fillMaxWidth()
                )
                
                OutlinedTextField(
                    value = "15",
                    onValueChange = {},
                    label = { Text("Timeout (seconds)") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            
            // Discovery
            ExpandableSection(title = "Discovery") {
                var mdnsEnabled by remember { mutableStateOf(true) }
                var dhtEnabled by remember { mutableStateOf(true) }
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Enable mDNS")
                    Switch(checked = mdnsEnabled, onCheckedChange = { mdnsEnabled = it })
                }
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Enable DHT")
                    Switch(checked = dhtEnabled, onCheckedChange = { dhtEnabled = it })
                }
                
                OutlinedTextField(
                    value = "30",
                    onValueChange = {},
                    label = { Text("Discovery interval (seconds)") },
                    modifier = Modifier.fillMaxWidth()
                )
                
                OutlinedTextField(
                    value = "",
                    onValueChange = {},
                    label = { Text("Bootstrap peers") },
                    placeholder = { Text("Comma-separated multiaddrs") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2
                )
            }
            
            // Network Behavior
            ExpandableSection(title = "Network Behavior") {
                var natEnabled by remember { mutableStateOf(true) }
                var holepunchEnabled by remember { mutableStateOf(true) }
                var relayEnabled by remember { mutableStateOf(false) }
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Low-level NAT")
                    Switch(checked = natEnabled, onCheckedChange = { natEnabled = it })
                }
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("NAT holepunch")
                    Switch(checked = holepunchEnabled, onCheckedChange = { holepunchEnabled = it })
                }
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Enable relay")
                    Switch(checked = relayEnabled, onCheckedChange = { relayEnabled = it })
                }
                
                OutlinedTextField(
                    value = "500",
                    onValueChange = {},
                    label = { Text("Max connections") },
                    modifier = Modifier.fillMaxWidth()
                )
                
                OutlinedTextField(
                    value = "150",
                    onValueChange = {},
                    label = { Text("Low watermark") },
                    modifier = Modifier.fillMaxWidth()
                )
                
                OutlinedTextField(
                    value = "300",
                    onValueChange = {},
                    label = { Text("High watermark") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            
            // Security
            ExpandableSection(title = "Security") {
                var peerGateEnabled by remember { mutableStateOf(false) }
                var peerGuardianEnabled by remember { mutableStateOf(false) }
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Enable peer gating")
                    Switch(checked = peerGateEnabled, onCheckedChange = { peerGateEnabled = it })
                }
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Enable peer guardian")
                    Switch(checked = peerGuardianEnabled, onCheckedChange = { peerGuardianEnabled = it })
                }
                
                OutlinedTextField(
                    value = "",
                    onValueChange = {},
                    label = { Text("Whitelist") },
                    placeholder = { Text("Comma-separated peer IDs") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2
                )
                
                OutlinedTextField(
                    value = "",
                    onValueChange = {},
                    label = { Text("Blacklist") },
                    placeholder = { Text("Comma-separated peer IDs") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2
                )
            }
            
            // Advanced
            ExpandableSection(title = "Advanced") {
                var ledgerEnabled by remember { mutableStateOf(false) }
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Enable ledger")
                    Switch(checked = ledgerEnabled, onCheckedChange = { ledgerEnabled = it })
                }
                
                OutlinedTextField(
                    value = "120",
                    onValueChange = {},
                    label = { Text("Ledger sync interval (seconds)") },
                    modifier = Modifier.fillMaxWidth()
                )
                
                OutlinedTextField(
                    value = "30",
                    onValueChange = {},
                    label = { Text("Alive interval (seconds)") },
                    modifier = Modifier.fillMaxWidth()
                )
                
                OutlinedTextField(
                    value = "info",
                    onValueChange = {},
                    label = { Text("Log level") },
                    placeholder = { Text("debug, info, warn, error") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            
            // DNS Settings
            ExpandableSection(title = "DNS Settings") {
                var dnsEnabled by remember { mutableStateOf(false) }
                var dnsForwardingEnabled by remember { mutableStateOf(true) }
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Enable DNS")
                    Switch(checked = dnsEnabled, onCheckedChange = { dnsEnabled = it })
                }
                
                AnimatedVisibility(visible = dnsEnabled) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = "127.0.0.1:9999",
                            onValueChange = {},
                            label = { Text("DNS address") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Enable DNS forwarding")
                            Switch(checked = dnsForwardingEnabled, onCheckedChange = { dnsForwardingEnabled = it })
                        }
                        
                        OutlinedTextField(
                            value = "8.8.8.8:53,1.1.1.1:53",
                            onValueChange = {},
                            label = { Text("Forward servers") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        
                        OutlinedTextField(
                            value = "200",
                            onValueChange = {},
                            label = { Text("DNS cache size") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
        
        // Floating buttons with gradient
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
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { /* Reset to defaults */ },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Reset")
                }
                
                Button(
                    onClick = { /* Save and apply */ },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Save")
                }
            }
        }
    }
}

@Composable
fun ExpandableSection(
    title: String,
    initiallyExpanded: Boolean = true,
    content: @Composable ColumnScope.() -> Unit
) {
    var expanded by remember { mutableStateOf(initiallyExpanded) }
    
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium
                )
                IconButton(onClick = { expanded = !expanded }) {
                    Icon(
                        imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                        contentDescription = if (expanded) "Collapse" else "Expand"
                    )
                }
            }
            
            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier.padding(top = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    content()
                }
            }
        }
    }
}
