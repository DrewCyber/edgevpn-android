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
import io.edgevpn.android.data.ServiceConfig

@Composable
fun ServicesScreen() {
    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf(
        stringResource(R.string.expose_services),
        stringResource(R.string.connect_services),
        stringResource(R.string.discover_services)
    )
    
    var showAddDialog by remember { mutableStateOf(false) }
    
    val exposedServices = remember {
        mutableStateListOf(
            ServiceConfig(
                id = "1",
                name = "SSH Server",
                address = "192.168.1.100:22",
                isExpose = true,
                isActive = true
            )
        )
    }
    
    val connectedServices = remember {
        mutableStateListOf(
            ServiceConfig(
                id = "2",
                name = "Web Server",
                address = "10.1.0.5:8080",
                localAddress = "127.0.0.1:8080",
                isExpose = false,
                isActive = true
            )
        )
    }
    
    val discoveredServices = remember {
        mutableStateListOf(
            ServiceConfig(
                id = "3",
                name = "File Server",
                address = "10.1.0.3:9000",
                isExpose = true,
                isActive = false
            ),
            ServiceConfig(
                id = "4",
                name = "API Service",
                address = "10.1.0.7:3000",
                isExpose = true,
                isActive = false
            )
        )
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = selectedTab) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = { Text(title) }
                )
            }
        }

        Box(modifier = Modifier.weight(1f)) {
            when (selectedTab) {
                0 -> ServiceList(
                    services = exposedServices,
                    onServiceClick = { },
                    emptyMessage = stringResource(R.string.no_services)
                )
                1 -> ServiceList(
                    services = connectedServices,
                    onServiceClick = { },
                    emptyMessage = stringResource(R.string.no_services)
                )
                2 -> ServiceList(
                    services = discoveredServices,
                    onServiceClick = { },
                    emptyMessage = stringResource(R.string.no_services)
                )
            }

            FloatingActionButton(
                onClick = { showAddDialog = true },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp)
            ) {
                Icon(Icons.Filled.Add, contentDescription = stringResource(R.string.add_service))
            }
        }
    }

    if (showAddDialog) {
        AddServiceDialog(
            isExpose = selectedTab == 0,
            onDismiss = { showAddDialog = false },
            onConfirm = { name, address, localAddress ->
                if (selectedTab == 0) {
                    exposedServices.add(
                        ServiceConfig(
                            id = System.currentTimeMillis().toString(),
                            name = name,
                            address = address,
                            isExpose = true,
                            isActive = false
                        )
                    )
                } else {
                    connectedServices.add(
                        ServiceConfig(
                            id = System.currentTimeMillis().toString(),
                            name = name,
                            address = address,
                            localAddress = localAddress,
                            isExpose = false,
                            isActive = false
                        )
                    )
                }
                showAddDialog = false
            }
        )
    }
}

@Composable
fun ServiceList(
    services: List<ServiceConfig>,
    onServiceClick: (ServiceConfig) -> Unit,
    emptyMessage: String
) {
    if (services.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = emptyMessage,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(services) { service ->
                ServiceCard(service = service, onClick = { onServiceClick(service) })
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ServiceCard(
    service: ServiceConfig,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = service.name,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = service.address,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (service.localAddress != null) {
                    Text(
                        text = "Local: ${service.localAddress}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            
            if (service.isActive) {
                Icon(
                    Icons.Filled.CheckCircle,
                    contentDescription = "Active",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
fun AddServiceDialog(
    isExpose: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (String, String, String?) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var localAddress by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (isExpose)
                    stringResource(R.string.expose)
                else
                    stringResource(R.string.connect_to_service)
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(stringResource(R.string.service_name)) },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text(stringResource(R.string.service_address)) },
                    modifier = Modifier.fillMaxWidth()
                )
                if (!isExpose) {
                    OutlinedTextField(
                        value = localAddress,
                        onValueChange = { localAddress = it },
                        label = { Text(stringResource(R.string.local_address)) },
                        placeholder = { Text("127.0.0.1:8080") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (name.isNotBlank() && address.isNotBlank()) {
                        onConfirm(name, address, localAddress.ifBlank { null })
                    }
                }
            ) {
                Text(stringResource(R.string.save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
        }
    )
}
