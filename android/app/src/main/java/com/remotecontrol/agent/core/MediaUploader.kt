package com.remotecontrol.agent.core

import android.content.Context
import android.util.Log
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

/**
 * Envoie un fichier média (photo/vidéo/audio) au serveur via l'API REST.
 */
object MediaUploader {

    private const val TAG = "MediaUploader"

    fun upload(context: Context, file: File, kind: String) {
        val prefs = context.getSharedPreferences("config", Context.MODE_PRIVATE)
        val server = prefs.getString("server", "") ?: return
        val port = prefs.getString("port", "3000") ?: "3000"
        val deviceId = prefs.getString("deviceId", "unknown") ?: "unknown"

        Thread {
            try {
                val boundary = "----RemoteControlBoundary${System.currentTimeMillis()}"
                val url = URL("http://$server:$port/api/media/$deviceId")
                val conn = url.openConnection() as HttpURLConnection
                conn.requestMethod = "POST"
                conn.doOutput = true
                conn.setConnectTimeout(15000)
                conn.setReadTimeout(60000)
                conn.setRequestProperty("Content-Type", "multipart/form-data; boundary=$boundary")

                val out = conn.outputStream
                val sb = StringBuilder()

                // Champ kind
                sb.append("--$boundary\r\n")
                    .append("Content-Disposition: form-data; name=\"kind\"\r\n\r\n")
                    .append(kind).append("\r\n")

                // Champ file
                sb.append("--$boundary\r\n")
                    .append("Content-Disposition: form-data; name=\"file\"; filename=\"${file.name}\"\r\n")
                    .append("Content-Type: ${mimeOf(file)}\r\n\r\n")

                out.write(sb.toString().toByteArray())
                out.flush()

                // Contenu binaire
                file.inputStream().use { input ->
                    input.copyTo(out)
                }
                out.write("\r\n--$boundary--\r\n".toByteArray())
                out.flush()
                out.close()

                val code = conn.responseCode
                Log.d(TAG, "Upload $kind → HTTP $code")
                conn.disconnect()
            } catch (e: Exception) {
                Log.e(TAG, "Erreur upload média", e)
            }
        }.start()
    }

    private fun mimeOf(file: File): String = when (file.extension.lowercase()) {
        "jpg", "jpeg" -> "image/jpeg"
        "png" -> "image/png"
        "mp4" -> "video/mp4"
        "m4a", "aac" -> "audio/mp4"
        else -> "application/octet-stream"
    }
}