package com.simats.nutriaiprediction

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton

class PaymentSuccessActivity : AppCompatActivity() {

    private lateinit var btnHome: MaterialButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_payment_success)

        btnHome = findViewById(R.id.btnHome)

        // Save subscription status
        saveSubscriptionStatus()

        btnHome.setOnClickListener {
            // Navigate to LoginMethodActivity
            val intent = Intent(this, LoginMethodActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }
    }

    private fun saveSubscriptionStatus() {
        val sharedPref = getSharedPreferences("subscription_prefs", MODE_PRIVATE)
        with(sharedPref.edit()) {
            putBoolean("is_premium_user", true)
            putLong("subscription_time", System.currentTimeMillis())
            apply()
        }
    }

    // Optional: Prevent back press from going back to payment flow
    override fun onBackPressed() {
        // Do nothing or navigate to home directly
        super.onBackPressed()
        val intent = Intent(this, LoginMethodActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}
