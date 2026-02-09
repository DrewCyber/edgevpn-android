package io.github.drewcyber.edgevpn.data

enum class ConnectionStatus {
    DISCONNECTED,
    CONNECTING,
    CONNECTED,
    ERROR
}

enum class NetworkType {
    WIFI,
    MOBILE,
    ANY
}

enum class PowerState {
    BATTERY,
    CHARGING,
    ANY
}

data class ConnectionState(
    val status: ConnectionStatus = ConnectionStatus.DISCONNECTED,
    val peerCount: Int = 0,
    val uptime: String = "00:00:00",
    val bandwidthUp: String = "0 KB/s",
    val bandwidthDown: String = "0 KB/s",
    val totalUp: String = "0 MB",
    val totalDown: String = "0 MB",
    val activeConfigProfile: ConfigProfile? = null,
    val activeAdvancedProfile: AdvancedProfile? = null
)

data class ServiceConfig(
    val id: String,
    val name: String,
    val address: String,
    val localAddress: String? = null,
    val isExpose: Boolean = true,
    val isActive: Boolean = false
)

// Network Profile - Network-specific profile with Main parameters
data class ConfigProfile(
    val id: Long = 0,
    val name: String,
    val token: String = "",
    val tokenHash: String = "",
    
    // Connection modes
    val enableVpn: Boolean = false,
    val enablePortForwarding: Boolean = true,
    
    // Main parameters
    val vpnAddress: String = "10.1.0.1/24",
    val enableApi: Boolean = false,
    val apiListenAddress: String = "127.0.0.1:8080",
    val dnsAddress: String? = null,
    val dnsForwarding: Boolean = true,
    val dnsForwardServers: List<String> = listOf("8.8.8.8:53", "1.1.1.1:53"),
    val enableEgress: Boolean = false,
    val routerNode: String? = null,
    
    // Services
    val services: List<ServiceConfig> = emptyList(),
    
    // Metadata
    val createdAt: Long = System.currentTimeMillis(),
    val lastConnectedAt: Long? = null,
    val lastModifiedAt: Long = System.currentTimeMillis()
)

// Advanced Profile - Performance profile with Advanced parameters
data class AdvancedProfile(
    val id: Long = 0,
    val name: String,
    
    // Profile mapping
    val networkType: NetworkType = NetworkType.ANY,
    val powerState: PowerState = PowerState.ANY,
    val isDefault: Boolean = false,
    val priority: Int = 0,
    
    // Discovery settings
    val enableMdns: Boolean = true,
    val enableDht: Boolean = true,
    val dhtInterval: Int = 720,
    val discoveryInterval: Int = 720,
    val bootstrapPeers: List<String> = emptyList(),
    
    // Network behavior
    val enableDhcp: Boolean = false,
    val transientConn: Boolean = false,
    val enableAutorelay: Boolean = true,
    val autorelayInterval: String = "5m",
    val enableHolepunch: Boolean = true,
    val enableNatService: Boolean = true,
    val enableNatMap: Boolean = true,
    val lowProfile: Boolean = true,
    val timeout: String = "15s",
    val mtu: Int = 1200,
    val packetMtu: Int = 1420,
    
    // Ledger
    val ledgerAnnounceInterval: Int = 10,
    val ledgerSyncInterval: Int = 10,
    
    // Connection limits
    val maxConnections: Int = 0,
    val connectionHighWater: Int = 0,
    val connectionLowWater: Int = 0,
    
    // Logging
    val logLevel: String = "info",
    val libp2pLogLevel: String = "fatal",
    
    // Metadata
    val createdAt: Long = System.currentTimeMillis(),
    val lastModifiedAt: Long = System.currentTimeMillis()
)

// Helper data class for profile selection
data class ProfileSelectionContext(
    val currentNetworkType: NetworkType,
    val currentPowerState: PowerState,
    val batteryLevel: Int = 0
)
