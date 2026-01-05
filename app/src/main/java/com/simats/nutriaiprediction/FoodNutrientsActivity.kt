package com.simats.nutriaiprediction

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton

class FoodNutrientsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            setContentView(R.layout.activity_food_nutrients)

            val ivBack = findViewById<ImageView>(R.id.ivBack)
            val tvBack = findViewById<TextView>(R.id.tvBack)
            ivBack.setOnClickListener { finish() }
            tvBack.setOnClickListener { finish() }

            val foodName = intent.getStringExtra("FOOD_NAME") ?: "Food"
            val calories = intent.getIntExtra("CALORIES", 0)
            val protein = intent.getDoubleExtra("PROTEIN", 0.0)
            val carbs = intent.getDoubleExtra("CARBS", 0.0)
            val fats = intent.getDoubleExtra("FATS", 0.0)
            val fiber = intent.getDoubleExtra("FIBER", 0.0)
            val sodium = intent.getDoubleExtra("SODIUM", 0.0)

            findViewById<TextView>(R.id.tvFoodName).text = foodName
            findViewById<TextView>(R.id.tvValCalories).text = calories.toString()
            findViewById<TextView>(R.id.tvValProtein).text = protein.toString()
            findViewById<TextView>(R.id.tvValCarbs).text = carbs.toString()
            findViewById<TextView>(R.id.tvValFats).text = fats.toString()
            findViewById<TextView>(R.id.tvValFiber).text = fiber.toString()
            findViewById<TextView>(R.id.tvValSodium).text = sodium.toString()

            // Set meal type
            val passedMealType = intent.getStringExtra("TARGET_MEAL_TYPE")
            val hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
            val mealType = if (!passedMealType.isNullOrBlank()) {
                passedMealType
            } else {
                when (hour) {
                     in 5..10 -> "breakfast"
                     in 11..15 -> "lunch"
                     in 16..21 -> "dinner"
                     else -> "snack"
                }
            }
            findViewById<TextView>(R.id.tvMealType).text = mealType

            val btnAdjustPortion = findViewById<AppCompatButton>(R.id.btnAdjustPortion)
            btnAdjustPortion.setOnClickListener {
                val intent = Intent(this, AdjustPortionActivity::class.java)
                intent.putExtra("FOOD_NAME", foodName)
                intent.putExtra("TARGET_MEAL_TYPE", mealType)
                intent.putExtra("CALORIES", calories)
                intent.putExtra("PROTEIN", protein)
                intent.putExtra("CARBS", carbs)
                intent.putExtra("FATS", fats)
                intent.putExtra("FIBER", fiber)
                intent.putExtra("SODIUM", sodium)
                startActivity(intent)
            }
        } catch (e: Exception) {
            e.printStackTrace()
            android.widget.Toast.makeText(this, "Error: ${e.message}", android.widget.Toast.LENGTH_LONG).show()
        }
    }
}
