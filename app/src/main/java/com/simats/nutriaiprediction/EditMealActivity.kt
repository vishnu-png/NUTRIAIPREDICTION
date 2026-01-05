package com.simats.nutriaiprediction

import android.content.Intent
import android.os.Bundle
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton

class EditMealActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit_meal)

        val ivBack = findViewById<ImageView>(R.id.ivBack)
        val tvBack = findViewById<TextView>(R.id.tvBack)
        ivBack.setOnClickListener { finish() }
        tvBack.setOnClickListener { finish() }

        // Populate data
        val etFoodName = findViewById<EditText>(R.id.etFoodName)
        val etCalories = findViewById<EditText>(R.id.etCalories)
        val etProtein = findViewById<EditText>(R.id.etProtein)
        val etCarbs = findViewById<EditText>(R.id.etCarbs)
        val etFats = findViewById<EditText>(R.id.etFats)

        etFoodName.setText(intent.getStringExtra("FOOD_NAME") ?: "")
        etCalories.setText(intent.getIntExtra("CALORIES", 0).toString())
        etProtein.setText(intent.getDoubleExtra("PROTEIN", 0.0).toString())
        etCarbs.setText(intent.getDoubleExtra("CARBS", 0.0).toString())
        etFats.setText(intent.getDoubleExtra("FATS", 0.0).toString())

        findViewById<AppCompatButton>(R.id.btnSaveChanges).setOnClickListener {
            // Save logic would go here (e.g., update DB)
            // For now, just finish
            finish()
        }

        findViewById<AppCompatButton>(R.id.btnDeleteMeal).setOnClickListener {
            val intent = Intent(this, DeleteMealActivity::class.java)
            startActivity(intent)
        }
    }
}
