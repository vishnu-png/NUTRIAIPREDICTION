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
            "Iron" -> "• Spinach (Palak)\n• Red Meat / Chicken Liver\n• Lentils (Dal)\n• Pumpkin Seeds\n• Tofu"
            "Calcium" -> "• Milk & Curd\n• Paneer\n• Almonds\n• Green Leafy Vegetables\n• Soya Bean"
            "Vitamin D" -> "• Fatty Fish (Salmon)\n• Egg Yolks\n• Mushrooms\n• Fortified Milk\n• Sunlight Exposure (15 mins)"
            "Protein" -> "• Chicken / Fish\n• Eggs\n• Paneer / Tofu\n• Sprouts / Chana\n• Greek Yogurt"
            else -> "Eat a balanced diet."
        }
    }
}
