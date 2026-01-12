package com.simats.nutriaiprediction

import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class HealthRecordsActivity : AppCompatActivity() {

    private lateinit var containerBmi: android.widget.LinearLayout
    private lateinit var containerDeficiency: android.widget.LinearLayout
    private lateinit var userId: String

    // Storing data for PDF export
    private val cachedBmiList = mutableListOf<org.json.JSONObject>()
    private val cachedDeficiencyList = mutableListOf<org.json.JSONObject>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_health_records)

        val prefs = getSharedPreferences("UserPrefs", android.content.Context.MODE_PRIVATE)
        userId = prefs.getString("USER_ID", "") ?: ""

        containerBmi = findViewById(R.id.containerBmiHistory)
        containerDeficiency = findViewById(R.id.containerDeficiencyReports)

        val ivBack = findViewById<ImageView>(R.id.ivBack)
        val layHeader = findViewById<View>(R.id.layHeader)
        val btnExport = findViewById<View>(R.id.btnExport)

        val backListener = View.OnClickListener { finish() }
        ivBack.setOnClickListener(backListener)
        layHeader.setOnClickListener(backListener)

        btnExport.setOnClickListener {
            exportToPdf()
        }
        
        loadRecords()
        loadSummary()
    }

    private fun loadSummary() {
        if (userId.isEmpty()) return
        Thread {
            val result = ApiClient.getJson("get_health_summary.php", mapOf("user_id" to userId))
            if (result.ok && result.json != null) {
                val score = result.json.optString("wellness_score")
                val nutrients = result.json.optString("nutrients_on_track")
                val consistency = result.json.optString("meal_consistency")
                
                runOnUiThread {
                    findViewById<android.widget.TextView>(R.id.tvWellnessScore).text = score
                    findViewById<android.widget.TextView>(R.id.tvNutrientsTrack).text = nutrients
                    findViewById<android.widget.TextView>(R.id.tvMealConsistency).text = consistency
                }
            }
        }.start()
    }

    private fun loadRecords() {
        if (userId.isEmpty()) return

        Thread {
            val result = ApiClient.getJson("get_health_records.php", mapOf("user_id" to userId))
            if (result.ok && result.json != null) {
                val bmiArray = result.json.optJSONArray("bmi_history")
                val defArray = result.json.optJSONArray("deficiency_reports")
                
                cachedBmiList.clear()
                cachedDeficiencyList.clear()
                
                if (bmiArray != null) {
                    for (i in 0 until bmiArray.length()) cachedBmiList.add(bmiArray.getJSONObject(i))
                }
                if (defArray != null) {
                    for (i in 0 until defArray.length()) cachedDeficiencyList.add(defArray.getJSONObject(i))
                }

                runOnUiThread {
                    populateBmiList(cachedBmiList)
                    populateDeficiencyList(cachedDeficiencyList)
                }
            } else {
                runOnUiThread {
                    Toast.makeText(this, "Failed to load records", Toast.LENGTH_SHORT).show()
                }
            }
        }.start()
    }

    private fun populateBmiList(list: List<org.json.JSONObject>) {
        containerBmi.removeAllViews()
        val inflater = android.view.LayoutInflater.from(this)
        
        if (list.isEmpty()) {
            val tv = android.widget.TextView(this)
            tv.text = "No BMI records found."
            tv.setTextColor(android.graphics.Color.GRAY)
            containerBmi.addView(tv)
            return
        }

        for (item in list) {
            val view = inflater.inflate(R.layout.item_bmi_record, containerBmi, false)
            val date = item.optString("date_recorded").split(" ")[0] // simple date
            val status = item.optString("status")
            val bmi = item.optString("bmi_value")
            val id = item.optString("id")

            view.findViewById<android.widget.TextView>(R.id.tvDate).text = date
            view.findViewById<android.widget.TextView>(R.id.tvStatus).text = "Status: $status"
            view.findViewById<android.widget.TextView>(R.id.tvBmiValue).text = bmi
            
            view.findViewById<View>(R.id.btnDelete).setOnClickListener {
                deleteRecord(id, "bmi")
            }
            containerBmi.addView(view)
        }
    }

    private fun populateDeficiencyList(list: List<org.json.JSONObject>) {
        containerDeficiency.removeAllViews()
        val inflater = android.view.LayoutInflater.from(this)
        
        if (list.isEmpty()) {
            val tv = android.widget.TextView(this)
            tv.text = "No Deficiency reports found."
            tv.setTextColor(android.graphics.Color.GRAY)
            containerDeficiency.addView(tv)
            return
        }

        for (item in list) {
            val view = inflater.inflate(R.layout.item_deficiency_record, containerDeficiency, false)
            val name = item.optString("nutrient_name")
            val level = item.optString("deficiency_level") // e.g. Moderate
            val date = item.optString("date_recorded").split(" ")[0]
            val id = item.optString("id")

            view.findViewById<android.widget.TextView>(R.id.tvNutrientName).text = name
            view.findViewById<android.widget.TextView>(R.id.tvDate).text = date
            val tvLevel = view.findViewById<android.widget.TextView>(R.id.tvLevel)
            tvLevel.text = level
            
            // simple color coding
            if (level.contains("High") || level.contains("Severe")) {
                tvLevel.setTextColor(android.graphics.Color.RED)
                tvLevel.backgroundTintList = android.content.res.ColorStateList.valueOf(android.graphics.Color.parseColor("#FFHCDD"))
            } else {
                 // default mild/moderate logic (already in xml) can be fine-tuned
            }

            view.findViewById<View>(R.id.btnDelete).setOnClickListener {
                 deleteRecord(id, "deficiency")
            }
            containerDeficiency.addView(view)
        }
    }

    private fun deleteRecord(id: String, type: String) {
        Thread {
            val params = mapOf("id" to id, "type" to type)
            val res = ApiClient.postForm("delete_health_record.php", params)
            runOnUiThread {
                if (res.ok) {
                    Toast.makeText(this, "Record deleted", Toast.LENGTH_SHORT).show()
                    loadRecords() // Refresh
                } else {
                    Toast.makeText(this, "Delete failed", Toast.LENGTH_SHORT).show()
                }
            }
        }.start()
    }

    private fun exportToPdf() {
        // Simple PDF generation
        val pdfDocument = android.graphics.pdf.PdfDocument()
        val pageInfo = android.graphics.pdf.PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4 size
        val page = pdfDocument.startPage(pageInfo)
        val canvas = page.canvas
        val paint = android.graphics.Paint()
        
        paint.color = android.graphics.Color.BLACK
        paint.textSize = 16f
        
        var y = 40f
        canvas.drawText("Health Records Report", 40f, y, paint)
        y += 30f
        paint.textSize = 12f
        canvas.drawText("Generated on: " + java.util.Date().toString(), 40f, y, paint)
        y += 40f
        
        // BMI Section
        paint.textSize = 14f
        paint.isFakeBoldText = true
        canvas.drawText("BMI History", 40f, y, paint)
        y += 20f
        paint.textSize = 12f
        paint.isFakeBoldText = false
        
        for (item in cachedBmiList) {
             val date = item.optString("date_recorded")
             val bmi = item.optString("bmi_value")
             val status = item.optString("status")
             canvas.drawText("$date - BMI: $bmi ($status)", 40f, y, paint)
             y += 20f
        }
        
        y += 20f
        // Deficiency Section
        paint.textSize = 14f
        paint.isFakeBoldText = true
        canvas.drawText("Deficiency Reports", 40f, y, paint)
        y += 20f
        paint.textSize = 12f
        paint.isFakeBoldText = false
        
        for (item in cachedDeficiencyList) {
             val date = item.optString("date_recorded")
             val name = item.optString("nutrient_name")
             val level = item.optString("deficiency_level")
             canvas.drawText("$date - $name: $level", 40f, y, paint)
             y += 20f
        }
        
        pdfDocument.finishPage(page)
        
        // Save file
        val file = java.io.File(getExternalFilesDir(null), "HealthRecords_NutriAI.pdf")
        try {
            pdfDocument.writeTo(java.io.FileOutputStream(file))
            Toast.makeText(this, "PDF saved to: ${file.absolutePath}", Toast.LENGTH_LONG).show()
        } catch (e: java.io.IOException) {
            e.printStackTrace()
            Toast.makeText(this, "Error saving PDF: ${e.message}", Toast.LENGTH_SHORT).show()
        }
        pdfDocument.close()
    }
}
