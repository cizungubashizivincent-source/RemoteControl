package com.remotecontrol.agent.core

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.video.MediaStoreOutputOptions
import androidx.camera.video.Recorder
import androidx.camera.video.Recording
import androidx.camera.video.VideoCapture
import androidx.camera.video.VideoRecordEvent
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
    private var videoCapture: VideoCapture<Recorder>? = null
    private var activeRecording: Recording? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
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
                    startRecording(duration, selector, preview, cameraProvider)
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

    private fun startRecording(
        durationSec: Int,
        selector: CameraSelector,
        preview: Preview,
        cameraProvider: ProcessCameraProvider
    ) {
        val file = File(
            getExternalFilesDir(null),
            "video_${SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())}.mp4"
        )

        val recorder = Recorder.Builder()
            .setQualitySelector(androidx.camera.video.QualitySelector.from(androidx.camera.video.Quality.HIGHEST))
            .build()
        videoCapture = VideoCapture.withOutput(recorder)

        cameraProvider.unbindAll()
        cameraProvider.bindToLifecycle(this, selector, preview, videoCapture)

        val outputOptions = MediaStoreOutputOptions.Builder(contentResolver, android.provider.MediaStore.Video.Media.EXTERNAL_CONTENT_URI)
            .setContentValues(android.content.ContentValues().apply {
                put(android.provider.MediaStore.Video.Media.TITLE, file.name)
                put(android.provider.MediaStore.Video.Media.DISPLAY_NAME, file.name)
                put(android.provider.MediaStore.Video.Media.MIME_TYPE, "video/mp4")
            })
            .build()

        activeRecording = videoCapture?.output
            ?.prepareRecording(this, outputOptions)
            ?.startWithCallback(object : VideoRecordEvent.Listener {
                override fun onEvent(event: VideoRecordEvent) {
                    when (event) {
                        is VideoRecordEvent.Start -> {
                            Handler(Looper.getMainLooper()).postDelayed({
                                activeRecording?.stop()
                            }, durationSec * 1000L)
                        }
                        is VideoRecordEvent.Finalize -> {
                            if (event.hasErrors()) {
                                Log.e(TAG, "Erreur vidéo", event.error)
                                pendingVideo?.invoke(null)
                            } else {
                                pendingVideo?.invoke(file)
                            }
                            pendingVideo = null
                            finish()
                        }
                        else -> {}
                    }
                }
            }, ContextCompat.getMainExecutor(this))
    }
}