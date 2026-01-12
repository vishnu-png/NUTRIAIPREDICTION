package com.simats.nutriaiprediction

import android.content.Intent
import android.os.Bundle
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton
import org.json.JSONArray
import org.json.JSONObject
import android.widget.TextView
import android.widget.ProgressBar
import android.widget.RelativeLayout
import android.widget.FrameLayout

class NutritionReportActivity : AppCompatActivity() {
    private val mealGroups = mutableMapOf<String, MutableList<JSONObject>>()
    // Use Double for all values to avoid type inference issues with mixed Int/Double
    private val nutrientTotals = mutableMapOf<String, Double>("calories" to 0.0, "protein" to 0.0, "carbs" to 0.0, "fat" to 0.0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_nutrition_report)

        val btnRunAnalysis = findViewById<AppCompatButton>(R.id.btnRunAnalysis)
        val layBack = findViewById<LinearLayout>(R.id.layBack)

        btnRunAnalysis.setOnClickListener {
            val intent = Intent(this, AiAnalysisLoadingActivity::class.java)
            
            // Pass Live Heart Rate if available (passed from Dashboard)
            // Fix: Use getIntent() to avoid shadowing by the new 'intent' variable above if it were declared before,
            // but here 'intent' is declared right above. Wait, the 'intent' variable is declared on line 28.
            // The value we want is in the *Activity's* intent, not the new one we just made.
            val liveHr = getIntent().getIntExtra("LIVE_HEART_RATE", 0)
            intent.putExtra("LIVE_HEART_RATE", liveHr)
            
            // Pass Nutrition Totals
            intent.putExtra("NUTRITION_CALS", nutrientTotals["calories"] ?: 0.0)
            intent.putExtra("NUTRITION_PRO", nutrientTotals["protein"] ?: 0.0)
            intent.putExtra("NUTRITION_CARBS", nutrientTotals["carbs"] ?: 0.0)
            intent.putExtra("NUTRITION_FAT", nutrientTotals["fat"] ?: 0.0)
            
            startActivity(intent)
        }

        layBack.setOnClickListener {
            finish()
        }
        
        // Remove placeholder cards
        findViewById<LinearLayout>(R.id.layMeals).removeAllViews()
        
