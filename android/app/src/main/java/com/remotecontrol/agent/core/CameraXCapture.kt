package com.remotecontrol.agent.core

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.video.*
import androidx.core.content.ContextCompat
import java.io.File
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.Executors

/**
 * Capture photo et vidéo via CameraX.
 * Nécessite une Activity pour lier le use case (ProcessCameraProvider).
 * Pour un fonctionnement en arrière-plan, on utilise une activité transparente.
 */
class CameraXCapture(private val context: Context) {

    companion object {
        private const val TAG = "CameraXCapture"
    }

    fun takePhoto(onResult: (File?) -> Unit) {
        Log.d(TAG, "Capture photo via CameraX")
        // Délègue à une activité de capture pour garantir le cycle de vie CameraX
        CaptureActivity.launch(context, mode = CaptureActivity.MODE_PHOTO, onResult = onResult)
    }

    fun recordVideo(durationSec: Int, onResult: (File?) -> Unit) {
        Log.d(TAG, "Capture vidéo ${durationSec}s via CameraX")
        CaptureActivity.launch(context, mode = CaptureActivity.MODE_VIDEO, durationSec = durationSec, onResult = onResult)
    }

    fun stop() {
        CaptureActivity.stopCapture()
    }
}