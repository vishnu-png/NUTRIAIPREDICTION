package com.simats.nutriaiprediction

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView

class LoginMethodActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login_method)

        val cardManualLogin = findViewById<CardView>(R.id.cardManualLogin)
        val cardSensorLogin = findViewById<CardView>(R.id.cardSensorLogin)
        val ivNotification = findViewById<android.widget.ImageView>(R.id.ivNotification)

        ivNotification.setOnClickListener {
            val intent = Intent(this, NotificationsActivity::class.java)
            startActivity(intent)
        }

        cardManualLogin.setOnClickListener {
            // Navigate to existing home page (MainActivity)
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
            finish()
        }

        cardSensorLogin.setOnClickListener {
            val intent = Intent(this, SensorConnectActivity::class.java)
            startActivity(intent)
        }
    }
}
