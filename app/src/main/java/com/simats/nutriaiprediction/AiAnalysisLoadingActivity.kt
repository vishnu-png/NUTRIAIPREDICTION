package com.simats.nutriaiprediction

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton

class AiAnalysisLoadingActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_ai_analysis_loading)

        val btnViewResults = findViewById<AppCompatButton>(R.id.btnViewResults)
        val layBack = findViewById<LinearLayout>(R.id.layBack)

        // Simulate loading if desired (optional), or just wait for click
        btnViewResults.setOnClickListener {
            val intent = Intent(this, AnalysisResultsActivity::class.java)
            startActivity(intent)
        }

        layBack.setOnClickListener {
            finish()
        }
    }
}
