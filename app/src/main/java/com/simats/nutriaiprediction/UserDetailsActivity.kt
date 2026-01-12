package com.simats.nutriaiprediction

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import androidx.viewpager2.widget.ViewPager2

class UserDetailsActivity : AppCompatActivity() {

    private lateinit var viewPager: ViewPager2
    private lateinit var progressBar: ProgressBar
    private lateinit var tvStep: TextView
    private lateinit var tvPercentage: TextView
    private val totalSteps = 7 // As per UI

    // Shared User Data
    var userAge: Int = 25
    var userGender: String = "Male"
    var userHeightCm: Float = 170f
    var userWeightKg: Float = 70f
    var userActivityLevel: String = "Sedentary"
    var dietPreference: String = "non-veg"
    var targetCalories: Int = 2000
    var targetProtein: Int = 150
    var targetCarbs: Int = 250
    var targetFats: Int = 70

    // Auth Data (Passed from Sign Up)
    private var authName = ""
    private var authEmail = ""
    private var authPassword = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_user_details)

        // Retrieve Auth Data
        authName = intent.getStringExtra("name") ?: ""
        authEmail = intent.getStringExtra("email") ?: ""
        authPassword = intent.getStringExtra("password") ?: ""

        viewPager = findViewById(R.id.viewPager)
        progressBar = findViewById(R.id.progressBar)
        tvStep = findViewById(R.id.tvStep)
        tvPercentage = findViewById(R.id.tvPercentage)

        val adapter = UserDetailsAdapter(this)
        viewPager.adapter = adapter
        viewPager.isUserInputEnabled = false // Disable swipe

        findViewById<View>(R.id.btnBack).setOnClickListener {
            if (viewPager.currentItem > 0) {
                viewPager.currentItem -= 1
                updateProgress()
            } else {
                finish()
            }
        }
        
        updateProgress()
    }

    fun moveToNextStep() {
        if (viewPager.currentItem < (viewPager.adapter?.itemCount ?: 0) - 1) {
            viewPager.currentItem += 1
            updateProgress()
        } else {
             finishWizard()
        }
    }

    fun finishWizard() {
        android.widget.Toast.makeText(this, "Creating Account...", android.widget.Toast.LENGTH_SHORT).show()
        
        Thread {
            try {
                // Collect All Data
                val params = mutableMapOf(
                    "name" to authName,
                    "email" to authEmail,
                    "password" to authPassword,
                    "age" to userAge.toString(),
                    "weight" to userWeightKg.toString(),
                    "height" to userHeightCm.toString(),
                    "diet_preference" to dietPreference,
                    "target_calories" to targetCalories.toString(),
                    "target_protein" to targetProtein.toString(),
                    "target_carbs" to targetCarbs.toString(),
                    "target_fat" to targetFats.toString()
                )

                val result = ApiClient.postForm("register_user.php", params)

                runOnUiThread {
                    if (result.ok) {
                        // Save to SharedPreferences for local access
                        val prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE)
                        with(prefs.edit()) {
                             putString("USER_NAME", authName)
                             putString("USER_EMAIL", authEmail) // access email
                             putInt("USER_AGE", userAge)
                             putFloat("USER_HEIGHT", userHeightCm)
                             putFloat("USER_WEIGHT", userWeightKg)
                             putString("USER_DIET", dietPreference)
                             putInt("TARGET_CALS", targetCalories)
                             putInt("TARGET_PRO", targetProtein)
                             putInt("TARGET_CARBS", targetCarbs)
                             putInt("TARGET_FAT", targetFats)
                             apply()
                        }

                        android.widget.Toast.makeText(this, "Account Created! Welcome!", android.widget.Toast.LENGTH_LONG).show()
                        val intent = Intent(this, SignInActivity::class.java)
                        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                        startActivity(intent)
                        finish()
                    } else {
                        android.widget.Toast.makeText(this, "Registration Failed: ${result.errorMessage}", android.widget.Toast.LENGTH_LONG).show()
                    }
                }
            } catch (e: Exception) {
                 runOnUiThread {
                     android.widget.Toast.makeText(this, "Error: ${e.message}", android.widget.Toast.LENGTH_SHORT).show()
                 }
            }
        }.start()
    }

    private fun updateProgress() {
        val currentPosition = viewPager.currentItem
        
        if (currentPosition == 7) { // Completion Screen (Index 7)
            // Hide progress bars and headers
            tvStep.visibility = View.GONE
            tvPercentage.visibility = View.GONE
            progressBar.visibility = View.GONE
            findViewById<View>(R.id.btnBack).visibility = View.GONE
        } else {
            // Show them
            tvStep.visibility = View.VISIBLE
            tvPercentage.visibility = View.VISIBLE
            progressBar.visibility = View.VISIBLE
            findViewById<View>(R.id.btnBack).visibility = View.VISIBLE

            val currentStep = currentPosition + 1
            tvStep.text = "Step $currentStep of $totalSteps"
            
            // Calculate percentage
            val percentage = (currentStep * 100) / totalSteps
            progressBar.progress = percentage
            tvPercentage.text = "$percentage%"
        }
    }

    private inner class UserDetailsAdapter(activity: AppCompatActivity) : FragmentStateAdapter(activity) {
        override fun getItemCount(): Int = 8 // 7 Steps + Completion

        override fun createFragment(position: Int): Fragment {
            return when (position) {
                0 -> BasicDetailsFragment()
                1 -> BodyMeasurementsFragment() 
                2 -> ActivityLevelFragment()
                3 -> DietPreferencesFragment()
                4 -> HealthHistoryFragment()
                5 -> BodyAnalysisFragment()
                6 -> DailyNutritionGoalsFragment()
                7 -> ProfileCompletionFragment()
                else -> BasicDetailsFragment()
            }
        }
    }
}
