package com.simats.nutriaiprediction

import android.content.Intent
import android.os.Bundle
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton

class OtpVerificationActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_otp_verification)

        val email = intent.getStringExtra("email") ?: ""
        val mode = intent.getStringExtra("mode") ?: "signup" // "signup" or "reset_password"

        findViewById<android.view.View>(R.id.btnBack).setOnClickListener {
            finish()
        }

        findViewById<TextView>(R.id.tvSubtitle).text = "Please enter the 4-digit code sent to $email."

        val etOtp = findViewById<EditText>(R.id.etOtp)

        findViewById<MaterialButton>(R.id.btnVerify).setOnClickListener {
            val otp = etOtp.text.toString().trim()
            if (otp.length != 4) {
                Toast.makeText(this, "Please enter a valid 4-digit OTP", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Retrieve the REAL OTP sent from previous activity
            val expectedOtp = intent.getStringExtra("otp")

            if (expectedOtp != null && otp == expectedOtp) {
                // OTP Verified Successfully

                if (mode == "reset_password") {
                    Toast.makeText(this, "Verification Successful", Toast.LENGTH_SHORT).show()
                    val intent = Intent(this, ChangePasswordActivity::class.java)
                    intent.putExtra("email", email)
                    startActivity(intent)
                    finish()
                } else {
                    // MODE: SIGNUP -> Go to User Details Wizard to collect more info
                    Toast.makeText(this, "Verification Successful!", Toast.LENGTH_SHORT).show()
                    
                    val name = intent.getStringExtra("name") ?: ""
                    val password = intent.getStringExtra("password") ?: ""

                    val intent = Intent(this, UserDetailsActivity::class.java)
                    intent.putExtra("name", name)
                    intent.putExtra("email", email)
                    intent.putExtra("password", password)
                    startActivity(intent)
                    finish()
                }
            } else {
                Toast.makeText(this, "Invalid OTP. Please try again.", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
