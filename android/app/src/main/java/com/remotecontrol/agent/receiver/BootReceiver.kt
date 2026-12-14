package com.remotecontrol.agent.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.remotecontrol.agent.service.ConnectionService

/**
 * Redémarre automatiquement l'agent après un redémarrage du téléphone.
 */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            val serviceIntent = Intent(context, ConnectionService::class.java)
            context.startForegroundService(serviceIntent)
        }
    }
}