package com.remotecontrol.agent.core

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.util.Size
import androidx.appcompat.app.AppCompatActivity
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.video.*
import androidx.core.content.ContextCompat
import java.io.File
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.Executors

/**
 * Activité transparente (aucune UI visible) qui exécute la capture CameraX.
 * Lancée par les modules à distance, elle capture puis rend le résultat.
 */
class CaptureActivity : AppCompatActivity() {

    companion object {
        private const val TAG = "CaptureActivity"
        const val MODE_PHOTO = "photo"
        const val MODE_VIDEO = "video"
        private const val EXTRA_MODE = "mode"
        private const val EXTRA_DURATION = "duration"

        @Volatile private var pendingPhoto: ((File?) -> Unit)? = null
        @Volatile private var pendingVideo: ((File?) -> Unit)? = null

        fun launch(
            context: Context,
            mode: String,
            durationSec: Int = 0,
            onResult: (File?) -> Unit
        ) {
            if (mode == MODE_PHOTO) pendingPhoto = onResult else pendingVideo = onResult
            val intent = Intent(context, CaptureActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                putExtra(EXTRA_MODE, mode)
                putExtra(EXTRA_DURATION, durationSec)
            }
            context.startActivity(intent)
        }

        fun stopCapture() {
            // Arrêt forcé éventuel
        }
    }

    private var imageCapture: ImageCapture? = null
    private var recorder: Recorder? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Pas de contenu visible : fenêtre transparente
        val mode = intent.getStringExtra(EXTRA_MODE) ?: MODE_PHOTO
        val duration = intent.getIntExtra(EXTRA_DURATION, 10)

        val cameraProviderFuture = ProcessCameraProvider.getInstance(this)
        cameraProviderFuture.addListener({
            try {
                val cameraProvider = cameraProviderFuture.get()
                val preview = Preview.Builder().build()
                val selector = CameraSelector.DEFAULT_BACK_CAMERA

                if (mode == MODE_PHOTO) {
                    imageCapture = ImageCapture.Builder()
                        .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                        .build()
                    cameraProvider.unbindAll()
                    cameraProvider.bindToLifecycle(this, selector, preview, imageCapture)
                    capturePhoto()
                } else {
                    startRecording(duration)
                }
            } catch (e: Exception) {
                Log.e(TAG, "Erreur CameraX", e)
                finish()
            }
        }, ContextCompat.getMainExecutor(this))
    }

    private fun capturePhoto() {
        val ic = imageCapture ?: return run { finish() }
        val file = File(
            getExternalFilesDir(null),
            "photo_${SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())}.jpg"
        )
        val output = ImageCapture.OutputFileOptions.Builder(file).build()
        ic.takePicture(
            output,
            ContextCompat.getMainExecutor(this),
            object : ImageCapture.OnImageSavedCallback {
                override fun onImageSaved(result: ImageCapture.OutputFileResults) {
                    pendingPhoto?.invoke(file)
                    pendingPhoto = null
                    finish()
                }
                override fun onError(exc: ImageCaptureException) {
                    Log.e(TAG, "Erreur photo", exc)
                    pendingPhoto?.invoke(null)
                    pendingPhoto = null
                    finish()
                }
            }
        )
    }

    private fun startRecording(durationSec: Int) {
        val file = File(
            getExternalFilesDir(null),
            "video_${SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())}.mp4"
        )
        val videoCapture = androidx.camera.video.VideoCapture.Builder().build()
        val provider = androidx.camera.lifecycle.ProcessCameraProvider.getInstance(this)

        provider.addListener({
            try {
                val cameraProvider = provider.get()
                cameraProvider.unbindAll()
                val preview = Preview.Builder().build()
                val selector = CameraSelector.DEFAULT_BACK_CAMERA
                cameraProvider.bindToLifecycle(this, selector, preview, videoCapture)

                val outputFile = MediaStore-relativized(file)
                videoCapture.output
                    .prepareRecording(this, file)
                    .startWithCallback(object : androidx.camera.video.Recorder.RecordingCallback {
                        override fun onStarted(recording: Recording) {
                            android.os.Handler(mainLooper).postDelayed({
                                recording.stop()
                            }, durationSec * 1000L)
                        }
                        override fun onStopped() {
                            pendingVideo?.invoke(file)
                            pendingVideo = null
                            finish()
                        }
                        override fun onError(error: VideoRecordEvent.FinalizeError) {
                            Log.e(TAG, "Erreur vidéo", error.cause)
                            pendingVideo?.invoke(null)
                            pendingVideo = null
                            finish()
                        }
                    }, ContextCompat.getMainExecutor(this))
            } catch (e: Exception) {
                Log.e(TAG, "Erreur démarrage vidéo", e)
                pendingVideo?.invoke(null)
                pendingVideo = null
                finish()
            }
        }, ContextCompat.getMainExecutor(this))
    }

    private fun MediaStore-relativized(file: File): File = file
}