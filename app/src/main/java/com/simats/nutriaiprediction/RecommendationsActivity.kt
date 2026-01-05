package com.simats.nutriaiprediction

import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class RecommendationsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_recommendations)

        findViewById<ImageView>(R.id.ivBack).setOnClickListener { finish() }
        
        generateRecommendations()
    }

    private fun generateRecommendations() {
        val prefs = getSharedPreferences("UserPrefs", android.content.Context.MODE_PRIVATE)
        val userId = prefs.getString("USER_ID", "") ?: return
        val container = findViewById<android.widget.LinearLayout>(R.id.plansContainer)
        val tvFocus = findViewById<TextView>(R.id.tvFocus)

        Thread {
            val result = ApiClient.getJson("/generate_remedy_plans.php", mapOf("user_id" to userId))
            val json = result.json

            runOnUiThread {
                if (json != null) {
                    val focus = json.optString("focus_nutrient", "General")
                    val plans = json.optJSONArray("plans")
                    
                    tvFocus.text = "Focus: ${focus.replace("_", " ").capitalize()} • Diet: ${json.optString("user_diet")}"
                    container.removeAllViews()
                    container.addView(tvFocus)

                    if (plans != null) {
                        for (i in 0 until plans.length()) {
                            val plan = plans.optJSONObject(i)
                            addPlanCard(container, plan)
                        }
                    } else {
                         tvFocus.text = "No specific plans generated. You seem balanced!"
                    }
                } else {
                    tvFocus.text = "Failed to load plans."
                }
            }
        }.start()
    }

    private fun addPlanCard(container: android.widget.LinearLayout, plan: org.json.JSONObject) {
        val context = container.context
        val card = androidx.cardview.widget.CardView(context)
        val params = android.widget.LinearLayout.LayoutParams(
            android.view.ViewGroup.LayoutParams.MATCH_PARENT, 
            android.view.ViewGroup.LayoutParams.WRAP_CONTENT
        )
        params.setMargins(0, 0, 0, 40)
        card.layoutParams = params
        card.radius = 30f
        card.cardElevation = 8f
        card.setCardBackgroundColor(android.graphics.Color.WHITE)

        val layout = android.widget.LinearLayout(context)
        layout.orientation = android.widget.LinearLayout.VERTICAL
        layout.padding = 50 // roughly 20dp

        // Title Row
        val titleRow = android.widget.LinearLayout(context)
        titleRow.orientation = android.widget.LinearLayout.HORIZONTAL
        titleRow.gravity = android.view.Gravity.CENTER_VERTICAL
        
        val title = TextView(context)
        title.text = "Plan ${plan.optString("id")}: ${plan.optString("title")}"
        title.textSize = 20f
        title.setTypeface(null, android.graphics.Typeface.BOLD)
        title.setTextColor(android.graphics.Color.parseColor("#111827"))
        
        titleRow.addView(title)
        layout.addView(titleRow)

        // Description
        val desc = TextView(context)
        desc.text = plan.optString("description")
        desc.setTextColor(android.graphics.Color.parseColor("#6B7280"))
        desc.textSize = 14f
        val descParams = android.widget.LinearLayout.LayoutParams(
            android.view.ViewGroup.LayoutParams.WRAP_CONTENT,
            android.view.ViewGroup.LayoutParams.WRAP_CONTENT
        )
        descParams.setMargins(0, 16, 0, 0)
        desc.layoutParams = descParams
        layout.addView(desc)

        // Tags
        val tagsArr = plan.optJSONArray("tags")
        val tagsText = StringBuilder()
        if (tagsArr != null) {
            for(j in 0 until tagsArr.length()) {
                if (j > 0) tagsText.append(" • ")
                tagsText.append(tagsArr.getString(j))
            }
        }
        val tags = TextView(context)
        tags.text = tagsText.toString()
        tags.setTextColor(android.graphics.Color.parseColor("#0FA176"))
        tags.textSize = 12f
        tags.setTypeface(null, android.graphics.Typeface.BOLD)
        val tagParams = android.widget.LinearLayout.LayoutParams(
             android.view.ViewGroup.LayoutParams.WRAP_CONTENT,
             android.view.ViewGroup.LayoutParams.WRAP_CONTENT
        )
        tagParams.setMargins(0, 24, 0, 0)
        tags.layoutParams = tagParams
        layout.addView(tags)

        card.addView(layout)
        
        // Click to open details
        card.setOnClickListener {
            val intent = android.content.Intent(this, PlanDetailActivity::class.java)
            intent.putExtra("PLAN_TITLE", plan.optString("title"))
            intent.putExtra("PLAN_ITEMS", plan.optJSONArray("items").toString())
            startActivity(intent)
        }

        container.addView(card)
    }
}

// Extension for padding helper if creating views programmatically
private var android.view.View.padding: Int
    get() = paddingLeft
    set(value) = setPadding(value, value, value, value)
