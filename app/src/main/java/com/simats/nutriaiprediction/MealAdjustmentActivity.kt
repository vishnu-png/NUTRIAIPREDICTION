package com.simats.nutriaiprediction

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import org.json.JSONObject

class MealAdjustmentActivity : AppCompatActivity() {

    private lateinit var rvSuggestions: RecyclerView
    private lateinit var adapter: SuggestionAdapter
    private val suggestions = mutableListOf<FoodSuggestion>()
    private var userId: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_meal_adjustment)

        findViewById<ImageView>(R.id.ivBack).setOnClickListener { finish() }

        rvSuggestions = findViewById(R.id.rvSuggestions)
        rvSuggestions.layoutManager = LinearLayoutManager(this)
        adapter = SuggestionAdapter(suggestions) { food ->
            addFoodToLog(food)
        }
        rvSuggestions.adapter = adapter

        val prefs = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)
        userId = prefs.getString("USER_ID", "") ?: ""

        fetchDailyStats()
    }

    private fun fetchDailyStats() {
        if (userId.isEmpty()) return

        Thread {
            try {
                // 1. Fetch Today's Meals
                val result = ApiClient.getJson("/get_meals.php", mapOf("user_id" to userId))
                val meals = result.json?.optJSONArray("items")

                var totalPro = 0.0
                var totalCarb = 0.0
                var totalFat = 0.0

                if (result.ok && meals != null) {
                    for (i in 0 until meals.length()) {
                        val obj = meals.optJSONObject(i) ?: continue
                        if (obj.optInt("is_eaten", 0) == 1) {
                            totalPro += obj.optDouble("protein")
                            totalCarb += obj.optDouble("carbs")
                            totalFat += obj.optDouble("fat")
                        }
                    }
                }

                // 2. Fetch Goals (from Prefs)
                val prefs = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)
                val goalPro = prefs.getInt("TARGET_PRO", 150).toDouble()
                val goalCarb = prefs.getInt("TARGET_CARBS", 250).toDouble()
                val goalFat = prefs.getInt("TARGET_FAT", 70).toDouble()

                // 3. Calculate Remainder
                val remPro = (goalPro - totalPro).coerceAtLeast(0.0)
                val remCarb = (goalCarb - totalCarb).coerceAtLeast(0.0)
                val remFat = (goalFat - totalFat).coerceAtLeast(0.0)

                runOnUiThread {
                    updateUI(remPro, remCarb, remFat, goalPro, goalCarb, goalFat)
                    generateSuggestions(remPro, remCarb, remFat)
                }

            } catch (e: Exception) {
                e.printStackTrace()
            }
        }.start()
    }

    private fun updateUI(remPro: Double, remCarb: Double, remFat: Double, goalPro: Double, goalCarb: Double, goalFat: Double) {
        val pbPro = findViewById<ProgressBar>(R.id.pbProRem)
        val tvPro = findViewById<TextView>(R.id.tvProRem)
        
        val pbCarb = findViewById<ProgressBar>(R.id.pbCarbsRem)
        val tvCarb = findViewById<TextView>(R.id.tvCarbsRem)
        
        val pbFat = findViewById<ProgressBar>(R.id.pbFatRem)
        val tvFat = findViewById<TextView>(R.id.tvFatRem)

        // Calculate INVERSE progress for "Remaining" (Full bar = 100% remaining? No, typical is fill up as you eat)
        // Let's maximize the bar if 100% remaining. 
        // Logic: Progress = % Remaining
        
        pbPro.progress = ((remPro / goalPro) * 100).toInt()
        tvPro.text = "${remPro.toInt()}g left"

        pbCarb.progress = ((remCarb / goalCarb) * 100).toInt()
        tvCarb.text = "${remCarb.toInt()}g left"

        pbFat.progress = ((remFat / goalFat) * 100).toInt()
        tvFat.text = "${remFat.toInt()}g left"
    }

    private fun generateSuggestions(proRem: Double, carbRem: Double, fatRem: Double) {
        suggestions.clear()
        
        // Simulating robust search logic locally for now
        // Ideally we query "suggest_food.php"
        
        if (proRem > 10) {
            suggestions.add(FoodSuggestion("Whey Protein Scatter", 25.0, 2.0, 1.0, 120))
            suggestions.add(FoodSuggestion("Grilled Chicken Breast (100g)", 31.0, 0.0, 3.6, 165))
            suggestions.add(FoodSuggestion("Boiled Eggs (2)", 12.0, 1.0, 10.0, 150))
        }
        
        if (carbRem > 20) {
            suggestions.add(FoodSuggestion("Banana (Large)", 1.0, 27.0, 0.3, 105))
            suggestions.add(FoodSuggestion("Oatmeal (1 Cup)", 6.0, 28.0, 2.5, 150))
            suggestions.add(FoodSuggestion("Apple (Medium)", 0.0, 25.0, 0.0, 95))
        }
        
        if (fatRem > 10) {
            suggestions.add(FoodSuggestion("Almonds (10)", 2.5, 2.0, 6.0, 70))
            suggestions.add(FoodSuggestion("Peanut Butter (1 tbsp)", 4.0, 3.0, 8.0, 90))
        }
        
        // Fallback
        if (suggestions.isEmpty()) {
            suggestions.add(FoodSuggestion("Mixed Salad", 2.0, 5.0, 0.0, 40))
        }

        adapter.notifyDataSetChanged()
    }

    private fun addFoodToLog(food: FoodSuggestion) {
        if (userId.isEmpty()) return
        Toast.makeText(this, "Adding ${food.name}...", Toast.LENGTH_SHORT).show()
        
        Thread {
            try {
                // Call add_meal_log.php
                // params: user_id, meal_type (Snack), food_name, quantity (1), calories, protein, carbs, fat
                val params = mapOf(
                    "user_id" to userId,
                    "meal_type" to "Snack", // Defaulting to Snack for adjustments
                    "food_name" to food.name,
                    "quantity" to "1",
                    "calories" to food.cals.toString(),
                    "protein" to food.pro.toString(),
                    "carbs" to food.carb.toString(),
                    "fat" to food.fat.toString()
                )
                
                val result = ApiClient.postForm("/add_meal_log.php", params)
                
                runOnUiThread {
                    if (result.ok) {
                        Toast.makeText(this, "Added to Home Dashboard!", Toast.LENGTH_LONG).show()
                        fetchDailyStats() // Refresh locally
                    } else {
                        Toast.makeText(this, "Failed to add", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }.start()
    }

    // Inner Classes
    data class FoodSuggestion(val name: String, val pro: Double, val carb: Double, val fat: Double, val cals: Int)

    class SuggestionAdapter(
        private val list: List<FoodSuggestion>,
        private val onAddClick: (FoodSuggestion) -> Unit
    ) : RecyclerView.Adapter<SuggestionAdapter.Holder>() {

        class Holder(v: View) : RecyclerView.ViewHolder(v) {
            val tvName: TextView = v.findViewById(R.id.tvFoodName)
            val tvMacros: TextView = v.findViewById(R.id.tvFoodMacros)
            val btnAdd: ImageView = v.findViewById(R.id.btnAdd)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
            val view = LayoutInflater.from(parent.context).inflate(R.layout.item_suggestion, parent, false)
            return Holder(view)
        }

        override fun onBindViewHolder(holder: Holder, position: Int) {
            val item = list[position]
            holder.tvName.text = item.name
            holder.tvMacros.text = "${item.cals} kcal • P: ${item.pro}g • C: ${item.carb}g • F: ${item.fat}g"
            holder.btnAdd.setOnClickListener { onAddClick(item) }
        }

        override fun getItemCount() = list.size
    }
}
