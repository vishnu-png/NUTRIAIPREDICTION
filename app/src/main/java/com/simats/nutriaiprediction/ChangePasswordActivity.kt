package com.simats.nutriaiprediction

import android.content.Intent
import android.os.Bundle
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton

class ChangePasswordActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_change_password)

        val email = intent.getStringExtra("email") ?: ""

        findViewById<android.view.View>(R.id.btnBack).setOnClickListener {
            finish()
        }

        val etNewPassword = findViewById<EditText>(R.id.etNewPassword)
        val etConfirmPassword = findViewById<EditText>(R.id.etConfirmPassword)

        findViewById<MaterialButton>(R.id.btnResetPassword).setOnClickListener {
            val newPass = etNewPassword.text.toString().trim()
            val confirmPass = etConfirmPassword.text.toString().trim()

            if (newPass.isEmpty() || confirmPass.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (newPass != confirmPass) {
                Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (newPass.length < 6 || newPass.none { !it.isLetterOrDigit() }) {
                 Toast.makeText(this, "enter valid password it must contain 6 letter with mandatory special character", Toast.LENGTH_SHORT).show()
                 return@setOnClickListener
            }

            // Call API to update password
            Toast.makeText(this, "Updating password...", Toast.LENGTH_SHORT).show()

            Thread {
                try {
                    val params = mapOf(
                        "email" to email,
                        "new_password" to newPass
                    )

                    val result = ApiClient.postForm("reset_password.php", params)

                    runOnUiThread {
                        if (result.ok) {
                            Toast.makeText(this@ChangePasswordActivity, "Password updated successfully!", Toast.LENGTH_SHORT).show()
                            val intent = Intent(this@ChangePasswordActivity, SignInActivity::class.java)
                            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
                            startActivity(intent)
                            finish()
                        } else {
                            val msg = result.errorMessage ?: "Failed to update password"
                            Toast.makeText(this@ChangePasswordActivity, msg, Toast.LENGTH_LONG).show()
                        }
                    }
                } catch (e: Exception) {
                    runOnUiThread {
                        Toast.makeText(this@ChangePasswordActivity, "Error: ${e.message}", Toast.LENGTH_LONG).show()
                    }
                }
            }.start()
        }
    }
}
