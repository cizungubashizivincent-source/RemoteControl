package com.remotecontrol.agent.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.remotecontrol.agent.service.ConnectionService

/**
 * Détecte quand l'app est désinstallée et tente de se relancer.
 * Note : Android ne permet pas d'empêcher totalement la désinstallation,
 * mais on peut se relancer automatiquement au prochain boot.
 */
class UninstallReceiver : BroadcastReceiver() {

    companion object {
        private const val TAG = "UninstallReceiver"
    }

    override fun onReceive(context: Context, intent: Intent) {
        Log.d(TAG, "Intent reçu: ${intent.action}")
        
        // Tente de redémarrer le service principal
        try {
            val serviceIntent = Intent(context, ConnectionService::class.java)
            context.startForegroundService(serviceIntent)
            Log.d(TAG, "Service redémarré après détection de désinstallation")
        } catch (e: Exception) {
            Log.e(TAG, "Erreur redémarrage", e)
        }
    }
}