package com.remotecontrol.agent

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.remotecontrol.agent.core.Config
import com.remotecontrol.agent.service.ConnectionService

/**
 * Activité de démarrage transparente.
 * Lance l'agent en arrière-plan puis se ferme immédiatement.
 * Utilisée pour le démarrage automatique au boot (mode invisible).
 */
class SplashActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Démarre l'agent en arrière-plan
        val intent = Intent(this, ConnectionService::class.java)
        startForegroundService(intent)

        // Se ferme immédiatement (invisible)
        finish()
    }
}