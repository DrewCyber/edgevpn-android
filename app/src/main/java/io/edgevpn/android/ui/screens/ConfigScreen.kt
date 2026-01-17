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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import io.edgevpn.android.R
import io.edgevpn.android.data.ConfigProfile
import io.edgevpn.android.ui.viewmodel.DashboardViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConfigurationScreen() {
    val viewModel: DashboardViewModel = viewModel()
    val profiles by viewModel.configProfiles.collectAsState()
    var selectedProfileId by remember { mutableStateOf<Long?>(null) }
    var expanded by remember { mutableStateOf(false) }
    
    // Select first profile by default
    LaunchedEffect(profiles) {
        if (selectedProfileId == null && profiles.isNotEmpty()) {
            selectedProfileId = profiles.first().id
        }
    }
    
    val selectedProfile = profiles.find { it.id == selectedProfileId }
    
    // Editable state for selected profile
    var editedProfile by remember(selectedProfile) {
        mutableStateOf(selectedProfile ?: ConfigProfile(
            id = 0L,
            name = "",
            tokenHash = ""
        ))
    }
    
    LaunchedEffect(selectedProfile) {
        selectedProfile?.let { editedProfile = it }
    }
    
    var vpnEnabled by remember { mutableStateOf(false) }
    var vpnAddress by remember { mutableStateOf("10.1.0.1/24") }
    var portForwardingEnabled by remember { mutableStateOf(true) }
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

        // Profile selector with delete button
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = it },
                modifier = Modifier.weight(1f)
            ) {
                OutlinedTextField(
                    value = selectedProfile?.name ?: "Select Profile",
                    onValueChange = {},
                    readOnly = true,
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                    modifier = Modifier
                        .menuAnchor()
                        .fillMaxWidth(),
                    label = { Text("Network profile") }
                )
                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    profiles.forEach { profile ->
                        DropdownMenuItem(
                            text = { Text(profile.name) },
                            onClick = {
                                selectedProfileId = profile.id
                                expanded = false
                            }
                        )
                    }
                    Divider()
                    DropdownMenuItem(
                        text = {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = null)
                                Text("New Profile")
                            }
                        },
                        onClick = {
                            val newProfile = viewModel.createNewConfigProfile()
                            selectedProfileId = newProfile.id
                            expanded = false
                        }
                    )
                }
            }
            
            // Delete button
            IconButton(
                onClick = {
                    selectedProfile?.let {
                        viewModel.deleteConfigProfile(it.id)
                        selectedProfileId = profiles.firstOrNull { p -> p.id != it.id }?.id
                    }
                },
                enabled = selectedProfile != null
            ) {
                Icon(Icons.Filled.Delete, contentDescription = "Delete Profile")
            }
        }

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
                onClick = { /* Save profile */ },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 16.dp)
            ) {
                Text(stringResource(R.string.save_profile))
            }
        }
    }
}
