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

        findViewById<View>(R.id.cardIron).setOnClickListener {
            openDetail("Iron", "deficient", "High fatigue risk")
        }

        findViewById<View>(R.id.cardCalcium).setOnClickListener {
             openDetail("Calcium", "low", "Weak bones risk")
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

            var iron = 0.0
            var calcium = 0.0
            var vitD = 0.0
            var protein = 0.0
            
            if (items != null) {
                for (i in 0 until items.length()) {
                    val item = items.optJSONObject(i)
                    if (item.optInt("is_eaten") == 1) {
                        iron += item.optDouble("iron", 0.0)
                        calcium += item.optDouble("calcium", 0.0)
                        vitD += item.optDouble("vitamin_d", 0.0)
                        protein += item.optDouble("protein", 0.0)
                    }
                }
            }

            runOnUiThread {
                val rootView = findViewById<View>(android.R.id.content)
                updateCard(rootView, R.id.cardIron, "Iron", iron, 8.0, 18.0, "mg")
                updateCard(rootView, R.id.cardCalcium, "Calcium", calcium, 500.0, 1000.0, "mg")
                updateCard(rootView, R.id.cardProtein, "Protein", protein, 50.0, 150.0, "g")

                // Update Summary
                val tvSummary = findViewById<TextView>(R.id.tvAnalysisSummary)
                val sb = StringBuilder()
                if (iron < 8.0) sb.append("Your Iron levels are low, causing potential fatigue. ")
                else sb.append("Iron levels are good. ")
                
                if (protein < 50.0) sb.append("Protein intake needs a boost for muscle repair. ")
                else sb.append("Protein intake is optimal. ")
                
                if (calcium < 500.0) sb.append("Calcium is below target.")
                else sb.append("Bone health (Calcium) is on track.")
                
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

        if (current < min) {
            status = "deficient"
            severity = " • moderate severity"
            color = android.graphics.Color.parseColor("#EF4444") // Red
            iconRes = R.drawable.ic_alert // Need to ensure exists, or generic
        } else if (current < optimal) {
             status = "low"
             severity = " • mild severity"
             color = android.graphics.Color.parseColor("#F59E0B") // Amber
             iconRes = R.drawable.ic_warning // Need to ensure exists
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
        if (status == "optimal") return "Good health maintained."
        return when(name) {
            "Iron" -> "Fatigue, pale skin, weakness."
            "Calcium" -> "Muscle cramps, weak nails."
            "Vitamin D" -> "Bone pain, mood changes."
            "Protein" -> "Muscle loss, hair thinning."
            else -> "General deficiency symptoms."
        }
    }
}
