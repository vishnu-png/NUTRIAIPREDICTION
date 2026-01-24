package com.simats.nutriaiprediction

import android.content.Intent
import android.os.Bundle
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton

class ForgotPasswordActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_forgot_password)

        findViewById<android.view.View>(R.id.btnBack).setOnClickListener {
            finish()
        }

        val etEmail = findViewById<EditText>(R.id.etEmail)

        findViewById<MaterialButton>(R.id.btnSendOtp).setOnClickListener {
            val email = etEmail.text.toString().trim()
            if (email.isEmpty()) {
                Toast.makeText(this, "Please enter your email", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Generate 4-digit OTP
            val otp = (1000..9999).random().toString()

            // Show OTP in Dialog (Mock)
            androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("OTP Verification")
                .setMessage("Your OTP is: $otp")
                .setPositiveButton("OK") { _, _ ->
                     val intent = Intent(this@ForgotPasswordActivity, OtpVerificationActivity::class.java)
                     intent.putExtra("email", email)
                     intent.putExtra("mode", "reset_password")
                     intent.putExtra("otp", otp)
                     startActivity(intent)
                     finish()
                }
                .setCancelable(false)
                .show()
        }
    }
}
