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


        val prefs = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)

        // 1. Back Navigation
        val backListener = View.OnClickListener { finish() }
        ivBack.setOnClickListener(backListener)
        layHeader.setOnClickListener(backListener)
        

        
        // 3. About & Legal
        findViewById<View>(R.id.btnPrivacyPolicy).setOnClickListener {
             startActivity(Intent(this, PrivacyPolicyActivity::class.java))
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
        // 4. Delete Account
        findViewById<View>(R.id.btnDeleteAccount).setOnClickListener {
            startActivity(Intent(this, DeleteAccountActivity::class.java))
        }


    }
    

}
