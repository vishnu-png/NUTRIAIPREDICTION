package com.simats.nutriaiprediction

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class RecommendedFoodsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_recommended_foods)

        val foodContainer = findViewById<LinearLayout>(R.id.llFoodItems)
        val nutrientType = intent.getStringExtra("NUTRIENT_TYPE") ?: "Iron"
        val btnBack = findViewById<ImageView>(R.id.ivBack)
        val tvBack = findViewById<TextView>(R.id.tvBack)
        val tvSubtitle = findViewById<TextView>(R.id.tvSubtitleValue)
        val tvGoal = findViewById<TextView>(R.id.tvGoalText)

        val backListener = View.OnClickListener { finish() }
        btnBack.setOnClickListener(backListener)
        tvBack.setOnClickListener(backListener)

        tvSubtitle.text = "Boost your $nutrientType intake"
        tvGoal.text = "Goal: Add more $nutrientType daily to reach your target"

        val foods = getRecommendedFoods(nutrientType)
        
        for (food in foods) {
            val view = LayoutInflater.from(this).inflate(R.layout.item_recommended_food, foodContainer, false)
            view.findViewById<TextView>(R.id.tvFoodName).text = food.name
            view.findViewById<TextView>(R.id.tvAmount).text = food.amount
            view.findViewById<TextView>(R.id.tvDescription).text = food.description
            view.findViewById<TextView>(R.id.tvNutrientValue).text = food.value
            foodContainer.addView(view)
        }

        val btnMealIdeas = findViewById<android.widget.Button>(R.id.btnMealIdeas)
        btnMealIdeas.setOnClickListener {
            val intent = android.content.Intent(this, MealSuggestionsActivity::class.java)
            startActivity(intent)
        }
    }

    data class FoodItem(val name: String, val amount: String, val description: String, val value: String)

    private fun getRecommendedFoods(type: String): List<FoodItem> {
        return when (type) {
            "Iron" -> listOf(
                FoodItem("Spinach", "100g", "High in iron and vitamin C", "2.7mg"),
                FoodItem("Red Meat", "100g", "Excellent heme iron source", "2.6mg"),
                FoodItem("Lentils", "100g", "Plant-based iron and protein", "3.3mg"),
                FoodItem("Fortified Cereal", "1 cup", "Quick breakfast option", "4.5mg")
            )
            "Calcium" -> listOf(
                FoodItem("Milk", "1 cup", "Excellent source of calcium", "300mg"),
                FoodItem("Yogurt", "1 cup", "Probiotics and calcium", "300mg"),
                FoodItem("Cheese", "1 oz", "Concentrated source", "200mg"),
                FoodItem("Almonds", "1 oz", "Healthy fats and calcium", "76mg")
            )
             "Protein" -> listOf(
                FoodItem("Chicken Breast", "100g", "Lean protein source", "31g"),
                FoodItem("Eggs", "2 large", "Complete protein", "12g"),
                FoodItem("Tofu", "100g", "Plant-based complete protein", "8g"),
                FoodItem("Greek Yogurt", "1 cup", "High protein dairy", "20g")
            )
             "Vitamin D" -> listOf(
                FoodItem("Salmon", "100g", "Fatty fish rich in Vit D", "570 IU"),
                FoodItem("Fortified Milk", "1 cup", "Added Vitamin D", "120 IU"),
                FoodItem("Egg Yolks", "2 large", "Natural source", "44 IU"),
                FoodItem("Mushrooms", "100g", "Exposed to UV light", "400 IU")
            )
            else -> emptyList()
        }
    }
}
