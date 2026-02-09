package io.github.drewcyber.edgevpn.vpn

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.net.VpnService
import android.os.Build
import android.os.IBinder
import android.os.Binder
import android.os.ParcelFileDescriptor
import androidx.core.app.NotificationCompat
import java.util.concurrent.CountDownLatch
import io.github.drewcyber.edgevpn.MainActivity
import io.github.drewcyber.edgevpn.R
import io.github.drewcyber.edgevpn.data.ConfigPreferences
import io.github.drewcyber.edgevpn.logging.LogStore
import io.github.drewcyber.edgevpn.logging.EdgeVPNLogListener
import mobile.Mobile

class EdgeVPNService : VpnService() {
    private var vpnInterface: ParcelFileDescriptor? = null
    private val logListener = EdgeVPNLogListener()
    private var vpnThread: Thread? = null
    private var stopLatch: CountDownLatch? = null
    private val binder = LocalBinder()
    
    inner class LocalBinder : Binder() {
        fun getService(): EdgeVPNService = this@EdgeVPNService
    }
    
    companion object {
        private const val NOTIFICATION_ID = 1
        private const val CHANNEL_ID = "EdgeVPN_Channel"
    }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        // Set up log listener for EdgeVPN native library
        Mobile.setLogListener(logListener)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        return when (intent?.action) {
            "START_VPN" -> {
                val token = intent.getStringExtra("token") ?: ""
                val dhcp = intent.getBooleanExtra("dhcp", false)
                val api = intent.getBooleanExtra("api", false)
                val dataDir = intent.getStringExtra("dataDir") ?: ""
                
                LogStore.append("EdgeVPNService received - API: $api")
                
                // Start as foreground service
                startForeground(NOTIFICATION_ID, createNotification("EdgeVPN Connected", "VPN is active"))
                
                startVPN(token, dhcp, api, dataDir)
                START_STICKY
            }
            "STOP_VPN" -> {
                stopVPN()
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
                START_NOT_STICKY
            }
            else -> START_NOT_STICKY
        }
    }
    
    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "EdgeVPN Service",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "EdgeVPN connection status"
                setShowBadge(false)
            }
            
            val notificationManager = getSystemService(NotificationManager::class.java)
            notificationManager.createNotificationChannel(channel)
        }
    }
    
    private fun createNotification(title: String, message: String): Notification {
        val intent = Intent(this, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        
        val builder = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle(title)
            .setContentText(message)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
        
        builder.setContentIntent(pendingIntent)
        
        return builder.build()
    }

    private fun startVPN(token: String, dhcp: Boolean, api: Boolean, dataDir: String) {
        try {
            val builder = Builder()
            
            LogStore.append("Starting VPN with API=$api")
            
            // Use configured VPN address from preferences
            val configPrefs = ConfigPreferences(this)
            val vpnAddress = configPrefs.getVpnAddress()
            
            LogStore.append("Using VPN address: $vpnAddress/24")
            builder.addAddress(vpnAddress, 24)
            
        // Note: We only route private traffic (10.1.0.0/24) through VPN
        // DNS should use the default network, not VPN DNS servers
        // This allows internet connectivity to work normally
            builder.addRoute("10.1.0.0", 24)
            
            // Use the active network (WiFi/cellular) for traffic not matching our routes
            builder.setUnderlyingNetworks(null)
            
            builder.setSession("EdgeVPN")
            builder.setMtu(1200)
            
            vpnInterface = builder.establish()
            
            val iface = vpnInterface
            if (iface != null) {
                val fd = iface.fd
                LogStore.append("Starting EdgeVPN with token...")
                
                // Create latch to keep service alive until stop() is called
                stopLatch = CountDownLatch(1)
                
                // Start EdgeVPN in a background thread
                vpnThread = Thread({
                    try {
                        // Call EdgeVPN mobile binding to start the VPN
                        // DHCP is disabled - we use configured static IP address
                        val dataDirPath = if (dataDir.isNotBlank()) dataDir else filesDir.absolutePath
                        val addressCIDR = "$vpnAddress/24"
                        Mobile.start(token, false, api, fd.toLong(), dataDirPath, addressCIDR)
                        
                        LogStore.append("EdgeVPN started, waiting for stop...")
                        
                        // Block this thread until stop() is called
                        stopLatch?.await()
                        
                        LogStore.append("EdgeVPN stop requested")
                    } catch (e: InterruptedException) {
                        LogStore.append("VPN thread interrupted")
                    } catch (e: Exception) {
                        LogStore.append("ERROR in VPN thread: ${e.message}")
                    }
                }, "EdgeVPN-Worker")
                vpnThread?.start()
            } else {
                LogStore.append("ERROR: Failed to establish VPN interface")
                EdgeVPNManager.stop()
            }
        } catch (e: Exception) {
            LogStore.append("ERROR: Failed to start VPN: ${e.message}")
            EdgeVPNManager.stop()
        }
    }

    private fun stopVPN() {
        try {
            // Signal the worker thread to stop
            stopLatch?.countDown()
            stopLatch = null
            
            // Stop EdgeVPN native library
            Mobile.stop()
            LogStore.append("EdgeVPN stopped")
            
            vpnThread?.interrupt()
            vpnThread?.join(1000) // Wait up to 1 second
            vpnThread = null
            
            vpnInterface?.close()
            vpnInterface = null
        } catch (e: Exception) {
            LogStore.append("ERROR: Failed to close VPN: ${e.message}")
        } finally {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                stopForeground(STOP_FOREGROUND_REMOVE)
            } else {
                @Suppress("DEPRECATION")
                stopForeground(true)
            }
        }
    }

    override fun onDestroy() {
        stopVPN()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder = binder
}
