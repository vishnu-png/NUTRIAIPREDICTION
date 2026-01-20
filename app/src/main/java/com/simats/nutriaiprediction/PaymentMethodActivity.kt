package com.simats.nutriaiprediction

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.RadioGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton

class PaymentMethodActivity : AppCompatActivity() {

    private lateinit var paymentMethodGroup: RadioGroup
    private lateinit var btnNext: MaterialButton
    private lateinit var btnBack: ImageView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_payment_method)

        paymentMethodGroup = findViewById(R.id.paymentMethodGroup)
        btnNext = findViewById(R.id.btnNext)
        btnBack = findViewById(R.id.btnBack)

        btnBack.setOnClickListener {
            finish()
        }

        btnNext.setOnClickListener {
            val selectedId = paymentMethodGroup.checkedRadioButtonId
            if (selectedId == -1) {
                Toast.makeText(this, "Please select a payment method", Toast.LENGTH_SHORT).show()
            } else {
                if (selectedId == R.id.rbUpi) {
                    val intent = Intent(this, UpiSelectionActivity::class.java)
                    startActivity(intent)
                } else if (selectedId == R.id.rbDebitCard || selectedId == R.id.rbCreditCard) {
                    val intent = Intent(this, CardDetailsActivity::class.java)
                    startActivity(intent)
                } else {
                     // Should not happen if all IDs are covered, but safe fallback
                    val intent = Intent(this, PaymentAmountActivity::class.java)
                    startActivity(intent)
                }
            }
        }
    }
}
