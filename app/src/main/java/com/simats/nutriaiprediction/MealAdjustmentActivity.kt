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
                
                val today = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(java.util.Date())

                if (result.ok && meals != null) {
                    for (i in 0 until meals.length()) {
                        val obj = meals.optJSONObject(i) ?: continue
                        // Filter by TODAY's date
                        if (obj.optString("date") == today && obj.optInt("is_eaten", 0) == 1) {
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

        pbPro.progress = if (goalPro > 0) ((remPro / goalPro) * 100).toInt() else 0
        tvPro.text = "${remPro.toInt()}g left"

        pbCarb.progress = if (goalCarb > 0) ((remCarb / goalCarb) * 100).toInt() else 0
        tvCarb.text = "${remCarb.toInt()}g left"

        pbFat.progress = if (goalFat > 0) ((remFat / goalFat) * 100).toInt() else 0
        tvFat.text = "${remFat.toInt()}g left"
    }

    private fun generateSuggestions(proRem: Double, carbRem: Double, fatRem: Double) {
        suggestions.clear()
        
        // Smarter Logic: Suggest items based on gap size
        
        // --- PROTEIN ---
        if (proRem > 30) {
            suggestions.add(FoodSuggestion("Grilled Chicken Breast (150g)", 46.0, 0.0, 5.0, 250))
            suggestions.add(FoodSuggestion("Fish Fillet (200g)", 40.0, 0.0, 2.0, 180))
        } else if (proRem > 15) {
            suggestions.add(FoodSuggestion("Whey Protein Scoop", 25.0, 2.0, 1.0, 120))
            suggestions.add(FoodSuggestion("Greek Yogurt (1 cup)", 10.0, 6.0, 0.0, 100))
        } else if (proRem > 5) {
            suggestions.add(FoodSuggestion("Boiled Egg (1)", 6.0, 0.5, 5.0, 78))
            suggestions.add(FoodSuggestion("Almonds (Handful)", 6.0, 6.0, 14.0, 160))
        }

        // --- CARBS ---
        if (carbRem > 50) {
            suggestions.add(FoodSuggestion("Brown Rice (1 cup)", 5.0, 45.0, 1.6, 215))
            suggestions.add(FoodSuggestion("Pasta (1.5 cup)", 8.0, 60.0, 2.0, 300))
        } else if (carbRem > 20) {
            suggestions.add(FoodSuggestion("Oatmeal (1 cup)", 6.0, 28.0, 2.5, 150))
            suggestions.add(FoodSuggestion("Banana (Large)", 1.0, 27.0, 0.3, 105))
        } else if (carbRem > 10) {
            suggestions.add(FoodSuggestion("Apple (Medium)", 0.3, 25.0, 0.2, 95))
            suggestions.add(FoodSuggestion("Slice of Bread", 3.0, 15.0, 1.0, 80))
        }

        // --- FATS ---
        if (fatRem > 20) {
             suggestions.add(FoodSuggestion("Avocado (Whole)", 4.0, 17.0, 29.0, 320))
             suggestions.add(FoodSuggestion("Cheese (2 slices)", 8.0, 2.0, 18.0, 220))
        } else if (fatRem > 10) {
             suggestions.add(FoodSuggestion("Peanut Butter (1 tbsp)", 4.0, 3.0, 8.0, 90))
             suggestions.add(FoodSuggestion("Olive Oil (1 tbsp)", 0.0, 0.0, 14.0, 120))
        }

        // Fallback or "Balanced Snack" if gaps are small but exist
        if (suggestions.isEmpty() && (proRem > 0 || carbRem > 0 || fatRem > 0)) {
            suggestions.add(FoodSuggestion("Mixed Salad", 2.0, 5.0, 0.5, 40))
            suggestions.add(FoodSuggestion("Protein Bar", 20.0, 20.0, 5.0, 200))
        }
        
        // Remove exact duplicates if any logic overlap
        // (Simple distinct by name)
        val uniqueSuggestions = suggestions.distinctBy { it.name }.toMutableList()
        suggestions.clear()
        suggestions.addAll(uniqueSuggestions)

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
                
                val result = ApiClient.postForm("add_meal_log.php", params)
                
                runOnUiThread {
                    if (result.ok) {
                        Toast.makeText(this, "Added to Home Dashboard!", Toast.LENGTH_LONG).show()
                        fetchDailyStats() // Refresh locally
                    } else {
                        Toast.makeText(this, "Failed: ${result.errorMessage}", Toast.LENGTH_LONG).show()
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
