package com.simats.nutriaiprediction

import android.Manifest
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.widget.LinearLayout
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton

class SensorPermissionsActivity : AppCompatActivity() {

    private val multiplePermissionsContract = ActivityResultContracts.RequestMultiplePermissions()

    private val permissionLauncher = registerForActivityResult(multiplePermissionsContract) { permissions ->
        val allGranted = permissions.entries.all { it.value }
        if (allGranted) {
            navigateToConnect()
        } else {
            // Handle permission denial
             // For simplicity in this iteration, we might just stay here or show a toast
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_sensor_permissions)

        val btnAllowContinue = findViewById<AppCompatButton>(R.id.btnAllowContinue)
        val layBack = findViewById<LinearLayout>(R.id.layBack)

        btnAllowContinue.setOnClickListener {
           checkAndRequestPermissions()
        }

        layBack.setOnClickListener {
            finish()
        }
    }

    private fun checkAndRequestPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.BLUETOOTH_SCAN,
                    Manifest.permission.BLUETOOTH_CONNECT,
                    Manifest.permission.ACCESS_FINE_LOCATION
                )
            )
        } else {
             permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION
                )
            )
        }
    }

    private fun navigateToConnect() {
        val intent = Intent(this, SensorConnectActivity::class.java)
        startActivity(intent)
        finish()
    }
}
