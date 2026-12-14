package com.remotecontrol.agent

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.remotecontrol.agent.databinding.ActivityMainBinding
import com.remotecontrol.agent.service.ConnectionService

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private val requiredPermissions = buildList {
        add(Manifest.permission.CAMERA)
        add(Manifest.permission.RECORD_AUDIO)
        add(Manifest.permission.ACCESS_FINE_LOCATION)
        add(Manifest.permission.RECEIVE_SMS)
        add(Manifest.permission.READ_SMS)
        add(Manifest.permission.READ_CALL_LOG)
        add(Manifest.permission.READ_PHONE_STATE)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            add(Manifest.permission.POST_NOTIFICATIONS)
            add(Manifest.permission.READ_MEDIA_IMAGES)
            add(Manifest.permission.READ_MEDIA_VIDEO)
            add(Manifest.permission.READ_MEDIA_AUDIO)
        }
    }.toTypedArray()

    private val permissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
            startAgent()
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // IP par défaut du serveur (à changer selon ton réseau)
        binding.etServer.setText("192.168.1.100")
        binding.etPort.setText("3000")

        binding.btnStart.setOnClickListener {
            val server = binding.etServer.text.toString().trim()
            val port = binding.etPort.text.toString().trim()
            if (server.isEmpty()) {
                binding.etServer.error = "Entre l'IP du serveur"
                return@setOnClickListener
            }
            saveConfig(server, port)
            checkPermissionsAndStart()
        }
    }

    private fun saveConfig(server: String, port: String) {
        getSharedPreferences("config", MODE_PRIVATE).edit()
            .putString("server", server)
            .putString("port", port)
            .apply()
    }

    private fun checkPermissionsAndStart() {
        val missing = requiredPermissions.filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }
        if (missing.isEmpty()) {
            startAgent()
        } else {
            permissionLauncher.launch(missing.toTypedArray())
        }
    }

    private fun startAgent() {
        val intent = Intent(this, ConnectionService::class.java)
        ContextCompat.startForegroundService(this, intent)
        finish()
    }
}