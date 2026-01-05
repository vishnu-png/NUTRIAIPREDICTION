package com.simats.nutriaiprediction

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity

class MealSuggestionsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_meal_suggestions)

        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, MealSuggestionsFragment())
                .commit()
        }
    }
}
