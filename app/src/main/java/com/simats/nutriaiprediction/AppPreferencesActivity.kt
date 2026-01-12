package com.simats.nutriaiprediction

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ImageView

import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.content.ContextCompat

class AppPreferencesActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Explicitly force Light Mode for this activity
        androidx.appcompat.app.AppCompatDelegate.setDefaultNightMode(androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_NO)
        
        setContentView(R.layout.activity_app_preferences)

        val ivBack = findViewById<ImageView>(R.id.ivBack)
        val layHeader = findViewById<View>(R.id.layHeader)
        val btnResetData = findViewById<View>(R.id.btnResetData)

        val prefs = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)

        // 1. Back Navigation
        val backListener = View.OnClickListener { finish() }
        ivBack.setOnClickListener(backListener)
        layHeader.setOnClickListener(backListener)
        

        
        // 3. About & Legal
        findViewById<View>(R.id.btnPrivacyPolicy).setOnClickListener {
             val intent = Intent(this, LegalTextActivity::class.java)
             intent.putExtra("TITLE", "Privacy Policy")
             intent.putExtra("CONTENT_RES_ID", R.string.privacy_policy_content)
             startActivity(intent)
        }

        findViewById<View>(R.id.btnTerms).setOnClickListener {
             val intent = Intent(this, LegalTextActivity::class.java)
             intent.putExtra("TITLE", "Terms of Service")
             intent.putExtra("CONTENT_RES_ID", R.string.terms_content)
             startActivity(intent)
        }
        
        // Set Version Name
        try {
            val pInfo = packageManager.getPackageInfo(packageName, 0)
            val version = pInfo.versionName
            findViewById<android.widget.TextView>(R.id.tvAppVersion).text = "v$version"
        } catch (e: Exception) {
            e.printStackTrace()
        }
        // 4. Reset Data
        btnResetData.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Reset App Data")
                .setMessage("Are you sure you want to delete all your data and sign out? This cannot be undone.")
                .setPositiveButton("Reset") { _, _ ->
                     // Clear Prefs
                     prefs.edit().clear().apply()
                     getSharedPreferences("NotificationHistory", Context.MODE_PRIVATE).edit().clear().apply()
                     
                     // Clear other prefs if any (e.g. login tokens)
                     // Navigate to Welcome
                     val intent = Intent(this, AuthOptionActivity::class.java)
                     intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                     startActivity(intent)
                     
                     Toast.makeText(this, "App data reset!", Toast.LENGTH_SHORT).show()
                }
                .setNegativeButton("Cancel", null)
                .show()
        }
    }
    

}
