package com.simats.nutriaiprediction

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity

class PrivacyActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_privacy)

        val ivBack = findViewById<ImageView>(R.id.ivBack)
        val layHeader = findViewById<View>(R.id.layHeader)
        val cardChangePassword = findViewById<View>(R.id.cardChangePassword)

        val backListener = View.OnClickListener { finish() }
        ivBack.setOnClickListener(backListener)
        layHeader.setOnClickListener(backListener)

        cardChangePassword.setOnClickListener {
            startActivity(Intent(this, ChangePasswordActivity::class.java))
        }
    }
}
