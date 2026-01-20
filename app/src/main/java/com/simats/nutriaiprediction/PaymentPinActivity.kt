package com.simats.nutriaiprediction

import android.content.Intent
import android.os.Bundle
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton

class PaymentPinActivity : AppCompatActivity() {

    private lateinit var etPin: EditText
    private lateinit var btnSubmit: MaterialButton
    private lateinit var btnBack: ImageView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_payment_pin)

        etPin = findViewById(R.id.etPin)
        btnSubmit = findViewById(R.id.btnSubmit)
        btnBack = findViewById(R.id.btnBack)

        btnBack.setOnClickListener {
            finish()
        }

        btnSubmit.setOnClickListener {
            val pin = etPin.text.toString()
            if (pin.length == 4) {
                // Determine destination based on previous flow or hardcode to success for now
                val intent = Intent(this, PaymentSuccessActivity::class.java)
                startActivity(intent)
                finish()
            } else {
                Toast.makeText(this, "Please enter a valid 4-digit PIN", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
