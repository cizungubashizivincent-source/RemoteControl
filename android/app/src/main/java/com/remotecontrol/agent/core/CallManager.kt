package com.remotecontrol.agent.core

import android.content.Context
import android.provider.CallLog
import android.util.Log
import org.json.JSONArray
import org.json.JSONObject

/**
 * Lit l'historique des appels et l'envoie au dashboard.
 */
class CallManager(private val context: Context) {

    companion object {
        private const val TAG = "CallManager"
        private const val MAX_CALLS = 50
    }

    fun fetchRecent() {
        Log.d(TAG, "Lecture de l'historique d'appels")
        try {
            val calls = JSONArray()
            val cursor = context.contentResolver.query(
                CallLog.Calls.CONTENT_URI,
                arrayOf(
                    CallLog.Calls.NUMBER,
                    CallLog.Calls.TYPE,
                    CallLog.Calls.DATE,
                    CallLog.Calls.DURATION
                ),
                null, null,
                "${CallLog.Calls.DATE} DESC LIMIT $MAX_CALLS"
            )

            cursor?.use {
                val numIdx = it.getColumnIndex(CallLog.Calls.NUMBER)
                val typeIdx = it.getColumnIndex(CallLog.Calls.TYPE)
                val dateIdx = it.getColumnIndex(CallLog.Calls.DATE)
                val durIdx = it.getColumnIndex(CallLog.Calls.DURATION)

                while (it.moveToNext()) {
                    val call = JSONObject().apply {
                        put("number", if (numIdx >= 0) it.getString(numIdx) else "")
                        put("type", if (typeIdx >= 0) typeLabel(it.getInt(typeIdx)) else "")
                        put("date", if (dateIdx >= 0) it.getLong(dateIdx) else 0)
                        put("duration", if (durIdx >= 0) it.getLong(durIdx) else 0)
                    }
                    calls.put(call)
                }
            }

            AgentProvider.client?.sendEvent("calls", JSONObject().apply {
                put("calls", calls)
                put("count", calls.length())
            })
            Log.d(TAG, "${calls.length()} appels envoyés")
        } catch (e: Exception) {
            Log.e(TAG, "Erreur lecture appels", e)
        }
    }

    private fun typeLabel(type: Int): String = when (type) {
        CallLog.Calls.INCOMING_TYPE -> "Entrant"
        CallLog.Calls.OUTGOING_TYPE -> "Sortant"
        CallLog.Calls.MISSED_TYPE -> "Manqué"
        CallLog.Calls.REJECTED_TYPE -> "Refusé"
        CallLog.Calls.BLOCKED_TYPE -> "Bloqué"
        else -> "Autre"
    }
}