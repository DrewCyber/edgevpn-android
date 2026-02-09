package io.github.drewcyber.edgevpn.data

import android.content.Context
import android.content.SharedPreferences

class ConfigPreferences(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences(
        "edgevpn_config",
        Context.MODE_PRIVATE
    )

    companion object {
        private const val KEY_NETWORK_TOKEN = "network_token"
        private const val KEY_DHCP_ENABLED = "dhcp_enabled"
        private const val KEY_API_ENABLED = "api_enabled"
        private const val KEY_VPN_ADDRESS = "vpn_address"
    }

    fun saveNetworkToken(token: String) {
        prefs.edit().putString(KEY_NETWORK_TOKEN, token).apply()
    }

    fun getNetworkToken(): String {
        return prefs.getString(KEY_NETWORK_TOKEN, "") ?: ""
    }

    fun saveDhcpEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_DHCP_ENABLED, enabled).apply()
    }

    fun getDhcpEnabled(): Boolean {
        return prefs.getBoolean(KEY_DHCP_ENABLED, false)
    }

    fun saveApiEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_API_ENABLED, enabled).apply()
    }

    fun getApiEnabled(): Boolean {
        return prefs.getBoolean(KEY_API_ENABLED, false)
    }
    
    fun saveVpnAddress(address: String) {
        prefs.edit().putString(KEY_VPN_ADDRESS, address).apply()
    }
    
    fun getVpnAddress(): String {
        // Default to 10.1.0.2 if not set
        val stored = prefs.getString(KEY_VPN_ADDRESS, "") ?: ""
        if (stored.isEmpty()) {
            // Generate random IP in 10.1.0.2-254 range on first use
            val randomOctet = (2..254).random()
            val defaultAddress = "10.1.0.$randomOctet"
            saveVpnAddress(defaultAddress)
            return defaultAddress
        }
        return stored
    }
}
