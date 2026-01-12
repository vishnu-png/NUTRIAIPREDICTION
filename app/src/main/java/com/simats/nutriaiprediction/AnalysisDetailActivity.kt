package com.simats.nutriaiprediction

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import android.widget.TextView
import android.widget.ImageView

class AnalysisDetailActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_analysis_detail)

        val ivBack = findViewById<ImageView>(R.id.ivBack)
        ivBack.setOnClickListener { finish() }

        val type = intent.getStringExtra("NUTRIENT_TYPE") ?: "Nutrient"
        val status = intent.getStringExtra("STATUS") ?: "Unknown"
        val symptom = intent.getStringExtra("SYMPTOM_SUMMARY") ?: "No info."

        findViewById<TextView>(R.id.tvTitle).text = "$type Analysis"
        val tvStatus = findViewById<TextView>(R.id.tvStatus)
        tvStatus.text = "Status: $status"
        
        // Color coding
        if (status.contains("deficient", true)) {
            tvStatus.setTextColor(android.graphics.Color.parseColor("#EF4444")) // Red
        } else if (status.contains("low", true)) {
            tvStatus.setTextColor(android.graphics.Color.parseColor("#F59E0B")) // Amber
        } else {
             tvStatus.setTextColor(android.graphics.Color.parseColor("#0FA176")) // Green
        }

        findViewById<TextView>(R.id.tvSymptoms).text = symptom
        
        val recs = getRecs(type)
        findViewById<TextView>(R.id.tvRecs).text = recs
    }

    private fun getRecs(type: String): String {
        return when (type) {
            "Protein" -> "• Chicken / Fish\n• Eggs\n• Paneer / Tofu\n• Sprouts / Chana\n• Greek Yogurt"
            "Carbs" -> "• Whole Grains (Oats, Brown Rice)\n• Sweet Potatoes\n• Fruits (Bananas, Apples)\n• Legumes\n• Quinoa"
            "Fats" -> "• Avocados\n• Nuts (Almonds, Walnuts)\n• Olive Oil\n• Fatty Fish\n• Chia Seeds"
            else -> "Eat a balanced diet including whole grains, lean proteins, healthy fats, and plenty of vegetables."
        }
    }
}
