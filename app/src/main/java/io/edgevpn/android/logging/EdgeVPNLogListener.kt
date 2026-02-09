package io.edgevpn.android.logging

import mobile.LogListener
import io.edgevpn.android.logging.LogStore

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
