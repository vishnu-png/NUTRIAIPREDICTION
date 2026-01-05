package com.simats.nutriaiprediction

import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class AddFoodActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_food)

        val ivBack = findViewById<ImageView>(R.id.ivBack)
        val tvBack = findViewById<TextView>(R.id.tvBack)

        ivBack.setOnClickListener { finish() }
        tvBack.setOnClickListener { finish() }
        
        val mealType = intent.getStringExtra("MEAL_TYPE") ?: "Meal"
        val tvTitle = findViewById<TextView>(R.id.tvTitle)
        
        // Ensure lowercase for aesthetics as per design "Add breakfast"
        tvTitle.text = "Add ${mealType.lowercase()}"

        findViewById<androidx.appcompat.widget.AppCompatButton>(R.id.btnSearchDb).setOnClickListener {
            val intent = android.content.Intent(this, SearchFoodActivity::class.java)
            startActivity(intent)
        }
    }
}
