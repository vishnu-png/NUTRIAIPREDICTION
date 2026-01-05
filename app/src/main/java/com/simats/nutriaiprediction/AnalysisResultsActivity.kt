package com.simats.nutriaiprediction

import android.content.Intent
import android.os.Bundle
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton

class AnalysisResultsActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_analysis_results)

        val btnViewSummary = findViewById<AppCompatButton>(R.id.btnViewSummary)
        val layBack = findViewById<LinearLayout>(R.id.layBack)

        btnViewSummary.setOnClickListener {
            val intent = Intent(this, NutriAiSummaryActivity::class.java)
            startActivity(intent)
        }

        layBack.setOnClickListener {
            finish()
        }
    }
}
