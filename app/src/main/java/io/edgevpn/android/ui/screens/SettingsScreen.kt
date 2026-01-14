package io.edgevpn.android.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.edgevpn.android.R
import io.edgevpn.android.data.Profile

@Composable
fun SettingsScreen() {
    val profiles = remember {
        mutableStateListOf(
            Profile(
                id = 1,
                name = "Home Network",
                token = "mock_token_123",
                vpnEnabled = true,
                portForwardingEnabled = true
            ),
            Profile(
                id = 2,
                name = "Office VPN",
                token = "mock_token_456",
                vpnAddress = "10.2.0.1/24",
                vpnEnabled = true,
                portForwardingEnabled = false
            )
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = stringResource(R.string.profiles),
                style = MaterialTheme.typography.headlineSmall
            )
        }
        
        items(profiles) { profile ->
            ProfileCard(profile = profile)
        }
        
        item {
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = stringResource(R.string.about),
                style = MaterialTheme.typography.headlineSmall
            )
        }
        
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = "${stringResource(R.string.version)}: ${stringResource(R.string.app_version)}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun ProfileCard(profile: Profile) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = profile.name,
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = profile.vpnAddress,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (profile.vpnEnabled) {
                    AssistChip(
                        onClick = { },
                        label = { Text("VPN") },
                        leadingIcon = {
                            Icon(
                                Icons.Filled.Shield,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    )
                }
                if (profile.portForwardingEnabled) {
                    AssistChip(
                        onClick = { },
                        label = { Text("Port Forward") },
                        leadingIcon = {
                            Icon(
                                Icons.Filled.SwapHoriz,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    )
                }
            }
        }
    }
}
