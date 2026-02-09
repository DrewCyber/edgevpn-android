package io.github.drewcyber.edgevpn.logging

import mobile.LogListener
import io.github.drewcyber.edgevpn.logging.LogStore

/**
 * Bridge between EdgeVPN's Go mobile bindings and Android LogStore
 */
class EdgeVPNLogListener : LogListener {
    override fun onLog(line: String?) {
        if (!line.isNullOrBlank()) {
            LogStore.append(line)
        }
    }
}
