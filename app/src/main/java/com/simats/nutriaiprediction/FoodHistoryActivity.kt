package com.simats.nutriaiprediction

import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import org.json.JSONObject

class FoodHistoryActivity : AppCompatActivity() {

    private lateinit var adapter: FoodHistoryAdapter
    private val foodList = mutableListOf<HistoryFoodItem>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Force Light
        androidx.appcompat.app.AppCompatDelegate.setDefaultNightMode(androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_NO)
        setContentView(R.layout.activity_food_history)

        findViewById<ImageView>(R.id.ivBack).setOnClickListener { finish() }

        val rv = findViewById<RecyclerView>(R.id.rvFoodHistory)
        rv.layoutManager = LinearLayoutManager(this)
        adapter = FoodHistoryAdapter(foodList)
        rv.adapter = adapter

        fetchFoodHistory()
    }

    private fun fetchFoodHistory() {
        val progressBar = findViewById<View>(R.id.progressBar)
        val tvNoHistory = findViewById<View>(R.id.tvNoHistory)
        
        progressBar.visibility = View.VISIBLE
        
        val prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE)
        val userId = prefs.getString("USER_ID", "") ?: ""

        if (userId.isEmpty()) {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show()
            progressBar.visibility = View.GONE
            return
        }

        Thread {
            try {
                // Determine if we have a specific endpoint or reuse get_meals
                // Using get_meals.php as used in HomeFragment
                val result = ApiClient.getJson("/get_meals.php", mapOf("user_id" to userId))
                val meals = result.json?.optJSONArray("items")
                
                runOnUiThread {
                    progressBar.visibility = View.GONE
                    if (result.ok && meals != null && meals.length() > 0) {
                        foodList.clear()
                        for (i in 0 until meals.length()) {
                            val obj = meals.optJSONObject(i)
                            // Filter for eaten items only if preferred, but "History" might mean all logged
                            // HomeFragment filters by is_eaten == 1. Let's do same.
                            if (obj.optInt("is_eaten", 0) == 1) {
                                foodList.add(parseFoodItem(obj))
                            }
                        }
                        
                        // Sort by date descending (newest first)
                        // Assuming 'created_at' or 'date' field exists. If not, list order might be creation order.
                        // Ideally we check for a date field.
                        
                        if (foodList.isEmpty()) {
                            tvNoHistory.visibility = View.VISIBLE
                        } else {
                            adapter.notifyDataSetChanged()
                            tvNoHistory.visibility = View.GONE
                        }
                    } else {
                        tvNoHistory.visibility = View.VISIBLE
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
                runOnUiThread {
                    progressBar.visibility = View.GONE
                    Toast.makeText(this, "Error fetching history", Toast.LENGTH_SHORT).show()
                }
            }
        }.start()
    }

    private fun parseFoodItem(obj: JSONObject): HistoryFoodItem {
        return HistoryFoodItem(
            name = obj.optString("food_name", "Unknown Food"),
            calories = obj.optInt("calories", 0),
            date = obj.optString("date", "Unknown Date") // Adjust key if needed based on API
        )
    }
}

data class HistoryFoodItem(
    val name: String,
    val calories: Int,
    val date: String
)
