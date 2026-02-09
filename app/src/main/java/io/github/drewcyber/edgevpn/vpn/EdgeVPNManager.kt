package io.github.drewcyber.edgevpn.vpn

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.net.VpnService
import android.os.Build
import android.os.IBinder
import io.github.drewcyber.edgevpn.logging.LogStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

object EdgeVPNManager {
    private val _connectionState = MutableStateFlow(ConnectionState.DISCONNECTED)
    val connectionState: StateFlow<ConnectionState> = _connectionState.asStateFlow()
    
    private var appContext: Context? = null
    private var vpnPermissionLauncher: ((Intent) -> Unit)? = null
    private var boundService: EdgeVPNService? = null
    private var serviceConnection: ServiceConnection? = null
    
    // Store pending connection parameters
    private var pendingToken: String? = null
    private var pendingDhcp: Boolean = false
    private var pendingApi: Boolean = false
    private var pendingDataDir: String = ""

    var isConnected: Boolean = false
        private set

    fun initialize(context: Context, permissionLauncher: ((Intent) -> Unit)? = null) {
        appContext = context.applicationContext
        vpnPermissionLauncher = permissionLauncher
    }

    fun start(token: String, dhcp: Boolean, api: Boolean, dataDir: String, tunFd: Int = -1): Boolean {
        return try {
            // Check VPN permission first
            val prepareIntent = VpnService.prepare(appContext)
            if (prepareIntent != null && vpnPermissionLauncher != null) {
                // Permission not granted, store parameters and request permission
                pendingToken = token
                pendingDhcp = dhcp
                pendingApi = api
                pendingDataDir = dataDir
                vpnPermissionLauncher?.invoke(prepareIntent)
                _connectionState.value = ConnectionState.CONNECTING
                LogStore.append("[${System.currentTimeMillis()}] INFO: Requesting VPN permission")
                return true
            } else if (prepareIntent != null) {
                // Permission needed but no launcher available (e.g., in tests)
                _connectionState.value = ConnectionState.ERROR
                LogStore.append("[${System.currentTimeMillis()}] ERROR: VPN permission required but launcher not available")
                return false
            }
            
            // Permission already granted, start VPN
            startVpnService(token, dhcp, api, dataDir)
            true
        } catch (e: Exception) {
            isConnected = false
            _connectionState.value = ConnectionState.ERROR
            LogStore.append("[${System.currentTimeMillis()}] ERROR: Failed to start EdgeVPN: ${e.message}")
            false
        }
    }
    
    fun onVpnPermissionGranted() {
        // Permission granted, start VPN with pending parameters
        pendingToken?.let { token ->
            startVpnService(token, pendingDhcp, pendingApi, pendingDataDir)
        }
        clearPendingParams()
    }
    
    fun onVpnPermissionDenied() {
        _connectionState.value = ConnectionState.ERROR
        LogStore.append("[${System.currentTimeMillis()}] ERROR: VPN permission denied")
        clearPendingParams()
    }
    
    private fun clearPendingParams() {
        pendingToken = null
        pendingDhcp = false
        pendingApi = false
        pendingDataDir = ""
    }
    
    private fun startVpnService(token: String, dhcp: Boolean, api: Boolean, dataDir: String) {
        _connectionState.value = ConnectionState.CONNECTING
        
        // Bind to VPN service to keep it alive
        appContext?.let { context ->
            val intent = Intent(context, EdgeVPNService::class.java).apply {
                action = "START_VPN"
                putExtra("token", token)
                putExtra("dhcp", dhcp)
                putExtra("api", api)
                putExtra("dataDir", dataDir)
            }
            
            val connection = object : ServiceConnection {
                override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
                    val binder = service as? EdgeVPNService.LocalBinder
                    boundService = binder?.getService()
                    isConnected = true
                    _connectionState.value = ConnectionState.CONNECTED
                    LogStore.append("[${System.currentTimeMillis()}] INFO: EdgeVPN Service bound - Token: ${token.take(8)}..., DHCP: $dhcp, API: $api")
                }
                
                override fun onServiceDisconnected(name: ComponentName?) {
                    boundService = null
                    isConnected = false
                    _connectionState.value = ConnectionState.DISCONNECTED
                    LogStore.append("[${System.currentTimeMillis()}] INFO: EdgeVPN Service disconnected")
                }
            }
            
            serviceConnection = connection
            
            // Start and bind to service
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
            context.bindService(intent, connection, Context.BIND_AUTO_CREATE)
        }
    }

    fun stop() {
        try {
            // Unbind from service
            serviceConnection?.let { connection ->
                appContext?.unbindService(connection)
                serviceConnection = null
            }
            boundService = null
            
            appContext?.let { context ->
                CoroutineScope(Dispatchers.Default).launch {
                    try {
                        val intent = Intent(context, EdgeVPNService::class.java).apply {
                            action = "STOP_VPN"
                        }
                        // Send STOP_VPN action to the service
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                            context.startForegroundService(intent)
                        } else {
                            context.startService(intent)
                        }
                        
                        // Wait a bit for service to process stop command
                        kotlinx.coroutines.delay(500)
                        
                        isConnected = false
                        _connectionState.value = ConnectionState.DISCONNECTED
                        LogStore.append("[${System.currentTimeMillis()}] INFO: EdgeVPN Stopped")
                    } catch (e: Exception) {
                        LogStore.append("[${System.currentTimeMillis()}] ERROR: Failed to stop EdgeVPN: ${e.message}")
                    }
                }
            }
        } catch (e: Exception) {
            LogStore.append("[${System.currentTimeMillis()}] ERROR: Failed to stop EdgeVPN: ${e.message}")
        }
    }
}

enum class ConnectionState {
    DISCONNECTED,
    CONNECTING,
    CONNECTED,
    ERROR
}
