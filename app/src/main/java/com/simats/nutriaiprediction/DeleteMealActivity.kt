package com.simats.nutriaiprediction

import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton

class DeleteMealActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_delete_meal)

        val ivBack = findViewById<ImageView>(R.id.ivBack)
        val tvBack = findViewById<TextView>(R.id.tvBack)
        ivBack.setOnClickListener { finish() }
        tvBack.setOnClickListener { finish() }

        findViewById<AppCompatButton>(R.id.btnConfirmDelete).setOnClickListener {
            // Perform delete operation here
            Toast.makeText(this, "Meal deleted successfully", Toast.LENGTH_SHORT).show()
            
            // Navigate back to Meals list. 
            // We should probably clear the activity stack so we don't go back to EditMealActivity
            val intent = android.content.Intent(this, MainActivity::class.java)
            intent.putExtra("NAVIGATE_TO", "MEALS")
            intent.flags = android.content.Intent.FLAG_ACTIVITY_CLEAR_TOP or android.content.Intent.FLAG_ACTIVITY_NEW_TASK
            startActivity(intent)
            finish()
        }

        findViewById<AppCompatButton>(R.id.btnCancel).setOnClickListener {
            finish()
        }
    }
}
