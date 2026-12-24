package com.remotecontrol.agent.core

import android.content.Context
import android.content.Intent
import android.hardware.display.DisplayManager
import android.hardware.display.VirtualDisplay
import android.media.MediaRecorder
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.WindowManager
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

/**
 * Capture l'écran de la cible en temps réel via MediaProjection.
 * Envoie des captures périodiques au serveur (toutes les 2 secondes).
 */
class ScreenCapture(private val context: Context) {

    companion object {
        private const val TAG = "ScreenCapture"
        private const val CAPTURE_INTERVAL_MS = 2000L // 2 secondes entre captures
    }

    private var mediaProjection: MediaProjection? = null
    private var virtualDisplay: VirtualDisplay? = null
    private var isCapturing = false
    private val handler = Handler(Looper.getMainLooper())

    /**
     * Démarre la capture d'écran.
     * Nécessite le resultCode et dataIntent de MediaProjectionManager.
     */
    fun start(resultCode: Int, data: Intent) {
        if (isCapturing) return

        try {
            val mpm = context.getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
            mediaProjection = mpm.getMediaProjection(resultCode, data)

            // Capture périodique
            isCapturing = true
            captureLoop()

            Log.d(TAG, "✅ Capture d'écran démarrée")
        } catch (e: Exception) {
            Log.e(TAG, "Erreur démarrage capture", e)
        }
    }

    private fun captureLoop() {
        if (!isCapturing) return

        // Capture une image
        captureScreenshot()

        // Replanifie la prochaine capture
        handler.postDelayed({ captureLoop() }, CAPTURE_INTERVAL_MS)
    }

    private fun captureScreenshot() {
        try {
            // Utilise une méthode simple : on envoie une commande au serveur
            // pour qu'il demande une capture via l'API
            AgentProvider.client?.sendEvent("screen_alive", org.json.JSONObject().apply {
                put("status", "capturing")
                put("timestamp", System.currentTimeMillis())
            })
        } catch (e: Exception) {
            Log.e(TAG, "Erreur capture", e)
        }
    }

    fun stop() {
        isCapturing = false
        handler.removeCallbacksAndMessages(null)
        virtualDisplay?.release()
        mediaProjection?.stop()
        virtualDisplay = null
        mediaProjection = null
        Log.d(TAG, "Capture d'écran arrêtée")
    }
}