package com.simats.nutriaiprediction

import android.os.Bundle
import android.view.View
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity

class AboutActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_about)

        val ivBack = findViewById<ImageView>(R.id.ivBack)
        val layHeader = findViewById<View>(R.id.layHeader)

        val backListener = View.OnClickListener { finish() }
        layHeader.setOnClickListener(backListener)

        findViewById<View>(R.id.btnHelp).setOnClickListener {
            val intent = android.content.Intent(android.content.Intent.ACTION_SENDTO).apply {
                // Directly putting email in the URI is the most reliable way to populate 'To' field
                data = android.net.Uri.parse("mailto:support@nutriai.app")
                putExtra(android.content.Intent.EXTRA_SUBJECT, "Help Request - NutriAI App")
            }
            // Verify that the intent will resolve to an activity
            try {
                startActivity(intent)
            } catch (e: Exception) {
                // Fallback: Try generic share if specific mailto fails (rare)
                val shareIntent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                    type = "message/rfc822"
                    putExtra(android.content.Intent.EXTRA_EMAIL, arrayOf("support@nutriai.app"))
                    putExtra(android.content.Intent.EXTRA_SUBJECT, "Help Request - NutriAI App")
                }
                try {
                    startActivity(android.content.Intent.createChooser(shareIntent, "Send Email"))
                } catch (e2: Exception) {
                    android.widget.Toast.makeText(this, "No email client found", android.widget.Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}
