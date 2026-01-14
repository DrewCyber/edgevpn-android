package io.edgevpn.android.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.edgevpn.android.data.ConnectionState
import io.edgevpn.android.data.ConnectionStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class DashboardViewModel : ViewModel() {
    private val _connectionState = MutableStateFlow(ConnectionState())
    val connectionState: StateFlow<ConnectionState> = _connectionState.asStateFlow()

    fun connect() {
        _connectionState.value = _connectionState.value.copy(
            status = ConnectionStatus.CONNECTING
        )
        
        // Mock connection
        _connectionState.value = _connectionState.value.copy(
            status = ConnectionStatus.CONNECTED,
            peerCount = 3,
            uptime = "00:05:23",
            bandwidthUp = "125 KB/s",
            bandwidthDown = "87 KB/s"
        )
    }

    fun disconnect() {
        _connectionState.value = ConnectionState()
    }
}
