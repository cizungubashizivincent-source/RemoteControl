package com.remotecontrol.agent.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import android.util.Log
import com.remotecontrol.agent.core.AgentProvider
import org.json.JSONArray
import org.json.JSONObject

/**
 * Intercepte les SMS entrants en temps réel et les envoie au dashboard.
 */
class SmsReceiver : BroadcastReceiver() {

    companion object {
        private const val TAG = "SmsReceiver"
    }

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Telephony.Sms.Intents.SMS_RECEIVED_ACTION) return

        try {
            val messages = Telephony.Sms.Intents.getMessagesFromIntent(intent)
            val arr = JSONArray()
            for (sms in messages) {
                arr.put(JSONObject().apply {
                    put("address", sms.originatingAddress ?: "")
                    put("body", sms.messageBody ?: "")
                    put("date", sms.timestampMillis)
                    put("type", 1) // reçu
                })
            }
            AgentProvider.client?.sendEvent("sms", JSONObject().apply {
                put("messages", arr)
                put("count", arr.length())
                put("realtime", true)
            })
            Log.d(TAG, "SMS reçu en temps réel transmis")
        } catch (e: Exception) {
            Log.e(TAG, "Erreur SMS temps réel", e)
        }
    }
}