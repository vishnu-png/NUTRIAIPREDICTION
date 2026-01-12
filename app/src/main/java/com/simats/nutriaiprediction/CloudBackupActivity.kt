package com.simats.nutriaiprediction

import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class CloudBackupActivity : AppCompatActivity() {

    private val userId by lazy {
        getSharedPreferences("UserPrefs", MODE_PRIVATE).getString("USER_ID", "") ?: ""
    }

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
            performSync()
        }

        btnExportData.setOnClickListener {
            exportData()
        }

        loadStatus()
    }

    private fun loadStatus() {
        if (userId.isEmpty()) return
        Thread {
            val result = ApiClient.getJson("get_backup_status.php", mapOf("user_id" to userId))
            if (result.ok && result.json != null) {
                val lastSynced = result.json.optString("last_synced")
                val storageText = result.json.optString("storage_usage_text")
                val storagePct = result.json.optDouble("storage_percent").toInt()

                runOnUiThread {
                    findViewById<android.widget.TextView>(R.id.tvLastSynced).text = "Last synced: $lastSynced"
                    findViewById<android.widget.TextView>(R.id.tvStorageUsage).text = storageText
                    findViewById<android.widget.ProgressBar>(R.id.progressStorage).progress = storagePct
                }
            }
        }.start()
    }

    private fun performSync() {
        if (userId.isEmpty()) return
        Toast.makeText(this, "Syncing...", Toast.LENGTH_SHORT).show()
        
        Thread {
            val result = ApiClient.getJson("perform_sync.php", mapOf("user_id" to userId))
            runOnUiThread {
                if (result.ok) {
                    Toast.makeText(this, "Sync Complete!", Toast.LENGTH_SHORT).show()
                    loadStatus() // Refresh timestamp
                } else {
                    Toast.makeText(this, "Sync Failed", Toast.LENGTH_SHORT).show()
                }
            }
        }.start()
    }

    private fun exportData() {
        if (userId.isEmpty()) return
        Toast.makeText(this, "Generating PDF Report...", Toast.LENGTH_SHORT).show()

        Thread {
            val result = ApiClient.getJson("backup_data.php", mapOf("user_id" to userId))
            if (result.ok && result.json != null) {
                generatePdfBackup(result.json)
            } else {
                runOnUiThread {
                    Toast.makeText(this, "Export Failed", Toast.LENGTH_SHORT).show()
                }
            }
        }.start()
    }

    private fun generatePdfBackup(json: org.json.JSONObject) {
        try {
            val pdfDocument = android.graphics.pdf.PdfDocument()
            val pageInfo = android.graphics.pdf.PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4 size
            val page = pdfDocument.startPage(pageInfo)
            val canvas = page.canvas
            val paint = android.graphics.Paint()
            val titlePaint = android.graphics.Paint().apply { 
                textSize = 24f
                isFakeBoldText = true 
                color = android.graphics.Color.BLACK
            }
            val contentPaint = android.graphics.Paint().apply { textSize = 14f; color = android.graphics.Color.DKGRAY }

            var y = 50f
            
            // Title
            canvas.drawText("NutriAI - Data Backup Report", 50f, y, titlePaint)
            y += 40f
            paint.textSize = 12f
            canvas.drawText("Generated on: ${java.util.Date()}", 50f, y, paint)
            y += 40f

            // Profile
            val profile = json.optJSONObject("user_profile")
            if (profile != null) {
                canvas.drawText("User Profile:", 50f, y, titlePaint.apply { textSize = 18f })
                y += 30f
                canvas.drawText("Name: ${profile.optString("name")}", 50f, y, contentPaint)
                y += 20f
                canvas.drawText("Email: ${profile.optString("email")}", 50f, y, contentPaint)
                y += 20f
                canvas.drawText("Age: ${profile.optString("age")}, Weight: ${profile.optString("weight")}kg, Height: ${profile.optString("height")}cm", 50f, y, contentPaint)
                y += 40f
            }

            // Health Summary
            val summary = json.optJSONObject("summary")
            if (summary != null) {
                canvas.drawText("Total Nutrition Summary:", 50f, y, titlePaint.apply { textSize = 18f })
                y += 30f
                canvas.drawText("Calories: ${summary.optString("total_calories")}", 50f, y, contentPaint)
                y += 20f
                canvas.drawText("Protein: ${summary.optString("total_protein")}g", 50f, y, contentPaint)
                y += 40f
            }

            // BMI History
            val bmiList = json.optJSONArray("bmi_history")
            if (bmiList != null && bmiList.length() > 0) {
                canvas.drawText("BMI History (Last 5):", 50f, y, titlePaint.apply { textSize = 18f })
                y += 30f
                for (i in 0 until minOf(bmiList.length(), 5)) {
                    val item = bmiList.getJSONObject(i)
                    canvas.drawText("- ${item.optString("date_recorded")}: ${item.optString("bmi_value")} (${item.optString("status")})", 50f, y, contentPaint)
                    y += 20f
                }
                y += 20f
            }

            pdfDocument.finishPage(page)

            val fileName = "NutriAI_Report_${System.currentTimeMillis()}.pdf"
            val file = java.io.File(getExternalFilesDir(null), fileName)
            pdfDocument.writeTo(java.io.FileOutputStream(file))
            pdfDocument.close()

            runOnUiThread {
                Toast.makeText(this, "PDF Saved: ${file.absolutePath}", Toast.LENGTH_LONG).show()
            }

        } catch (e: Exception) {
            runOnUiThread {
                Toast.makeText(this, "Error creating PDF: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }
    
    private fun minOf(a: Int, b: Int): Int {
        return if (a <= b) a else b
    }
}
