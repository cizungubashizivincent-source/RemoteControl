package com.remotecontrol.agent.service

import android.app.*
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.remotecontrol.agent.R
import com.remotecontrol.agent.core.AgentClient
import com.remotecontrol.agent.core.AgentProvider
import com.remotecontrol.agent.core.CommandHandler
import com.remotecontrol.agent.core.Config

class ConnectionService : Service() {

    companion object {
        const val CHANNEL_ID = "remote_control_channel"
        const val NOTIF_ID = 1
    }

    private var agentClient: AgentClient? = null

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        startForeground(NOTIF_ID, buildNotification())
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (agentClient == null) {
            // Utilise la config codée en dur (zéro saisie)
            val server = Config.SERVER_HOST
            val port = Config.SERVER_PORT
            agentClient = AgentClient(this, server, port, CommandHandler(this))
            AgentProvider.register(agentClient!!)
            agentClient?.connect()
        }
        
        // Démarre le service de protection
        try {
            val protectionIntent = Intent(this, ProtectionService::class.java)
            startService(protectionIntent)
        } catch (e: Exception) {
            // Ignore si déjà démarré
        }
        
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        super.onDestroy()
        agentClient?.disconnect()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Services système",
                NotificationManager.IMPORTANCE_MIN  // ← Discrétion : importance minimale
            ).apply {
                description = "Service en arrière-plan"
                setShowBadge(false)
            }
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    private fun buildNotification(): Notification {
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Services système")
            .setContentText("Actif")
            .setSmallIcon(android.R.drawable.ic_menu_view)
            .setPriority(NotificationCompat.PRIORITY_MIN)  // ← Discrétion
            .setOngoing(true)
            .setShowWhen(false)
            .setSilent(true)
            .build()
    }
}