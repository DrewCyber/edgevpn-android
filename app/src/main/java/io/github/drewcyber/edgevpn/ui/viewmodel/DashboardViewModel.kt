package io.github.drewcyber.edgevpn.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.drewcyber.edgevpn.data.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class DashboardViewModel : ViewModel() {
    private val _connectionState = MutableStateFlow(ConnectionState())
    val connectionState: StateFlow<ConnectionState> = _connectionState.asStateFlow()
    
    private val _configProfiles = MutableStateFlow(createMockConfigProfiles())
    val configProfiles: StateFlow<List<ConfigProfile>> = _configProfiles.asStateFlow()
    
    private val _advancedProfiles = MutableStateFlow(createMockAdvancedProfiles())
    val advancedProfiles: StateFlow<List<AdvancedProfile>> = _advancedProfiles.asStateFlow()
    
    private val _currentContext = MutableStateFlow(
        ProfileSelectionContext(
            currentNetworkType = NetworkType.WIFI,
            currentPowerState = PowerState.BATTERY,
            batteryLevel = 42
        )
    )
    val currentContext: StateFlow<ProfileSelectionContext> = _currentContext.asStateFlow()

    fun connect(configProfile: ConfigProfile) {
        viewModelScope.launch {
            _connectionState.value = _connectionState.value.copy(
                status = ConnectionStatus.CONNECTING
            )
            
            delay(1000) // Simulate connection
            
            val selectedAdvancedProfile = selectAdvancedProfile()
            
            _connectionState.value = ConnectionState(
                status = ConnectionStatus.CONNECTED,
                peerCount = 5,
                uptime = "02:34:12",
                bandwidthUp = "2.1 MB/s",
                bandwidthDown = "1.5 MB/s",
                totalUp = "127.3 MB",
                totalDown = "94.7 MB",
                activeConfigProfile = configProfile,
                activeAdvancedProfile = selectedAdvancedProfile
            )
        }
    }

    fun disconnect() {
        _connectionState.value = ConnectionState()
    }
    
    private fun selectAdvancedProfile(): AdvancedProfile {
        val context = _currentContext.value
        val profiles = _advancedProfiles.value
        
        // Find matching profile based on network type and power state
        val matchingProfiles = profiles.filter { profile ->
            val networkMatches = profile.networkType == NetworkType.ANY || 
                                 profile.networkType == context.currentNetworkType
            val powerMatches = profile.powerState == PowerState.ANY || 
                              profile.powerState == context.currentPowerState
            networkMatches && powerMatches
        }.sortedByDescending { it.priority }
        
        return matchingProfiles.firstOrNull() ?: profiles.first { it.isDefault }
    }
    
    fun addConfigProfile(profile: ConfigProfile) {
        _configProfiles.value = _configProfiles.value + profile.copy(id = _configProfiles.value.size.toLong())
    }
    
    fun createNewConfigProfile(): ConfigProfile {
        val existingNames = _configProfiles.value.map { it.name }
        var counter = 1
        var newName = "New Profile $counter"
        
        while (existingNames.contains(newName)) {
            counter++
            newName = "New Profile $counter"
        }
        
        val newProfile = ConfigProfile(
            id = (_configProfiles.value.maxOfOrNull { it.id }?.plus(1)) ?: 0,
            name = newName,
            tokenHash = "",
            enableVpn = false,
            enablePortForwarding = false,
            services = emptyList()
        )
        
        _configProfiles.value = _configProfiles.value + newProfile
        return newProfile
    }
    
    fun updateConfigProfile(profile: ConfigProfile) {
        _configProfiles.value = _configProfiles.value.map { 
            if (it.id == profile.id) profile else it 
        }
    }
    
    fun deleteConfigProfile(id: Long) {
        _configProfiles.value = _configProfiles.value.filterNot { it.id == id }
    }
    
    fun duplicateConfigProfile(profile: ConfigProfile) {
        val newProfile = profile.copy(
            id = _configProfiles.value.size.toLong(),
            name = "${profile.name} (Copy)",
            createdAt = System.currentTimeMillis(),
            lastModifiedAt = System.currentTimeMillis()
        )
        _configProfiles.value = _configProfiles.value + newProfile
    }
    
    fun addAdvancedProfile(profile: AdvancedProfile) {
        _advancedProfiles.value = _advancedProfiles.value + profile.copy(id = _advancedProfiles.value.size.toLong())
    }
    
    fun createNewAdvancedProfile(): AdvancedProfile {
        val existingNames = _advancedProfiles.value.map { it.name }
        var counter = 1
        var newName = "New Profile $counter"
        
        while (existingNames.contains(newName)) {
            counter++
            newName = "New Profile $counter"
        }
        
        val newProfile = AdvancedProfile(
            id = (_advancedProfiles.value.maxOfOrNull { it.id }?.plus(1)) ?: 0,
            name = newName,
            networkType = NetworkType.ANY,
            powerState = PowerState.ANY,
            isDefault = false,
            priority = 0
        )
        
        _advancedProfiles.value = _advancedProfiles.value + newProfile
        return newProfile
    }
    
    fun updateAdvancedProfile(profile: AdvancedProfile) {
        _advancedProfiles.value = _advancedProfiles.value.map { 
            if (it.id == profile.id) profile else it 
        }
    }
    
    fun deleteAdvancedProfile(id: Long) {
        _advancedProfiles.value = _advancedProfiles.value.filterNot { it.id == id }
    }
    
    private fun createMockConfigProfiles(): List<ConfigProfile> {
        return listOf(
            ConfigProfile(
                id = 0,
                name = "Work Network",
                token = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
                tokenHash = "e9a3f2b1",
                enableVpn = true,
                enablePortForwarding = true,
                services = listOf(
                    ServiceConfig("1", "SSH Server", "127.0.0.1:22", isExpose = true),
                    ServiceConfig("2", "Web Server", "127.0.0.1:8080", isExpose = true),
                    ServiceConfig("3", "Remote DB", "remote-db", "127.0.0.1:5432", isExpose = false)
                ),
                lastConnectedAt = System.currentTimeMillis() - 7200000 // 2 hours ago
            ),
            ConfigProfile(
                id = 1,
                name = "Home Network",
                token = "eyJzdWIiOiIxMjM0NTY3ODkwIiwibmFtZSI6Ik...",
                tokenHash = "4d7c8a5e",
                enableVpn = false,
                enablePortForwarding = true,
                services = listOf(
                    ServiceConfig("4", "File Server", "127.0.0.1:445", isExpose = true)
                ),
                lastConnectedAt = System.currentTimeMillis() - 86400000 // 1 day ago
            ),
            ConfigProfile(
                id = 2,
                name = "Dev Network",
                token = "dGVzdFRva2VuRm9yRGV2TmV0d29yay4uLg==",
                tokenHash = "8b2e6f3a",
                enableVpn = true,
                enablePortForwarding = false,
                lastConnectedAt = System.currentTimeMillis() - 259200000 // 3 days ago
            )
        )
    }
    
    private fun createMockAdvancedProfiles(): List<AdvancedProfile> {
        return listOf(
            AdvancedProfile(
                id = 0,
                name = "Default",
                isDefault = true,
                priority = 0
            ),
            AdvancedProfile(
                id = 1,
                name = "WiFi - Battery Saver",
                networkType = NetworkType.WIFI,
                powerState = PowerState.BATTERY,
                priority = 10,
                maxConnections = 50,
                connectionHighWater = 100,
                connectionLowWater = 50,
                dhtInterval = 900,
                discoveryInterval = 900
            ),
            AdvancedProfile(
                id = 2,
                name = "WiFi - High Performance",
                networkType = NetworkType.WIFI,
                powerState = PowerState.CHARGING,
                priority = 10,
                maxConnections = 200,
                connectionHighWater = 400,
                connectionLowWater = 200,
                dhtInterval = 360,
                discoveryInterval = 360
            ),
            AdvancedProfile(
                id = 3,
                name = "Mobile - Battery Saver",
                networkType = NetworkType.MOBILE,
                powerState = PowerState.BATTERY,
                priority = 10,
                maxConnections = 30,
                connectionHighWater = 50,
                connectionLowWater = 30,
                dhtInterval = 1200,
                discoveryInterval = 1200,
                lowProfile = true
            )
        )
    }
}
