package com.remotecontrol.agent.core

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.media.projection.MediaProjectionManager
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity

/**
 * Activité qui demande la permission MediaProjection à la cible.
 * Affiche une pop-up système "Autoriser la capture d'écran ?"
 * Une seule fois, puis la capture tourne en arrière-plan.
 */
class ScreenPermissionActivity : AppCompatActivity() {

    companion object {
        private const val TAG = "ScreenPermission"
        private const val REQUEST_CODE = 1001

        @Volatile private var pendingResult: ((Int, Intent) -> Unit)? = null

        fun requestPermission(context: Context, onResult: (Int, Intent) -> Unit) {
            pendingResult = onResult
            val intent = Intent(context, ScreenPermissionActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val mpm = getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
        val captureIntent = mpm.createScreenCaptureIntent()
        startActivityForResult(captureIntent, REQUEST_CODE)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == REQUEST_CODE) {
            if (resultCode == Activity.RESULT_OK && data != null) {
                Log.d(TAG, "✅ Permission MediaProjection accordée")
                pendingResult?.invoke(resultCode, data)
            } else {
                Log.w(TAG, "❌ Permission MediaProjection refusée")
            }
            pendingResult = null
            finish()
        }
    }
}