package com.simats.nutriaiprediction

import android.content.Intent
import android.os.Bundle
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton

class NutritionReportActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_nutrition_report)

        val btnRunAnalysis = findViewById<AppCompatButton>(R.id.btnRunAnalysis)
        val layBack = findViewById<LinearLayout>(R.id.layBack)

        btnRunAnalysis.setOnClickListener {
            val intent = Intent(this, AiAnalysisLoadingActivity::class.java)
            startActivity(intent)
        }

        layBack.setOnClickListener {
            finish()
        }
    }
}
