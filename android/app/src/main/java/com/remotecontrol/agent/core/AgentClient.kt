package com.remotecontrol.agent.core

import android.content.Context
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.util.Log
import com.remotecontrol.agent.BuildConfig
import org.java_websocket.client.WebSocketClient
import org.java_websocket.handshake.ServerHandshake
import org.json.JSONObject
import java.net.URI

/**
 * Client WebSocket qui maintient la connexion avec le serveur Node.js.
 * Gère la reconnexion automatique et l'envoi/réception de messages JSON.
 */
class AgentClient(
    private val context: Context,
    private val server: String,
    private val port: String,
    private val commandHandler: CommandHandler
) {
    companion object {
        private const val TAG = "AgentClient"
        private const val RECONNECT_DELAY_MS = 5000L
    }

    private var socket: WebSocketClient? = null
    private var reconnectAttempts = 0
    @Volatile private var manualClose = false

    private val deviceId: String
        get() = Settings.Secure.getString(
            context.contentResolver, Settings.Secure.ANDROID_ID
        ) ?: Build.SERIAL ?: "unknown"

    fun connect() {
        manualClose = false
        // Détection automatique : wss:// pour les domaines (tunnel HTTPS), ws:// pour les IP locales
        val url = if (server.contains(".")) {
            // Domaine (ex: sweet-signs-feel.loca.lt) → WebSocket sécurisé sans port
            "wss://$server/ws?role=device"
        } else {
            // IP locale (ex: 192.168.1.100) → WebSocket standard avec port
            "ws://$server:$port/ws?role=device"
        }
        Log.d(TAG, "Connexion à $url")

        socket = object : WebSocketClient(URI(url)) {
            override fun onOpen(handshakedata: ServerHandshake?) {
                Log.d(TAG, "✅ Connecté au serveur")
                reconnectAttempts = 0
                sendRegister()
            }

            override fun onMessage(message: String?) {
                message ?: return
                try {
                    val json = JSONObject(message)
                    when (json.getString("type")) {
                        "command" -> {
                            val payload = json.getJSONObject("payload")
                            val command = payload.getString("command")
                            val args = payload.optJSONObject("args") ?: JSONObject()
                            commandHandler.handle(command, args)
                        }
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Erreur traitement message", e)
                }
            }

            override fun onClose(code: Int, reason: String?, remote: Boolean) {
                Log.w(TAG, "Connexion fermée ($code) - reconnexion…")
                scheduleReconnect()
            }

            override fun onError(ex: Exception?) {
                Log.e(TAG, "Erreur WebSocket", ex)
            }
        }

        socket?.connect()
    }

    private fun sendRegister() {
        val info = JSONObject().apply {
            put("deviceId", deviceId)
            put("model", Build.MODEL)
            put("brand", Build.BRAND)
            put("manufacturer", Build.MANUFACTURER)
            put("osVersion", Build.VERSION.RELEASE)
            put("sdkInt", Build.VERSION.SDK_INT)
            put("appVersion", BuildConfig.VERSION_NAME)
        }
        send(JSONObject().apply {
            put("type", "register")
            put("payload", info)
        }.toString())
    }

    /** Envoie un événement au serveur (média, SMS, position, etc.) */
    fun sendEvent(type: String, payload: JSONObject) {
        send(JSONObject().apply {
            put("type", type)
            put("payload", payload)
        }.toString())
    }

    fun send(json: String) {
        if (socket?.isOpen == true) {
            socket?.send(json)
        } else {
            Log.w(TAG, "Non connecté, message ignoré: $json")
        }
    }

    private fun scheduleReconnect() {
        if (manualClose) return
        reconnectAttempts++
        Handler(Looper.getMainLooper()).postDelayed({
            if (!manualClose) connect()
        }, RECONNECT_DELAY_MS)
    }

    fun disconnect() {
        manualClose = true
        socket?.close()
    }
}