package com.simats.nutriaiprediction

import android.content.Intent
import android.os.Bundle
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton

class CardDetailsActivity : AppCompatActivity() {

    private lateinit var etCardNumber: EditText
    private lateinit var etExpiry: EditText
    private lateinit var etCvv: EditText
    private lateinit var etCardHolderName: EditText
    private lateinit var btnNext: MaterialButton
    private lateinit var btnBack: ImageView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_card_details)

        etCardNumber = findViewById(R.id.etCardNumber)
        etExpiry = findViewById(R.id.etExpiry)
        etCvv = findViewById(R.id.etCvv)
        etCardHolderName = findViewById(R.id.etCardHolderName)
        btnNext = findViewById(R.id.btnNext)
        btnBack = findViewById(R.id.btnBack)

        btnBack.setOnClickListener {
            finish()
        }

        btnNext.setOnClickListener {
            if (validateInputs()) {
                // Navigate to Payment Amount
                val intent = Intent(this, PaymentAmountActivity::class.java)
                startActivity(intent)
            }
        }
    }

    private fun validateInputs(): Boolean {
        if (etCardNumber.text.toString().length != 16) {
            etCardNumber.error = "Enter valid 16-digit card number"
            return false
        }
        if (etExpiry.text.toString().isEmpty()) {
            etExpiry.error = "Enter Expiry Date"
            return false
        }
        if (etCvv.text.toString().length != 3) {
            etCvv.error = "Enter valid 3-digit CVV"
            return false
        }
        if (etCardHolderName.text.toString().isEmpty()) {
            etCardHolderName.error = "Enter Cardholder Name"
            return false
        }
        return true
    }
}
