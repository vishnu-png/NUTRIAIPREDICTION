package com.simats.nutriaiprediction

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import android.view.View

class NotificationsActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_notifications)

        val ivBack = findViewById<ImageView>(R.id.ivBack)
        val tvClearAll = findViewById<TextView>(R.id.tvClearAll)
        // Ensure "Back" text also acts as back button if clicked
        val layHeader = findViewById<View>(R.id.layHeader)

        val backListener = View.OnClickListener {
            finish()
        }

        ivBack.setOnClickListener(backListener)
        layHeader.setOnClickListener(backListener)

        tvClearAll.setOnClickListener {
            Toast.makeText(this, "Notifications cleared!", Toast.LENGTH_SHORT).show()
            // In a real app, this would clear the list.
        }
    }
}
