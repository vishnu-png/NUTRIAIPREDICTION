package com.simats.nutriaiprediction

import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.text.SimpleDateFormat
import java.util.*

class FitDetailActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_fit_detail)

        // Back Button
        findViewById<ImageView>(R.id.btnBack).setOnClickListener {
            finish()
        }

        // Set Date
        val dateParams = SimpleDateFormat("EEEE, d MMMM", Locale.getDefault()).format(Date())
        findViewById<TextView>(R.id.tvDate).text = dateParams

        // Get Data from Intent
        val hearts = intent.getIntExtra("HEART_PTS", 0)
        val steps = intent.getIntExtra("STEPS", 0)
        
        // Populate
        if (hearts > 0) {
            findViewById<TextView>(R.id.tvDailyPts).text = "$hearts pts"
        } else {
            findViewById<TextView>(R.id.tvDailyPts).text = "-- pts"
        }
        
        // Initial State (Heart Points)
        updateView(true, hearts, steps)
        
        // Tab Listeners
        val tvTabHeart = findViewById<TextView>(R.id.tvTabHeart)
        val tvTabSteps = findViewById<TextView>(R.id.tvTabSteps)
        
        tvTabHeart.setOnClickListener {
             updateView(true, hearts, steps)
        }
        
        tvTabSteps.setOnClickListener {
             updateView(false, hearts, steps)
        }
    }
    
    private fun updateView(isHeart: Boolean, hearts: Int, steps: Int) {
        val tvDailyPts = findViewById<TextView>(R.id.tvDailyPts)
        val tvDescription = findViewById<TextView>(R.id.tvDescription)
        val tvTabHeart = findViewById<TextView>(R.id.tvTabHeart)
        val tvTabSteps = findViewById<TextView>(R.id.tvTabSteps)
        val graphBars = listOf<android.view.View>(
             // Not ideal to traverse like this but simple for now
             findViewById(R.id.graphContainer) // Just changing color by tint not easy without references. 
             // Logic handles re-draw or tint change.
        )
        
        // Colors
        val blue = android.graphics.Color.parseColor("#4285F4")
        val green = android.graphics.Color.parseColor("#00C853")
        val grey = android.graphics.Color.parseColor("#9AA0A6")
        val darkGrey = android.graphics.Color.parseColor("#3C4043")
        
        if (isHeart) {
            // Heart Mode
            tvDailyPts.text = "$hearts pts"
            tvDailyPts.setTextColor(green)
            tvDailyPts.setCompoundDrawablesWithIntrinsicBounds(R.drawable.ic_activity_heart, 0, 0, 0)
            tvDailyPts.compoundDrawableTintList = android.content.res.ColorStateList.valueOf(green)
            
            tvTabHeart.setTextColor(blue) // Active text usually blue in Google apps or thematic
            // Actually in Fit: Green for Heart, Blue for Steps.
            tvTabHeart.setTextColor(android.graphics.Color.parseColor("#8AB4F8")) // Selected Blueish
            tvTabHeart.backgroundTintList = android.content.res.ColorStateList.valueOf(darkGrey)
            
            tvTabSteps.setTextColor(grey)
            tvTabSteps.backgroundTintList = android.content.res.ColorStateList.valueOf(android.graphics.Color.TRANSPARENT)
            
            tvDescription.text = "You score Heart Points for each minute of activity that gets your heart pumping, like a brisk walk. Increase the intensity to earn more."
            
            updateJumpBars(green)
        } else {
            // Steps Mode
            tvDailyPts.text = java.text.NumberFormat.getNumberInstance(Locale.US).format(steps)
            tvDailyPts.setTextColor(blue)
            tvDailyPts.setCompoundDrawablesWithIntrinsicBounds(R.drawable.ic_steps, 0, 0, 0)
            tvDailyPts.compoundDrawableTintList = android.content.res.ColorStateList.valueOf(blue)
            
            tvTabSteps.setTextColor(android.graphics.Color.parseColor("#8AB4F8"))
            tvTabSteps.backgroundTintList = android.content.res.ColorStateList.valueOf(darkGrey)
            
            tvTabHeart.setTextColor(grey)
            tvTabHeart.backgroundTintList = android.content.res.ColorStateList.valueOf(android.graphics.Color.TRANSPARENT)
            
            tvDescription.text = "Steps track your movement throughout the day. Walking is a great way to stay active and improve your health."
            
            updateJumpBars(blue)
        }
    }
    
    private fun updateJumpBars(color: Int) {
        val container = findViewById<android.widget.LinearLayout>(R.id.graphContainer)
        for (i in 0 until container.childCount) {
             val view = container.getChildAt(i)
             view.setBackgroundColor(color)
             // Randomize alpha for effect
             view.alpha = if (i % 2 == 0) 1.0f else 0.3f
        }
    }
}