        fetchMealData()
    }

    private fun fetchMealData() {
        val prefs = getSharedPreferences("UserPrefs", android.content.Context.MODE_PRIVATE)
        val userId = prefs.getString("USER_ID", "") ?: ""
        
        if (userId.isEmpty()) return

        Thread {
            val result = ApiClient.getJson("/get_meals.php", mapOf("user_id" to userId))
            val meals = result.json?.optJSONArray("items")

            if (result.ok && meals != null) {
                // Reset data
                mealGroups.clear()
                nutrientTotals["calories"] = 0.0
                nutrientTotals["protein"] = 0.0
                nutrientTotals["carbs"] = 0.0
                nutrientTotals["fat"] = 0.0
                
                // Process Data
                val len = meals.length()
                for (i in 0 until len) {
                    val obj = meals.optJSONObject(i) ?: continue
                    val isEaten = obj.optInt("is_eaten", 0) == 1
                     
                    if (isEaten) {
                        val type = obj.optString("meal_type", "Snack").capitalize()
                        if (!mealGroups.containsKey(type)) {
                            mealGroups[type] = mutableListOf()
                        }
                        mealGroups[type]?.add(obj)
                        
                        // We use safe calls or default to 0.0
                        val cals = obj.optInt("calories").toDouble()
                        val pro = obj.optDouble("protein")
                        val carbs = obj.optDouble("carbs")
                        val fat = obj.optDouble("fat")

                        nutrientTotals["calories"] = (nutrientTotals["calories"] ?: 0.0) + cals
                        nutrientTotals["protein"] = (nutrientTotals["protein"] ?: 0.0) + pro
                        nutrientTotals["carbs"] = (nutrientTotals["carbs"] ?: 0.0) + carbs
                        nutrientTotals["fat"] = (nutrientTotals["fat"] ?: 0.0) + fat
                    }
                }

                runOnUiThread {
                    updateUI()
                }
            }
        }.start()
    }
    
    private fun updateUI() {
        // 1. Update Meal List
        val layMeals = findViewById<LinearLayout>(R.id.layMeals)
        layMeals.removeAllViews()
        
        if (mealGroups.isEmpty()) {
            val emptyView = android.widget.TextView(this)
            emptyView.text = "No meals logged today."
            emptyView.setPadding(0, 32, 0, 32)
            layMeals.addView(emptyView)
        } else {
            // Sort keys to have order: Breakfast, Lunch, Dinner, Snack if possible, else alphabetical
            val orderedKeys = listOf("Breakfast", "Lunch", "Dinner", "Snack")
            val sortedKeys = mealGroups.keys.sortedBy { key -> 
                val index = orderedKeys.indexOf(key)
                if (index == -1) 99 else index
            }

            for (type in sortedKeys) {
                val list = mealGroups[type] ?: continue
                var cals = 0
                // Build subtitle (e.g., "Eggs, Toast...")
                val itemsSummary = list.joinToString(", ") { it.optString("food_name") }
                list.forEach { cals += it.optInt("calories") }
                
                addMealCard(layMeals, type, itemsSummary, cals)
            }
        }
        
        // 2. Update Nutrient Bars
        updateNutrients()
        
        // Save Daily Totals for History
        saveDailyNutrition()
        
        // 3. Update Summary Text
        // 3. Update Summary Text
        val summaryText = findViewById<TextView>(R.id.tvSummaryText)
        val mealCount = mealGroups.values.sumOf { it.size }
        summaryText.text = "You've logged $mealCount meals today. Keep it up!"
        // The layout doesn't have an ID for the text inside cardSummary, let's look at XML or just use finding by traversal/index isn't safe.
        // I will trust the user simply wants the data shown in graphs/lists first. 
        // Or I can replace the text if I add an ID to xml, but XML edit is extra step.
        // Let's check XML content again for IDs.
        // XML had: cardSummary -> LinearLayout -> LinearLayout(Title) + TextView(Body). The Body TextView didn't have ID.
        // I will skip updating the summary text for now or try to finding it.
    }
    
    private fun addMealCard(parent: LinearLayout, title: String, summary: String, calories: Int) {
        // Let's build Programmatically to match the XML structure for "Breakfast" card.
        
        val card = androidx.cardview.widget.CardView(this)
        val params = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
        params.bottomMargin = dpToPx(12)
        card.layoutParams = params
        card.radius = dpToPx(16).toFloat()
        card.cardElevation = 0f
        card.setCardBackgroundColor(android.graphics.Color.WHITE)
        
        val container = LinearLayout(this)
        container.orientation = LinearLayout.HORIZONTAL
        container.gravity = android.view.Gravity.CENTER_VERTICAL
        container.setPadding(dpToPx(16), dpToPx(16), dpToPx(16), dpToPx(16))
        
        // Icon
        val iconFrame = android.widget.FrameLayout(this)
        iconFrame.layoutParams = LinearLayout.LayoutParams(dpToPx(48), dpToPx(48))
        iconFrame.background = androidx.core.content.ContextCompat.getDrawable(this, R.drawable.bg_icon_circle)
        iconFrame.backgroundTintList = android.content.res.ColorStateList.valueOf(getIconBgColor(title))
        
        val icon = android.widget.ImageView(this)
        val iconParams = android.widget.FrameLayout.LayoutParams(dpToPx(24), dpToPx(24))
        iconParams.gravity = android.view.Gravity.CENTER
        icon.layoutParams = iconParams
        icon.setImageResource(getIconRes(title))
        icon.imageTintList = android.content.res.ColorStateList.valueOf(getIconTintColor(title))
        iconFrame.addView(icon)
        
        container.addView(iconFrame)
        
        // Text
        val textLayout = LinearLayout(this)
        textLayout.orientation = LinearLayout.VERTICAL
        val textParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        textParams.marginStart = dpToPx(16)
        textLayout.layoutParams = textParams
        
        val tvTitle = android.widget.TextView(this)
        tvTitle.text = title
        tvTitle.setTypeface(null, android.graphics.Typeface.BOLD)
        tvTitle.setTextColor(android.graphics.Color.parseColor("#111827"))
        
        val tvDesc = android.widget.TextView(this)
        tvDesc.text = if (summary.length > 30) summary.take(27) + "..." else summary
        tvDesc.textSize = 12f
        tvDesc.setTextColor(android.graphics.Color.parseColor("#6B7280"))
        
        textLayout.addView(tvTitle)
        textLayout.addView(tvDesc)
        container.addView(textLayout)
        
        // Calories
        val tvCals = android.widget.TextView(this)
        tvCals.text = "$calories kcal"
        tvCals.setTypeface(null, android.graphics.Typeface.BOLD)
        tvCals.setTextColor(android.graphics.Color.parseColor("#4B5563"))
        container.addView(tvCals)
        
        card.addView(container)
        
        // Click Listener
        card.setOnClickListener {
            showMealDetails(title)
        }
        
        parent.addView(card)
    }
    
    private fun showMealDetails(mealType: String) {
        val list = mealGroups[mealType] ?: return

        val dialog = com.google.android.material.bottomsheet.BottomSheetDialog(this)
        val sheetView = layoutInflater.inflate(R.layout.sheet_meal_details, null)
        dialog.setContentView(sheetView)
        
        val tvTitle = sheetView.findViewById<TextView>(R.id.tvSheetTitle)
        val btnClose = sheetView.findViewById<android.view.View>(R.id.btnSheetClose)
        val layContent = sheetView.findViewById<LinearLayout>(R.id.laySheetContent)
        
        tvTitle.text = "$mealType Details"
        
        btnClose.setOnClickListener {
            dialog.dismiss()
        }
        
        // Populate List
        for (item in list) {
            val itemView = LinearLayout(this)
            val itemParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            itemParams.bottomMargin = dpToPx(16)
            itemView.layoutParams = itemParams
            itemView.orientation = LinearLayout.VERTICAL
            
            // Food Name & Cals
            val row1 = LinearLayout(this)
            row1.orientation = LinearLayout.HORIZONTAL
            
            val tvFood = TextView(this)
            tvFood.text = item.optString("food_name")
            tvFood.setTypeface(null, android.graphics.Typeface.BOLD)
            tvFood.setTextColor(android.graphics.Color.parseColor("#111827"))
            tvFood.textSize = 16f
            val paramsFood = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            tvFood.layoutParams = paramsFood
            
            val tvCals = TextView(this)
            tvCals.text = "${item.optInt("calories")} kcal"
            tvCals.setTypeface(null, android.graphics.Typeface.BOLD)
            tvCals.setTextColor(android.graphics.Color.parseColor("#0FA176"))
            
            row1.addView(tvFood)
            row1.addView(tvCals)
            itemView.addView(row1)
            
            // Serving Info
            val tvServing = TextView(this)
            tvServing.text = "${item.optInt("quantity")} serving" 
            tvServing.textSize = 13f
            tvServing.setTextColor(android.graphics.Color.parseColor("#6B7280"))
            itemView.addView(tvServing)
            
            // Macros
            val rowMacros = LinearLayout(this)
            rowMacros.orientation = LinearLayout.HORIZONTAL
            rowMacros.setPadding(0, dpToPx(4), 0, 0)
            
            val pro = item.optDouble("protein")
            val carbs = item.optDouble("carbs")
            val fat = item.optDouble("fat")
            
            val tvMacros = TextView(this)
            tvMacros.text = "P: ${pro}g   C: ${carbs}g   F: ${fat}g"
            tvMacros.textSize = 13f
            tvMacros.setTextColor(android.graphics.Color.parseColor("#4B5563"))
            
            rowMacros.addView(tvMacros)
            itemView.addView(rowMacros)
            
            // Divider
            val divider = android.view.View(this)
            val divParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dpToPx(1))
            divParams.topMargin = dpToPx(12)
            divider.layoutParams = divParams
            divider.setBackgroundColor(android.graphics.Color.parseColor("#F3F4F6"))
            
            itemView.addView(divider)
            
            layContent.addView(itemView)
        }
        
        dialog.show()
    }
    
    private fun updateNutrients() {
        val prefs = getSharedPreferences("UserPrefs", android.content.Context.MODE_PRIVATE)
        val targetCal = prefs.getInt("TARGET_CALORIES", 2200).toDouble()
        
        // Calculate Goals based on 50/20/30 split (Same as Backend)
        val goalPro = (targetCal * 0.20) / 4.0
        val goalCarbs = (targetCal * 0.50) / 4.0
        val goalFat = (targetCal * 0.30) / 9.0
        
        val totalPro = nutrientTotals["protein"] as Double
        val totalCarbs = nutrientTotals["carbs"] as Double
        val totalFat = nutrientTotals["fat"] as Double
        val totalCal = nutrientTotals["calories"] as Double
        
        val cardNutrients = findViewById<androidx.cardview.widget.CardView>(R.id.cardNutrients)
        val container = cardNutrients.getChildAt(0) as? LinearLayout ?: return
        
        // Protein
        val relPro = container.getChildAt(0) as? android.widget.RelativeLayout
        val tvProVal = relPro?.getChildAt(1) as? android.widget.TextView 
        val pbPro = container.getChildAt(1) as? android.widget.ProgressBar
        
        val proPct = ((totalPro / goalPro) * 100).toInt()
        tvProVal?.text = "$proPct% (${totalPro.toInt()}/${goalPro.toInt()}g)"
        pbPro?.progress = proPct.coerceAtMost(100)
        
        // Carbs
        val relCarbs = container.getChildAt(2) as? android.widget.RelativeLayout
        val tvCarbsVal = relCarbs?.getChildAt(1) as? android.widget.TextView
        val pbCarbs = container.getChildAt(3) as? android.widget.ProgressBar
        
        val carbsPct = ((totalCarbs / goalCarbs) * 100).toInt()
        tvCarbsVal?.text = "$carbsPct% (${totalCarbs.toInt()}/${goalCarbs.toInt()}g)"
        pbCarbs?.progress = carbsPct.coerceAtMost(100)
        
        // Fats
        val relFat = container.getChildAt(4) as? android.widget.RelativeLayout
        val tvFatVal = relFat?.getChildAt(1) as? android.widget.TextView
        val pbFat = container.getChildAt(5) as? android.widget.ProgressBar
        
        val fatPct = ((totalFat / goalFat) * 100).toInt()
        tvFatVal?.text = "$fatPct% (${totalFat.toInt()}/${goalFat.toInt()}g)"
        pbFat?.progress = fatPct.coerceAtMost(100)
        
        // Update Summary Text
        val calPct = ((totalCal / targetCal) * 100).toInt()
        val tvSummary = findViewById<TextView>(R.id.tvSummaryText)
        
        var summary = "You've consumed ${totalCal.toInt()} of ${targetCal.toInt()} kcal today ($calPct%).\n"
        if (calPct < 50) summary += "You are well below your target. Try to have a good meal!"
        else if (calPct in 50..90) summary += "You are on track! Keep going."
        else if (calPct in 90..110) summary += "Perfect! You hit your daily goal."
        else summary += "You strictly exceeded your goal. Watch out!"
        
        tvSummary.text = summary
    }

    private fun dpToPx(dp: Int): Int {
        return (dp * resources.displayMetrics.density).toInt()
    }
    
    private fun getIconBgColor(type: String): Int {
        return when(type) {
            "Breakfast" -> android.graphics.Color.parseColor("#FFF3E0")
            "Lunch" -> android.graphics.Color.parseColor("#E8F5E9")
            "Dinner" -> android.graphics.Color.parseColor("#E3F2FD")
            else -> android.graphics.Color.parseColor("#FFEBEE")
        }
    }
    
    private fun getIconTintColor(type: String): Int {
        return when(type) {
            "Breakfast" -> android.graphics.Color.parseColor("#E65100")
            "Lunch" -> android.graphics.Color.parseColor("#2E7D32")
            "Dinner" -> android.graphics.Color.parseColor("#1565C0")
            else -> android.graphics.Color.parseColor("#C62828")
        }
    }
    
    private fun getIconRes(type: String): Int {
        // Assuming access to resources, using reflection or provided drawable names
        return when(type) {
            "Breakfast" -> R.drawable.ic_coffee
            "Lunch" -> R.drawable.ic_meal // Assuming this exists from XML
            "Dinner" -> R.drawable.ic_steak_red // Or similar
            else -> R.drawable.ic_apple
        }
    }

    private fun String.capitalize(): String {
        return this.replaceFirstChar { if (it.isLowerCase()) it.titlecase(java.util.Locale.getDefault()) else it.toString() }
    }
    
    private fun saveDailyNutrition() {
        val prefs = getSharedPreferences("NutritionHistory", android.content.Context.MODE_PRIVATE)
        val sdf = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
        val today = sdf.format(java.util.Date())
        
        val cals = nutrientTotals["calories"]?.toInt() ?: 0
        val pro = nutrientTotals["protein"]?.toInt() ?: 0
        val carbs = nutrientTotals["carbs"]?.toInt() ?: 0
        val fat = nutrientTotals["fat"]?.toInt() ?: 0
        
        // Format: protein|carbs|fats|calories
        val data = "$pro|$carbs|$fat|$cals"
        prefs.edit().putString(today, data).apply()
    }
}
