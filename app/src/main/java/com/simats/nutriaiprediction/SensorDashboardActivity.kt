package com.simats.nutriaiprediction

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton

class SensorDashboardActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_sensor_dashboard)

        val btnViewNutrition = findViewById<AppCompatButton>(R.id.btnViewNutrition)
        val btnHomePage = findViewById<AppCompatButton>(R.id.btnHomePage)
        val ivBack = findViewById<ImageView>(R.id.ivBack)

        btnViewNutrition.setOnClickListener {
            val intent = Intent(this, NutritionReportActivity::class.java)
            startActivity(intent)
        }

        btnHomePage.setOnClickListener {
             val intent = Intent(this, LoginMethodActivity::class.java)
             intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
             startActivity(intent)
        }
        
        ivBack.setOnClickListener {
            finish()
        }
    }
}
