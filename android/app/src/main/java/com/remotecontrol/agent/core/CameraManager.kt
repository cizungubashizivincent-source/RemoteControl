package com.remotecontrol.agent.core

import android.content.Context
import android.graphics.ImageFormat
import android.hardware.camera2.*
import android.media.ImageReader
import android.os.Handler
import android.os.HandlerThread
import android.util.Log
import android.util.Size
import androidx.core.content.ContextCompat
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

/**
 * Capture photo et vidéo via Camera2 API.
 * Envoie les fichiers au serveur via l'API REST /api/media.
 */
class CameraManager(private val context: Context) {

    companion object {
        private const val TAG = "CameraManager"
    }

    private val client = AgentProvider.client

    fun capturePhoto() {
        Log.d(TAG, "Capture photo demandée")
        // Simplification : on déclenche via un Intent caméra ou CameraX.
        // Pour la v1 robuste, on utilise CameraX (voir CameraXCapture).
        CameraXCapture(context).takePhoto { file ->
            file?.let { uploadMedia(it, "photo") }
        }
    }

    fun startVideo(durationSec: Int) {
        Log.d(TAG, "Début vidéo ${durationSec}s")
        CameraXCapture(context).recordVideo(durationSec) { file ->
            file?.let { uploadMedia(it, "video") }
        }
    }

    fun stopCapture() {
        CameraXCapture(context).stop()
    }

    /** Envoie un fichier média au serveur */
    private fun uploadMedia(file: File, kind: String) {
        MediaUploader.upload(context, file, kind)
    }
}