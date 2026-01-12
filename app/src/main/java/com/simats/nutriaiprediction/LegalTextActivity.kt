package com.simats.nutriaiprediction

import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class LegalTextActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        setContentView(R.layout.activity_legal_text)

        val title = intent.getStringExtra("TITLE") ?: "Legal Info"
        val contentResId = intent.getIntExtra("CONTENT_RES_ID", 0)

        findViewById<ImageView>(R.id.ivBack).setOnClickListener { finish() }
        findViewById<TextView>(R.id.tvTitle).text = title
        
        if (contentResId != 0) {
            findViewById<TextView>(R.id.tvContent).text = getString(contentResId)
        } else {
             findViewById<TextView>(R.id.tvContent).text = "Content not found."
        }
    }
}
