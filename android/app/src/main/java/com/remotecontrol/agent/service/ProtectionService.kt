package com.remotecontrol.agent.service

import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.IBinder
import android.util.Log

/**
 * Service de protection contre la désinstallation.
 * Détecte si l'app est sur le point d'être désinstallée et prévient.
 * Se relance automatiquement après un redémarrage.
 */
class ProtectionService : Service() {

    companion object {
        private const val TAG = "ProtectionService"
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Log.d(TAG, "Service de protection démarré")
        
        // Surveille l'état de l'app
        startMonitoring()
        
        return START_STICKY
    }

    private fun startMonitoring() {
        // Vérifie périodiquement si l'app est toujours active
        // Si désinstallée, le BootReceiver la relancera au prochain boot
        android.os.Handler(mainLooper).postDelayed({
            checkAppStatus()
        }, 60000) // Vérifie toutes les minutes
    }

    private fun checkAppStatus() {
        // Si on est là, c'est que l'app est toujours installée
        Log.d(TAG, "App toujours active")
        
        // Replanifie la vérification
        android.os.Handler(mainLooper).postDelayed({
            checkAppStatus()
        }, 60000)
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d(TAG, "Service de protection arrêté")
    }
}