package com.simats.nutriaiprediction

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton

class SignInActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_sign_in)

        val btnSignIn = findViewById<AppCompatButton>(R.id.btnSignIn)
        val tvSignUp = findViewById<TextView>(R.id.tvSignUp)
        val layBack = findViewById<android.view.View>(R.id.layBack)
        
        val etEmail = findViewById<android.widget.EditText>(R.id.etEmail)
        val etPassword = findViewById<android.widget.EditText>(R.id.etPassword)

        // Setup click listeners
        btnSignIn.setOnClickListener {
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString().trim()

            if (email.isEmpty() || password.isEmpty()) {
                android.widget.Toast.makeText(this, "Please enter email and password", android.widget.Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (!email.endsWith("@gmail.com")) {
                 android.widget.Toast.makeText(this, "Enter proper email", android.widget.Toast.LENGTH_SHORT).show()
                 return@setOnClickListener
            }

            android.widget.Toast.makeText(this, "Signing in...", android.widget.Toast.LENGTH_SHORT).show()

            Thread {
                try {
                    val params = mapOf(
                        "email" to email,
                        "password" to password
                    )

                    android.util.Log.d("SignInActivity", "Attempting login for $email")
                    val result = ApiClient.postForm("login_user.php", params)
                    android.util.Log.d("SignInActivity", "Login result: ${result.ok}, Code: ${result.httpCode}")

                    runOnUiThread {
                        if (result.ok) {
                            android.widget.Toast.makeText(this, "Login Successful", android.widget.Toast.LENGTH_SHORT).show()
                            // TODO: Save token/user info if needed
                             val userId = result.json?.optString("user_id") ?: ""
                             val name = result.json?.optString("name") ?: ""
                             val targetCals = result.json?.optInt("target_calories", 2000) ?: 2000
                             val diet = result.json?.optString("diet_preference", "Non-Veg") ?: "Non-Veg"
                             
                             val prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE)
                             with(prefs.edit()) {
                                 putString("USER_ID", userId)
                                 putString("USER_NAME", name)
                                 putInt("TARGET_CALORIES", targetCals)
                                 putString("USER_DIET", diet)
                                 apply()
                             }

                             val intent = Intent(this@SignInActivity, SubscriptionActivity::class.java)
                             intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                             startActivity(intent)
                             finish()
                        } else {
                            val msg = result.errorMessage ?: "Login failed"
                            android.widget.Toast.makeText(this, msg, android.widget.Toast.LENGTH_LONG).show()
                        }
                    }
                } catch (e: Exception) {
                    android.util.Log.e("SignInActivity", "Login Error", e)
                    runOnUiThread {
                        android.widget.Toast.makeText(this@SignInActivity, "Error: ${e.message}", android.widget.Toast.LENGTH_SHORT).show()
                    }
                }
            }.start()
        }

        tvSignUp.setOnClickListener {
            // Navigate to SignUpActivity
             val intent = Intent(this, SignUpActivity::class.java)
             startActivity(intent)
        }
        
        findViewById<TextView>(R.id.tvForgotPassword).setOnClickListener {
             val intent = Intent(this, ForgotPasswordActivity::class.java)
             startActivity(intent)
        }

        layBack.setOnClickListener {
            onBackPressed()
        }
    }
}
