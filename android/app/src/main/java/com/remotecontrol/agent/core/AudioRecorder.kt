package com.remotecontrol.agent.core

import android.content.Context
import android.media.MediaRecorder
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.util.Log
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

/**
 * Enregistre l'ambiance via le micro et envoie le fichier au serveur.
 */
class AudioRecorder(private val context: Context) {

    companion object {
        private const val TAG = "AudioRecorder"
        @Volatile private var recorder: MediaRecorder? = null
    }

    private val client = AgentProvider.client

    fun start(durationSec: Int) {
        Log.d(TAG, "Début enregistrement audio ${durationSec}s")
        try {
            val file = File(
                context.getExternalFilesDir(null),
                "audio_${SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())}.m4a"
            )

            val rec = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }
            recorder = rec

            rec.setAudioSource(MediaRecorder.AudioSource.MIC)
            rec.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            rec.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            rec.setAudioEncodingBitRate(128_000)
            rec.setAudioSamplingRate(44_100)
            rec.setOutputFile(file.absolutePath)
            rec.prepare()
            rec.start()

            // Arrêt automatique après la durée demandée
            Handler(Looper.getMainLooper()).postDelayed({
                stop()
                MediaUploader.upload(context, file, "audio")
            }, durationSec * 1000L)

        } catch (e: Exception) {
            Log.e(TAG, "Erreur enregistrement audio", e)
        }
    }

    fun stop() {
        try {
            recorder?.apply {
                stop()
                release()
            }
            recorder = null
            Log.d(TAG, "Enregistrement audio arrêté")
        } catch (e: Exception) {
            Log.e(TAG, "Erreur arrêt audio", e)
        }
    }
}