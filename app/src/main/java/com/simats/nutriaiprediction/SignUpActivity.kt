package com.simats.nutriaiprediction

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton

class SignUpActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_sign_up)

        val etFullName = findViewById<android.widget.EditText>(R.id.etFullName)
        val etEmail = findViewById<android.widget.EditText>(R.id.etEmail)
        val etPassword = findViewById<android.widget.EditText>(R.id.etPassword)

        findViewById<ImageView>(R.id.btnBack).setOnClickListener {
            finish()
        }

        findViewById<MaterialButton>(R.id.btnSignUp).setOnClickListener {
             val name = etFullName.text.toString().trim()
             val email = etEmail.text.toString().trim()
             val password = etPassword.text.toString().trim()

             if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
                 android.widget.Toast.makeText(this, "Please fill all fields", android.widget.Toast.LENGTH_SHORT).show()
                 return@setOnClickListener
             }

             // Show loading
             android.widget.Toast.makeText(this, "Generating OTP...", android.widget.Toast.LENGTH_SHORT).show()

             // Generate 4-digit OTP
             val otp = (1000..9999).random().toString()

             // Send OTP via EmailSender (Real)
             EmailSender.sendOtp(this, email, otp, object : EmailSender.EmailCallback {
                 override fun onSuccess() {
                     runOnUiThread {
                         android.widget.Toast.makeText(this@SignUpActivity, "OTP sent to $email", android.widget.Toast.LENGTH_LONG).show()
                         
                         // Navigate to OTP Verification
                         val intent = Intent(this@SignUpActivity, OtpVerificationActivity::class.java)
                         intent.putExtra("email", email)
                         intent.putExtra("mode", "signup")
                         intent.putExtra("otp", otp) 
                         
                         // Pass registration details for final creation
                         intent.putExtra("name", name)
                         intent.putExtra("password", password)
                         
                         // Forward nutrient targets
                         if (getIntent().extras != null) {
                             intent.putExtras(getIntent().extras!!)
                         }
                         
                         startActivity(intent)
                         finish()
                     }
                 }

                 override fun onFailure(errorMessage: String) {
                     runOnUiThread {
                         android.widget.Toast.makeText(this@SignUpActivity, "Failed: $errorMessage", android.widget.Toast.LENGTH_LONG).show()
                     }
                 }
             })
        }
        
        findViewById<TextView>(R.id.tvSignIn).setOnClickListener {
             val intent = Intent(this, SignInActivity::class.java)
             startActivity(intent)
        }
    }
}
