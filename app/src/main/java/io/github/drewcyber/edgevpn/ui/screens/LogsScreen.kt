package io.github.drewcyber.edgevpn.ui.screens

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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.collectAsState
import io.github.drewcyber.edgevpn.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LogsScreen() {
    var selectedLogLevel by remember { mutableStateOf("Info") }
    var expanded by remember { mutableStateOf(false) }
    val logLevels = listOf("Debug", "Info", "Warn", "Error")
    
    val logs by io.github.drewcyber.edgevpn.logging.LogStore.logs.collectAsState()
    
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
                    io.github.drewcyber.edgevpn.logging.LogStore.clear()
                },
                modifier = Modifier.testTag("clearLogsButton")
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
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("logsContent")
                )
            }
        }
    }
}
