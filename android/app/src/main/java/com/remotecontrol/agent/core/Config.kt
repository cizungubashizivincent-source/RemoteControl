package com.remotecontrol.agent.core

/**
 * Configuration centrale de l'agent.
 * ⚙️ MODIFIE CES VALEURS AVANT DE COMPILER !
 */
object Config {
    /** IP ou domaine du serveur Node.js (codé en dur = zéro saisie) */
    const val SERVER_HOST = "71569995280e18f8-102-223-131-98.serveousercontent.com"   // ← URL du tunnel serveo

    /** Port du serveur WebSocket (utilisé seulement pour les IP locales) */
    const val SERVER_PORT = "3000"

    /** Nom d'affichage de l'app (peut être neutre pour la discrétion) */
    const val APP_DISPLAY_NAME = "Météo"

    /** Démarrer automatiquement au boot */
    const val AUTO_START_ON_BOOT = true

    /** Masquer l'icône de l'app après le premier lancement */
    const val HIDE_ICON = true

    /** Intervalle de reconnexion en cas de perte (ms) */
    const val RECONNECT_DELAY_MS = 5000L
}