package com.remotecontrol.agent

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity

/**
 * Écran leurre (fausse app météo) pour la discrétion.
 * Quand la cible ouvre l'app, elle voit une fausse page météo
 * pendant que l'agent tourne en arrière-plan.
 */
class DecoyActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_decoy)
    }
}