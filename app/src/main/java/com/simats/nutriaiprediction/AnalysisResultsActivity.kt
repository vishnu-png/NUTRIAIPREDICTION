package com.simats.nutriaiprediction

import android.content.Intent
import android.os.Bundle
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton

class AnalysisResultsActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_analysis_results)
        
        val btnBack = findViewById<android.widget.ImageView>(R.id.btnBack)
        btnBack.setOnClickListener { finish() }
        
        val btnDone = findViewById<AppCompatButton>(R.id.btnDone)
        btnDone.setOnClickListener { 
            // Maybe go to Home?
             val intent = Intent(this, SensorConnectActivity::class.java)
             intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
             startActivity(intent)
        }
        
        // Receive Data
        val fitSteps = intent.getIntExtra("FIT_STEPS", 0)
        val fitCalsBurned = intent.getDoubleExtra("FIT_CALS_BURNED", 0.0)
        val fitHr = intent.getDoubleExtra("FIT_HEART_RATE", 0.0)
        
        val nutCals = intent.getDoubleExtra("NUT_CALS", 0.0)
        val nutPro = intent.getDoubleExtra("NUT_PRO", 0.0)
        val nutCarbs = intent.getDoubleExtra("NUT_CARBS", 0.0)
        val nutFat = intent.getDoubleExtra("NUT_FAT", 0.0)
        
        // Bind UI
        findViewById<android.widget.TextView>(R.id.tvFitSteps).text = if (fitSteps > 0) "$fitSteps" else "0"
        findViewById<android.widget.TextView>(R.id.tvFitAvgCals).text = if (fitCalsBurned > 0) "${fitCalsBurned.toInt()} kcal" else "0 kcal"
        findViewById<android.widget.TextView>(R.id.tvFitHr).text = if (fitHr > 0) "${fitHr.toInt()} bpm" else "--"
        
        findViewById<android.widget.TextView>(R.id.tvNutCals).text = "${nutCals.toInt()} kcal"
        findViewById<android.widget.TextView>(R.id.tvNutPro).text = "${nutPro.toInt()}g"
        findViewById<android.widget.TextView>(R.id.tvNutCarbs).text = "${nutCarbs.toInt()}g"
        findViewById<android.widget.TextView>(R.id.tvNutFat).text = "${nutFat.toInt()}g"
        
        // Read User Preferences
        val prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE)
        val targetPro = prefs.getInt("TARGET_PRO", 150) // Default 150 if not set
        val targetCals = prefs.getInt("TARGET_CALS", 2000)
        val dietPref = prefs.getString("USER_DIET", "Non-Veg") ?: "Non-Veg"

        // Generate AI Insight
        android.widget.Toast.makeText(this, "Generating Advanced AI Analysis...", android.widget.Toast.LENGTH_LONG).show()
        android.util.Log.d("AI_ANALYSIS", "Starting Analysis.. UserDiet: $dietPref TargetCals: $targetCals")
        
        generateInsight(fitSteps, fitCalsBurned, fitHr, nutCals, nutPro, nutCarbs, nutFat, targetPro, targetCals, dietPref)
    }
    
    private fun generateInsight(steps: Int, calsOut: Double, hr: Double, calsIn: Double, pro: Double, carbs: Double, fat: Double, targetPro: Int, targetCals: Int, dietPref: String) {
        android.util.Log.d("AI_ANALYSIS", "Inputs -> Steps:$steps, CalsIn:$calsIn, Pro:$pro, TargetPro:$targetPro")
        
        val tvAiSummary = findViewById<android.widget.TextView>(R.id.tvAiSummary)
        val insights = StringBuilder()
        
        // --- 1. Comprehensive Prediction ---
        insights.append("LOGIC ANALYSIS:\n")
        
        if (calsIn > targetCals) {
             val excess = (calsIn - targetCals).toInt()
             insights.append("• You exceeded your calorie limit by $excess kcal. ")
             if (steps < 5000) {
                 insights.append("With low activity, this will store as fat.\n\n")
             } else {
                 insights.append("However, your activity level helps mitigate this.\n\n")
             }
        } else {
             insights.append("• You are within your calorie budget. Good job maintaining discipline.\n\n")
        }

        // --- 2. ADVANCED HEART RATE ANALYSIS (Bluetooth Data) ---
        insights.append("HEART HEALTH ANALYSIS:\n")
        if (hr > 0) {
            val hrInt = hr.toInt()
            insights.append("• Current Rate: $hrInt bpm\n")
            
            // Analyze Zones
            if (hrInt < 60) {
                 insights.append("• Zone: Resting/Athlete Mode. Your heart is efficient. Nutrition Focus: Maintain lean protein to support muscle repair.\n")
            } else if (hrInt in 60..100) {
                 insights.append("• Zone: Normal Resting. Your cardiovascular system is stable. No specific dietary restrictions needed right now.\n")
            } else if (hrInt in 101..130) {
                 insights.append("• Zone: Fat Burn/Moderate Activity. You are in a calorie burning zone. Hydration is key here. Avoid heavy fats now to prevent sluggishness.\n")
            } else if (hrInt in 131..160) {
                 insights.append("• Zone: Cardio Training. High exertion detected. \nSOLUTION: Post-workout, consume fast-digesting carbs (fruit/juice) and whey protein/egg whites within 30 mins.\n")
            } else {
                 insights.append("• Zone: PEAK (High Intensity). \nPRECAUTION: Your heart is working very hard. Stop immediately if you feel dizzy. Do not eat solid food for 1 hour. Sip electrolytes.\n")
            }
            insights.append("\n")
        } else {
            insights.append("• Sensor Disconnected: Please connect your Bluetooth device to get real-time heart health insights.\n\n")
        }

        // --- 3. PRESCRIPTIONS (Action Plan) ---
        insights.append("PRESCRIPTION (ACTION PLAN):\n")
        
        // Exercise Rx
        if (calsIn > targetCals + 300 || steps < 3000) {
            insights.append("• Exercise: Perform 20 mins of HIIT or brisk walking immediately to offset the surplus.\n")
        } else {
            insights.append("• Exercise: Maintenance mode. 30 mins of light yoga or stretching is recommended.\n")
        }
        
        // Step Rx
        val stepdeficit = 10000 - steps
        if (stepdeficit > 0) {
            insights.append("• Steps Goal: Walk $stepdeficit more steps today to hit the healthy 10k mark.\n\n")
        } else {
            insights.append("• Steps Goal: Goal achieved! Keep moving to stay active.\n\n")
        }
        
        // --- 4. NUTRITIONAL GAP ANALYSIS (Dynamic & Scaled) ---
        insights.append("• Nutritional Adjustment (Targeting 100% Accuracy):\n")
        val isVeg = dietPref.lowercase().contains("veg") && !dietPref.lowercase().contains("non")
        
        // Protein Gap
        if (pro < targetPro) {
            val gap = (targetPro - pro).toInt()
            insights.append("  - Protein Deficit: -${gap}g.\n    RECOMMENDED FIXES:\n")
            
            if (gap <= 10) {
                // Small Deficit
                if (isVeg) {
                    insights.append("    • Handful of Almonds (6g) + 1 Cup Milk (4g)\n")
                    insights.append("    • 100g Greek Yogurt (10g)\n")
                } else {
                    insights.append("    • 1 Boiled Egg (6g) + 1 Egg White (4g)\n")
                    insights.append("    • 30g Tuna Chunks (8g)\n")
                }
            } else if (gap <= 30) {
                // Medium Deficit
                if (isVeg) {
                    insights.append("    • 1 Scoop Whey Protein (25g)\n")
                    insights.append("    • 150g Paneer/Tofu Stir fry (25g)\n")
                } else {
                    insights.append("    • 1 Scoop Whey Protein (25g)\n")
                    insights.append("    • 100g Grilled Chicken Breast (31g)\n")
                }
            } else {
                // Large Deficit
                if (isVeg) {
                    insights.append("    • Double Scoop Whey Protein (50g)\n")
                    insights.append("    • Large Bowl Lentil Curry + 200g Paneer (45g)\n")
                } else {
                    insights.append("    • Double Scoop Whey Protein (50g)\n")
                    insights.append("    • 200g Grilled Chicken/Fish Steak (60g)\n")
                }
            }
        }
        
        // Carb Gap (Target ~250g)
        val targetCarbs = 250.0 
        if (carbs < targetCarbs * 0.9) {
             val gap = (targetCarbs - carbs).toInt()
             insights.append("  - Carb Deficit: -${gap}g.\n    RECOMMENDED FIXES:\n")
             
             if (gap <= 20) {
                 insights.append("    • 1 Medium Apple (25g) or 1 Banana (27g)\n")
             } else if (gap <= 50) {
                 insights.append("    • 1 Bowl Oatmeal with Berries (45g)\n")
                 insights.append("    • 2 Slices Whole Wheat Toast (40g)\n")
             } else {
                 insights.append("    • Large Plate of Rice/Pasta (60g+)\n")
                 insights.append("    • 2 Sweet Potatoes (50g)\n")
             }
        } else if (carbs > targetCarbs * 1.1) {
             val surplus = (carbs - targetCarbs).toInt()
             insights.append("  - Carb Surplus: +${surplus}g. Reduce rice/bread portions by 30% next meal.\n")
        }
        
        // Fat Gap (Target ~70g)
        val targetFat = 70.0
        if (fat < targetFat * 0.8) {
             val gap = (targetFat - fat).toInt()
             insights.append("  - Fat Deficit: -${gap}g.\n    SOLUTION: Add 1 tbsp Peanut Butter or 10 Almonds.\n")
        }
        
        insights.append("\n")

        // --- 5. PRECAUTIONS ---
        insights.append("PRECAUTIONS:\n")
        if (hr > 100) {
            insights.append("⚠️ Elevated HR detected. Rest for 15 mins. Avoid caffeine.\n")
        }
        if (fat > 80 || carbs > 300) {
            insights.append("⚠️ Heavy meal detected. Monitor digestion.\n")
        }
        
        if (insights.indexOf("⚠️") == -1) {
             insights.append("• All vital signs stable. Keep it up!\n")
        }
        
        tvAiSummary.text = insights.toString().trim()
    }
}
