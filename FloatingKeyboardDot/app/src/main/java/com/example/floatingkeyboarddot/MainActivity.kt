package com.example.floatingkeyboarddot

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var activateButton: Button
    private lateinit var statusTextView: TextView

    private val overlayPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (Settings.canDrawOverlays(this)) {
            updateStatus("Permission Granted")
            startFloatingService()
        } else {
            updateStatus("Permission Denied")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        activateButton = findViewById(R.id.activateButton)
        statusTextView = findViewById(R.id.statusTextView)

        activateButton.setOnClickListener {
            if (checkOverlayPermission()) {
                startFloatingService()
            } else {
                requestOverlayPermission()
            }
        }

        updateStatus(if (FloatingService.isRunning) "Active" else "Inactive")
    }

    override fun onResume() {
        super.onResume()
        updateStatus(if (FloatingService.isRunning) "Active" else "Inactive")
    }

    private fun checkOverlayPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            Settings.canDrawOverlays(this)
        } else {
            true
        }
    }

    private fun requestOverlayPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:" + packageName))
            overlayPermissionLauncher.launch(intent)
        }
    }

    private fun startFloatingService() {
        if (!FloatingService.isRunning) {
            val serviceIntent = Intent(this, FloatingService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                startForegroundService(serviceIntent)
            } else {
                startService(serviceIntent)
            }
            updateStatus("Active")
        }
    }

    private fun updateStatus(status: String) {
        statusTextView.text = "Status: $status"
    }
}
