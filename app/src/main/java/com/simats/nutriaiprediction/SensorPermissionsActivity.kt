package com.simats.nutriaiprediction

import android.content.Intent
import android.os.Bundle
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton

class SensorPermissionsActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_sensor_permissions)

        val btnAllowContinue = findViewById<AppCompatButton>(R.id.btnAllowContinue)
        val layBack = findViewById<LinearLayout>(R.id.layBack)

        btnAllowContinue.setOnClickListener {
            val intent = Intent(this, SensorDashboardActivity::class.java)
            startActivity(intent)
        }

        layBack.setOnClickListener {
            finish()
        }
    }
}
