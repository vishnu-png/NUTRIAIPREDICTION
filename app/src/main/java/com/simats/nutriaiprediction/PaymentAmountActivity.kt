package com.simats.nutriaiprediction

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton

class PaymentAmountActivity : AppCompatActivity() {

    private lateinit var btnPay: MaterialButton
    private lateinit var btnBack: ImageView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_payment_amount)

        btnPay = findViewById(R.id.btnPay)
        btnBack = findViewById(R.id.btnBack)

        btnBack.setOnClickListener {
            finish()
        }

        btnPay.setOnClickListener {
            val intent = Intent(this, PaymentPinActivity::class.java)
            startActivity(intent)
        }
    }
}
