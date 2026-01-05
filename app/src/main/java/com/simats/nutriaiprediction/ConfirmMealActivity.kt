package com.simats.nutriaiprediction

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton

class ConfirmMealActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_confirm_meal)

        val ivBack = findViewById<ImageView>(R.id.ivBack)
        val tvBack = findViewById<TextView>(R.id.tvBack)
        ivBack.setOnClickListener { finish() }
        tvBack.setOnClickListener { finish() }

        val foodName = intent.getStringExtra("FOOD_NAME") ?: "Food"
        val servings = intent.getIntExtra("SERVINGS", 1)
        val totalCalories = intent.getIntExtra("TOTAL_CALORIES", 0)
        val totalProtein = intent.getDoubleExtra("TOTAL_PROTEIN", 0.0)
        val totalCarbs = intent.getDoubleExtra("TOTAL_CARBS", 0.0)
        val totalFats = intent.getDoubleExtra("TOTAL_FATS", 0.0)
        val totalFiber = intent.getDoubleExtra("TOTAL_FIBER", 0.0)
        val totalSodium = intent.getDoubleExtra("TOTAL_SODIUM", 0.0)

        findViewById<TextView>(R.id.tvFoodName).text = foodName
        findViewById<TextView>(R.id.tvServingCount).text = "$servings serving${if (servings > 1) "s" else ""}"
        findViewById<TextView>(R.id.tvTotalCalories).text = totalCalories.toString()
        findViewById<TextView>(R.id.tvTotalProtein).text = "${totalProtein}g"
        findViewById<TextView>(R.id.tvTotalCarbs).text = "${totalCarbs}g"
        findViewById<TextView>(R.id.tvTotalFats).text = "${totalFats}g"

        // Set time and meal type
        val currentTime = java.text.SimpleDateFormat("h:mm a", java.util.Locale.getDefault()).format(java.util.Date())
        findViewById<TextView>(R.id.tvMealTime).text = currentTime

        val passedMealType = intent.getStringExtra("TARGET_MEAL_TYPE")
        val mealType = if (!passedMealType.isNullOrBlank()) {
            passedMealType
        } else {
            val hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
             when (hour) {
                 in 5..10 -> "breakfast"
                 in 11..15 -> "lunch"
                 in 16..21 -> "dinner"
                 else -> "snack"
            }
        }

        findViewById<TextView>(R.id.tvMealType).text = mealType


        findViewById<AppCompatButton>(R.id.btnConfirm).setOnClickListener {
            // Get user_id from prefs
            val prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE)
            val userId = prefs.getString("USER_ID", "") ?: ""

            if (userId.isEmpty()) {
                android.widget.Toast.makeText(this, "Please login first to save meals", android.widget.Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            android.widget.Toast.makeText(this, "Saving meal...", android.widget.Toast.LENGTH_SHORT).show()

            Thread {
                val params = mapOf(
                    "user_id" to userId,
                    "food_name" to foodName,
                    "meal_type" to mealType,
                    "calories" to totalCalories.toString(),
                    "protein" to totalProtein.toString(),
                    "carbs" to totalCarbs.toString(),
                    "fats" to totalFats.toString(),
                    "fiber" to totalFiber.toString(),
                    "sodium" to totalSodium.toString()
                )

                val result = ApiClient.postForm("add_meal.php", params)

                runOnUiThread {
                    if (result.ok) {
                        android.widget.Toast.makeText(this, "Meal Added Successfully!", android.widget.Toast.LENGTH_SHORT).show()
                        startActivity(Intent(this, MealSavedActivity::class.java))
                        finish()
                    } else {
                        android.widget.Toast.makeText(this, "Failed: ${result.errorMessage}", android.widget.Toast.LENGTH_LONG).show()
                    }
                }
            }.start()
        }

        findViewById<AppCompatButton>(R.id.btnEdit).setOnClickListener {
            finish() // Simply go back to adjust
        }
    }
}
