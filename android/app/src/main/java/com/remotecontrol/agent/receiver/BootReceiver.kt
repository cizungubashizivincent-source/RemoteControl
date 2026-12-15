package com.remotecontrol.agent.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.remotecontrol.agent.core.Config
import com.remotecontrol.agent.service.ConnectionService

/**
 * Redémarre automatiquement l'agent après un redémarrage du téléphone.
 * Mode invisible : lance le service en arrière-plan sans écran visible.
 */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED && Config.AUTO_START_ON_BOOT) {
            val serviceIntent = Intent(context, ConnectionService::class.java)
            context.startForegroundService(serviceIntent)
        }
    }
}