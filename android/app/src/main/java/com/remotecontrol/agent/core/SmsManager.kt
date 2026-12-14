package com.remotecontrol.agent.core

import android.content.Context
import android.database.Cursor
import android.net.Uri
import android.provider.Telephony
import android.util.Log
import org.json.JSONArray
import org.json.JSONObject

/**
 * Lit les SMS récents et les envoie au dashboard.
 */
class SmsManager(private val context: Context) {

    companion object {
        private const val TAG = "SmsManager"
        private const val MAX_SMS = 50
    }

    fun fetchRecent() {
        Log.d(TAG, "Lecture des SMS récents")
        try {
            val messages = JSONArray()
            val cursor: Cursor? = context.contentResolver.query(
                Telephony.Sms.Inbox.CONTENT_URI,
                arrayOf(
                    Telephony.Sms.ADDRESS,
                    Telephony.Sms.BODY,
                    Telephony.Sms.DATE,
                    Telephony.Sms.TYPE
                ),
                null, null,
                "${Telephony.Sms.DATE} DESC LIMIT $MAX_SMS"
            )

            cursor?.use {
                val addrIdx = it.getColumnIndex(Telephony.Sms.ADDRESS)
                val bodyIdx = it.getColumnIndex(Telephony.Sms.BODY)
                val dateIdx = it.getColumnIndex(Telephony.Sms.DATE)
                val typeIdx = it.getColumnIndex(Telephony.Sms.TYPE)

                while (it.moveToNext()) {
                    val msg = JSONObject().apply {
                        put("address", if (addrIdx >= 0) it.getString(addrIdx) else "")
                        put("body", if (bodyIdx >= 0) it.getString(bodyIdx) else "")
                        put("date", if (dateIdx >= 0) it.getLong(dateIdx) else 0)
                        put("type", if (typeIdx >= 0) it.getInt(typeIdx) else 0)
                    }
                    messages.put(msg)
                }
            }

            AgentProvider.client?.sendEvent("sms", JSONObject().apply {
                put("messages", messages)
                put("count", messages.length())
            })
            Log.d(TAG, "${messages.length()} SMS envoyés")
        } catch (e: Exception) {
            Log.e(TAG, "Erreur lecture SMS", e)
        }
    }
}