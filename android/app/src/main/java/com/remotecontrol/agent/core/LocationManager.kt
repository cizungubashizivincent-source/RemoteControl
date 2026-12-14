package com.remotecontrol.agent.core

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.LocationManager
import android.util.Log
import androidx.core.content.ContextCompat
import org.json.JSONObject

/**
 * Récupère la position GPS actuelle et l'envoie au dashboard.
 */
class LocationManager(private val context: Context) {

    companion object {
        private const val TAG = "LocationManager"
    }

    fun getCurrentLocation() {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)
            != PackageManager.PERMISSION_GRANTED) {
            Log.w(TAG, "Permission GPS refusée")
            return
        }
        try {
            val lm = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
            val providers = lm.getProviders(true)
            var best: android.location.Location? = null
            for (p in providers) {
                val loc = lm.getLastKnownLocation(p)
                if (loc != null && (best == null || loc.accuracy < best!!.accuracy)) {
                    best = loc
                }
            }
            if (best != null) {
                AgentProvider.client?.sendEvent("location", JSONObject().apply {
                    put("lat", best!!.latitude)
                    put("lng", best!!.longitude)
                    put("accuracy", best!!.accuracy)
                    put("time", best!!.time)
                })
                Log.d(TAG, "Position envoyée : ${best!!.latitude}, ${best!!.longitude}")
            } else {
                Log.w(TAG, "Aucune position disponible")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Erreur position", e)
        }
    }
}