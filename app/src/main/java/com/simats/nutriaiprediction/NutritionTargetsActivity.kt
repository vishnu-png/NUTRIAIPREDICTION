package com.simats.nutriaiprediction

import android.content.Context
import android.os.Bundle
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton

class NutritionTargetsActivity : AppCompatActivity() {

    private lateinit var etCals: EditText
    private lateinit var etPro: EditText
    private lateinit var etCarbs: EditText
    private lateinit var etFat: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_nutrition_targets)

        etCals = findViewById(R.id.etTargetCals)
        etPro = findViewById(R.id.etTargetPro)
        etCarbs = findViewById(R.id.etTargetCarbs)
        etFat = findViewById(R.id.etTargetFat)
        
        loadCurrentTargets()

        findViewById<View>(R.id.ivBack).setOnClickListener { finish() }
        findViewById<View>(R.id.layHeader).setOnClickListener { finish() }

        findViewById<AppCompatButton>(R.id.btnSave).setOnClickListener {
            saveTargets()
        }
    }

    private fun loadCurrentTargets() {
        val prefs = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)
        etCals.setText(prefs.getInt("TARGET_CALS", 2000).toString())
        etPro.setText(prefs.getInt("TARGET_PRO", 150).toString())
        etCarbs.setText(prefs.getInt("TARGET_CARBS", 250).toString())
        etFat.setText(prefs.getInt("TARGET_FAT", 70).toString())
    }

    private fun saveTargets() {
        val cals = etCals.text.toString().toIntOrNull()
        val pro = etPro.text.toString().toIntOrNull()
        val carbs = etCarbs.text.toString().toIntOrNull()
        val fat = etFat.text.toString().toIntOrNull()

        if (cals == null || pro == null || carbs == null || fat == null) {
            Toast.makeText(this, "Please enter valid numbers", Toast.LENGTH_SHORT).show()
            return
        }

        val prefs = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)
        prefs.edit().apply {
            putInt("TARGET_CALS", cals)
            putInt("TARGET_PRO", pro)
            putInt("TARGET_CARBS", carbs)
            putInt("TARGET_FAT", fat)
            apply()
        }

        Toast.makeText(this, "Targets Updated!", Toast.LENGTH_SHORT).show()
        finish()
    }
}
