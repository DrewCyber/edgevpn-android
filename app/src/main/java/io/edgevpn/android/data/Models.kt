package io.edgevpn.android.data

enum class ConnectionStatus {
    DISCONNECTED,
    CONNECTING,
    CONNECTED
}

data class ConnectionState(
    val status: ConnectionStatus = ConnectionStatus.DISCONNECTED,
    val peerCount: Int = 0,
    val uptime: String = "00:00:00",
    val bandwidthUp: String = "0 KB/s",
    val bandwidthDown: String = "0 KB/s",
    val vpnEnabled: Boolean = false,
    val portForwardingEnabled: Boolean = false
)

data class ServiceConfig(
    val id: String,
    val name: String,
    val address: String,
    val localAddress: String? = null,
    val isExpose: Boolean = true,
    val isActive: Boolean = false
)

data class Profile(
    val id: Long = 0,
    val name: String,
    val token: String = "",
    val vpnAddress: String = "10.1.0.1/24",
    val interfaceName: String = "edgevpn0",
    val vpnEnabled: Boolean = false,
    val portForwardingEnabled: Boolean = false
)
