package com.simats.nutriaiprediction

import android.content.Intent
import android.os.Bundle
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton

class AdjustPortionActivity : AppCompatActivity() {

    private var servings = 1
    private var baseCalories = 0
    private var baseProtein = 0.0
    private var baseCarbs = 0.0
    private var baseFats = 0.0
    private var baseFiber = 0.0
    private var baseSodium = 0.0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            setContentView(R.layout.activity_adjust_portion)

            val ivBack = findViewById<ImageView>(R.id.ivBack)
            val tvBack = findViewById<TextView>(R.id.tvBack)
            ivBack.setOnClickListener { finish() }
            tvBack.setOnClickListener { finish() }

            val foodName = intent.getStringExtra("FOOD_NAME") ?: "Food"
            val targetMealType = intent.getStringExtra("TARGET_MEAL_TYPE")
            baseCalories = intent.getIntExtra("CALORIES", 0)
            baseProtein = intent.getDoubleExtra("PROTEIN", 0.0)
            baseCarbs = intent.getDoubleExtra("CARBS", 0.0)
            baseFats = intent.getDoubleExtra("FATS", 0.0)
            baseFiber = intent.getDoubleExtra("FIBER", 0.0)
            baseSodium = intent.getDoubleExtra("SODIUM", 0.0)

            val tvServingSize = findViewById<TextView>(R.id.tvServingSize)
            val btnMinus = findViewById<FrameLayout>(R.id.btnMinus)
            val btnPlus = findViewById<FrameLayout>(R.id.btnPlus)

            updateNutrients()

            btnMinus.setOnClickListener {
                if (servings > 1) {
                    servings--
                    tvServingSize.text = servings.toString()
                    updateNutrients()
                }
            }

            btnPlus.setOnClickListener {
                servings++
                tvServingSize.text = servings.toString()
                updateNutrients()
            }

            findViewById<AppCompatButton>(R.id.btnContinue).setOnClickListener {
                val intent = Intent(this, ConfirmMealActivity::class.java)
                intent.putExtra("FOOD_NAME", foodName)
                intent.putExtra("TARGET_MEAL_TYPE", targetMealType) // Forward it
                intent.putExtra("SERVINGS", servings)
                // Pass calculated totals
                intent.putExtra("TOTAL_CALORIES", baseCalories * servings)
                intent.putExtra("TOTAL_PROTEIN", baseProtein * servings)
                intent.putExtra("TOTAL_CARBS", baseCarbs * servings)
                intent.putExtra("TOTAL_FATS", baseFats * servings)
                intent.putExtra("TOTAL_FIBER", baseFiber * servings)
                intent.putExtra("TOTAL_SODIUM", baseSodium * servings)
                startActivity(intent)
            }
        } catch (e: Exception) {
            e.printStackTrace()
            android.widget.Toast.makeText(this, "Error: ${e.message}", android.widget.Toast.LENGTH_LONG).show()
        }
    }

    private fun updateNutrients() {
        findViewById<TextView>(R.id.tvAdjCalories).text = (baseCalories * servings).toString()
        findViewById<TextView>(R.id.tvAdjProtein).text = "${baseProtein * servings} g"
        findViewById<TextView>(R.id.tvAdjCarbs).text = "${baseCarbs * servings} g"
        findViewById<TextView>(R.id.tvAdjFats).text = "${baseFats * servings} g"
    }
}
