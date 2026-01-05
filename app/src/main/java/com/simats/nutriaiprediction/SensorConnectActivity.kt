package com.simats.nutriaiprediction

import android.content.Intent
import android.os.Bundle
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton

class SensorConnectActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_sensor_connect)

        val btnConnectSensors = findViewById<AppCompatButton>(R.id.btnConnectSensors)
        val layBack = findViewById<LinearLayout>(R.id.layBack)

        btnConnectSensors.setOnClickListener {
            val intent = Intent(this, SensorPermissionsActivity::class.java)
            startActivity(intent)
        }

        layBack.setOnClickListener {
            finish()
        }
    }
}
