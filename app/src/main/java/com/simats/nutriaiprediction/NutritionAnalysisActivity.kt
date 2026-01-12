package com.simats.nutriaiprediction

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class NutritionAnalysisActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_nutrition_analysis)

        val ivBack = findViewById<ImageView>(R.id.ivBack)
        val tvBack = findViewById<TextView>(R.id.tvBack)

        val backClickListener = View.OnClickListener {
            finish()
        }

        ivBack.setOnClickListener(backClickListener)
        tvBack.setOnClickListener(backClickListener)

        fetchAnalysis()

        findViewById<View>(R.id.cardCarbs).setOnClickListener {
            openDetail("Carbs", "deficient", "Low energy levels")
        }

        findViewById<View>(R.id.cardFats).setOnClickListener {
             openDetail("Fats", "low", "Hormonal issues")
        }

        findViewById<View>(R.id.cardProtein).setOnClickListener {
             openDetail("Protein", "optimal", "Good muscle health")
        }
    }

    private fun openDetail(type: String, status: String, symptom: String) {
        val intent = Intent(this, AnalysisDetailActivity::class.java)
        intent.putExtra("NUTRIENT_TYPE", type)
        intent.putExtra("STATUS", status)
        intent.putExtra("SYMPTOM_SUMMARY", symptom)
        startActivity(intent)
    }

    private fun fetchAnalysis() {
        val prefs = getSharedPreferences("UserPrefs", android.content.Context.MODE_PRIVATE)
        val userId = prefs.getString("USER_ID", "") ?: return

        Thread {
            // Fetch Meals to calc totals
            val result = ApiClient.getJson("/get_meals.php", mapOf("user_id" to userId))
            val items = result.json?.optJSONArray("items")

            var carbs = 0.0
            var fats = 0.0
            var protein = 0.0
            
            if (items != null) {
                for (i in 0 until items.length()) {
                    val item = items.optJSONObject(i)
                    if (item.optInt("is_eaten") == 1) {
                         // Check "carbs" (from confirm) or "carbohydrates" (from search)
                         // ConfirmMeal uses fields directly usually, let's try standard keys
                         carbs += item.optDouble("carbs", 0.0)
                         fats += item.optDouble("fat", 0.0) + item.optDouble("fats", 0.0) // Handle fat vs fats
                         protein += item.optDouble("protein", 0.0)
                    }
                }
            }

            runOnUiThread {
                val rootView = findViewById<View>(android.R.id.content)
                // Targets: Carbs ~250g, Fats ~70g, Protein ~150g
                updateCard(rootView, R.id.cardCarbs, "Carbs", carbs, 100.0, 300.0, "g")
                updateCard(rootView, R.id.cardFats, "Fats", fats, 40.0, 90.0, "g")
                updateCard(rootView, R.id.cardProtein, "Protein", protein, 50.0, 150.0, "g")

                // Update Summary
                val tvSummary = findViewById<TextView>(R.id.tvAnalysisSummary)
                val sb = StringBuilder()
                
                if (carbs < 100.0) sb.append("Carb intake is low, energy might be low. ")
                else if (carbs > 300.0) sb.append("Carb intake is high. ")
                else sb.append("Carbohydrate levels are balanced. ")
                
                if (protein < 50.0) sb.append("Protein boost needed for muscle repair. ")
                else sb.append("Protein intake is distinctively good. ")
                
                if (fats < 40.0) sb.append("Healthy fats are needed for hormone balance.")
                else if (fats > 90.0) sb.append("Fat intake is on the higher side.")
                else sb.append("Fat intake is within a healthy range.")
                
                tvSummary.text = sb.toString()
            }
        }.start()
    }
    
    private fun updateCard(view: View, cardId: Int, name: String, current: Double, min: Double, optimal: Double, unit: String) {
        val card = view.findViewById<android.view.View>(cardId)
        val tvStatus = card.findViewById<android.widget.TextView>(resources.getIdentifier("tvStatus$name", "id", packageName))
        val tvSeverity = card.findViewById<android.widget.TextView>(resources.getIdentifier("tvSeverity$name", "id", packageName))
        val ivIcon = card.findViewById<android.widget.ImageView>(resources.getIdentifier("ivIcon$name", "id", packageName))
        
        var status = ""
        var severity = ""
        var color = 0
        var iconRes = 0

        // Simple logic: < min = deficient/low, > optimal = high (maybe?), between = optimal
        // For simplicity, let's keep < min = deficient, but also check if > max roughly? 
        // Let's stick to the "optimal" threshold acting as a "Good" marker.
        // Actually, logic: < min (Deficient), < optimal (Low), >= optimal (Good/High)
        
        if (current < min) {
            status = "low"
            severity = " • lower than recommended"
            color = android.graphics.Color.parseColor("#EF4444") // Red
            iconRes = R.drawable.ic_alert
        } else if (current < optimal) {
             status = "moderate"
             severity = " • can be improved"
             color = android.graphics.Color.parseColor("#F59E0B") // Amber
             iconRes = R.drawable.ic_warning
        } else {
             status = "optimal"
             severity = ""
             color = android.graphics.Color.parseColor("#0FA176") // Green
             iconRes = R.drawable.ic_check_circle_green
        }

        if (tvStatus != null) {
            tvStatus.text = status
            tvStatus.setTextColor(color)
        }
        if (tvSeverity != null) {
            tvSeverity.text = severity
        }
        if (ivIcon != null) {
             ivIcon.setImageResource(iconRes)
             ivIcon.setColorFilter(color)
        }
        
        // Update Click Listener with Real Status
        card.setOnClickListener {
             openDetail(name, status, getSymptom(name, status))
        }
    }
    
    private fun getSymptom(name: String, status: String): String {
        if (status == "optimal") return "Good balance maintained."
        return when(name) {
            "Carbs" -> "Low energy, brain fog, fatigue."
            "Fats" -> "Hormonal imbalance, dry skin, vitamin absorption issues."
            "Protein" -> "Muscle loss, slow recovery, hair thinning."
            else -> "Dietary imbalance symptoms."
        }
    }
}
