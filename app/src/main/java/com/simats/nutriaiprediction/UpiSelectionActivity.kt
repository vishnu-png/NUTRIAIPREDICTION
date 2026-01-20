package com.simats.nutriaiprediction

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.RadioGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton

class UpiSelectionActivity : AppCompatActivity() {

    private lateinit var upiAppGroup: RadioGroup
    private lateinit var btnProceed: MaterialButton
    private lateinit var btnBack: ImageView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_upi_selection)

        upiAppGroup = findViewById(R.id.upiAppGroup)
        btnProceed = findViewById(R.id.btnProceed)
        btnBack = findViewById(R.id.btnBack)

        btnBack.setOnClickListener {
            finish()
        }

        btnProceed.setOnClickListener {
            val selectedId = upiAppGroup.checkedRadioButtonId
            if (selectedId == -1) {
                Toast.makeText(this, "Please select an app", Toast.LENGTH_SHORT).show()
            } else {
                // Navigate to Payment Amount Activity
                val intent = Intent(this, PaymentAmountActivity::class.java)
                startActivity(intent)
            }
        }
    }
}
