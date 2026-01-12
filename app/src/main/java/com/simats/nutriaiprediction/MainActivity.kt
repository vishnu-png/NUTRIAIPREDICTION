package com.simats.nutriaiprediction

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            setContentView(R.layout.activity_main)
    
            val bottomNav = findViewById<BottomNavigationView>(R.id.bottom_navigation)
            bottomNav.setOnItemSelectedListener { item ->
                var selectedFragment: Fragment? = null
                when (item.itemId) {
                    R.id.nav_home -> selectedFragment = HomeFragment()
                    R.id.nav_meals -> selectedFragment = MealsFragment()
                    R.id.nav_profile -> {
                        selectedFragment = ProfileFragment()
                    }
                    R.id.nav_reports -> selectedFragment = ReportsFragment()
                    R.id.nav_ai -> selectedFragment = AiFragment()
                    // Add other cases
                }
    
                if (selectedFragment != null) {
                    supportFragmentManager.beginTransaction()
                        .replace(R.id.fragment_container, selectedFragment)
                        .commit()
                }
                true
            }
    
            // Set default selection or check intent extras
            if (savedInstanceState == null) {
                val navigateTo = intent.getStringExtra("NAVIGATE_TO")
                if (navigateTo == "MEALS") {
                    bottomNav.selectedItemId = R.id.nav_meals
                    supportFragmentManager.beginTransaction()
                        .replace(R.id.fragment_container, MealsFragment())
                        .commit()
                } else {
                    bottomNav.selectedItemId = R.id.nav_home
                    supportFragmentManager.beginTransaction()
                        .replace(R.id.fragment_container, HomeFragment())
                        .commit()
                }
            }
        } catch (e: Exception) {
            android.util.Log.e("MainActivity", "Error in onCreate", e)
            android.widget.Toast.makeText(this, "App Error: ${e.message}", android.widget.Toast.LENGTH_LONG).show()
        }
    }
}
