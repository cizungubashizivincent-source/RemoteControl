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
            val prefs = getSharedPreferences("config", MODE_PRIVATE)
            val server = prefs.getString("server", "") ?: ""
            val port = prefs.getString("port", "3000") ?: "3000"
            agentClient = AgentClient(this, server, port, CommandHandler(this))
            AgentProvider.register(agentClient!!)
            agentClient?.connect()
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
                "Agent Remote Control",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Service de contrôle à distance actif"
            }
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    private fun buildNotification(): Notification {
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("🎯 Agent actif")
            .setContentText("Connexion au serveur en cours…")
            .setSmallIcon(android.R.drawable.ic_menu_view)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setOngoing(true)
            .build()
    }
}