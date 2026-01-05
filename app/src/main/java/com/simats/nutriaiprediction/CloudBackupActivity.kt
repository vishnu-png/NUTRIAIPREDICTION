package com.simats.nutriaiprediction

import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class CloudBackupActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_cloud_backup)

        val ivBack = findViewById<ImageView>(R.id.ivBack)
        val layHeader = findViewById<View>(R.id.layHeader)
        val btnSync = findViewById<View>(R.id.btnSync)
        val btnExportData = findViewById<View>(R.id.btnExportData)

        val backListener = View.OnClickListener { finish() }
        ivBack.setOnClickListener(backListener)
        layHeader.setOnClickListener(backListener)

        btnSync.setOnClickListener {
            Toast.makeText(this, "Syncing...", Toast.LENGTH_SHORT).show()
        }

        btnExportData.setOnClickListener {
            Toast.makeText(this, "Data Exported!", Toast.LENGTH_SHORT).show()
        }
    }
}
