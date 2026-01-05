package com.simats.nutriaiprediction

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity

class AuthOptionActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_auth_option)

        findViewById<Button>(R.id.btnCreateAccount).setOnClickListener {
            val intent = Intent(this, SignUpActivity::class.java)
            intent.putExtras(getIntent()) // Forward nutrient targets
            startActivity(intent)
        }

        findViewById<Button>(R.id.btnSignIn).setOnClickListener {
             val intent = Intent(this, SignInActivity::class.java)
             startActivity(intent)
        }
    }
}
