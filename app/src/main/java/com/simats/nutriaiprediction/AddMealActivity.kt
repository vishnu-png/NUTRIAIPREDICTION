package com.simats.nutriaiprediction

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView

class AddMealActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_meal)

        val ivBack = findViewById<ImageView>(R.id.ivBack)
        val tvBack = findViewById<TextView>(R.id.tvBack)

        ivBack.setOnClickListener { finish() }
        tvBack.setOnClickListener { finish() }

        val cardBreakfast = findViewById<CardView>(R.id.cardBreakfast)
        val cardLunch = findViewById<CardView>(R.id.cardLunch)
        val cardSnack = findViewById<CardView>(R.id.cardSnack)
        val cardDinner = findViewById<CardView>(R.id.cardDinner)

        cardBreakfast.setOnClickListener { navigateToAddFood("Breakfast") }
        cardLunch.setOnClickListener { navigateToAddFood("Lunch") }
        cardSnack.setOnClickListener { navigateToAddFood("Snack") }
        cardDinner.setOnClickListener { navigateToAddFood("Dinner") }
    }

    private fun navigateToAddFood(mealType: String) {
        val intent = Intent(this, AddFoodActivity::class.java)
        intent.putExtra("MEAL_TYPE", mealType)
        startActivity(intent)
    }
}
