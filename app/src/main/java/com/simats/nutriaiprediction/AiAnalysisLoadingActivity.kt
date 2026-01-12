package com.simats.nutriaiprediction

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton

class AiAnalysisLoadingActivity : AppCompatActivity() {

    private val fitnessOptions = com.google.android.gms.fitness.FitnessOptions.builder()
        .addDataType(com.google.android.gms.fitness.data.DataType.TYPE_STEP_COUNT_DELTA, com.google.android.gms.fitness.FitnessOptions.ACCESS_READ)
        .addDataType(com.google.android.gms.fitness.data.DataType.AGGREGATE_STEP_COUNT_DELTA, com.google.android.gms.fitness.FitnessOptions.ACCESS_READ)
        .addDataType(com.google.android.gms.fitness.data.DataType.TYPE_CALORIES_EXPENDED, com.google.android.gms.fitness.FitnessOptions.ACCESS_READ)
        .addDataType(com.google.android.gms.fitness.data.DataType.AGGREGATE_CALORIES_EXPENDED, com.google.android.gms.fitness.FitnessOptions.ACCESS_READ)
        .addDataType(com.google.android.gms.fitness.data.DataType.TYPE_HEART_RATE_BPM, com.google.android.gms.fitness.FitnessOptions.ACCESS_READ)
        .addDataType(com.google.android.gms.fitness.data.DataType.AGGREGATE_HEART_RATE_SUMMARY, com.google.android.gms.fitness.FitnessOptions.ACCESS_READ)
        .build()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_ai_analysis_loading)
        
        // Start Data Fetch
        fetchGoogleFitData()
        animateProgress()
    }
    
    private fun animateProgress() {
        val progressBar = findViewById<android.widget.ProgressBar>(R.id.progressBarAi)
        val tvProgress = findViewById<android.widget.TextView>(R.id.tvProgress)
        val handler = Handler(Looper.getMainLooper())
        var progress = 0
        
        val runnable = object : Runnable {
            override fun run() {
                if (progress < 90) { // Analysis triggers finish at 100 separately
                    progress += 2
                    progressBar.progress = progress
                    tvProgress.text = "$progress%"
                    handler.postDelayed(this, 50) // 50ms * 45 steps = ~2.25 seconds
                }
            }
        }
        handler.post(runnable)
    }
    
    private fun fetchGoogleFitData() {
        // Check permissions
        val account = com.google.android.gms.auth.api.signin.GoogleSignIn.getAccountForExtension(this, fitnessOptions)
        
        if (!com.google.android.gms.auth.api.signin.GoogleSignIn.hasPermissions(account, fitnessOptions)) {
            // If permissions missing, just proceed with 0s or ask? 
            // Better to ask or just notify. For now, let's try to ask if missing, but usually this flow assumes connected.
             com.google.android.gms.auth.api.signin.GoogleSignIn.requestPermissions(
                this,
                1001,
                account,
                fitnessOptions
            )
            return
        }
        
        // Read History
        val endTime = java.util.Calendar.getInstance().timeInMillis
        val startTime = java.util.Calendar.getInstance().apply {
            set(java.util.Calendar.HOUR_OF_DAY, 0)
            set(java.util.Calendar.MINUTE, 0)
            set(java.util.Calendar.SECOND, 0)
        }.timeInMillis
        
        val readRequest = com.google.android.gms.fitness.request.DataReadRequest.Builder()
            .aggregate(com.google.android.gms.fitness.data.DataType.TYPE_STEP_COUNT_DELTA, com.google.android.gms.fitness.data.DataType.AGGREGATE_STEP_COUNT_DELTA)
            .aggregate(com.google.android.gms.fitness.data.DataType.TYPE_CALORIES_EXPENDED, com.google.android.gms.fitness.data.DataType.AGGREGATE_CALORIES_EXPENDED)
            .aggregate(com.google.android.gms.fitness.data.DataType.TYPE_HEART_RATE_BPM, com.google.android.gms.fitness.data.DataType.AGGREGATE_HEART_RATE_SUMMARY)
            .bucketByTime(1, java.util.concurrent.TimeUnit.DAYS)
            .setTimeRange(startTime, endTime, java.util.concurrent.TimeUnit.MILLISECONDS)
            .build()
            
        com.google.android.gms.fitness.Fitness.getHistoryClient(this, account)
            .readData(readRequest)
            .addOnSuccessListener { response ->
                // Parse Data
                var totalSteps = 0
                var totalCalsBurned = 0.0
                var avgHeartRate = 0.0
                
                if (response.buckets.isNotEmpty()) {
                    for (bucket in response.buckets) {
                        for (dataSet in bucket.dataSets) {
                            if (dataSet.dataType == com.google.android.gms.fitness.data.DataType.AGGREGATE_STEP_COUNT_DELTA) {
                                for (dp in dataSet.dataPoints) {
                                    totalSteps += dp.getValue(com.google.android.gms.fitness.data.Field.FIELD_STEPS).asInt()
                                }
                            }
                            if (dataSet.dataType == com.google.android.gms.fitness.data.DataType.AGGREGATE_CALORIES_EXPENDED) {
                                for (dp in dataSet.dataPoints) {
                                    totalCalsBurned += dp.getValue(com.google.android.gms.fitness.data.Field.FIELD_CALORIES).asFloat()
                                }
                            }
                             if (dataSet.dataType == com.google.android.gms.fitness.data.DataType.AGGREGATE_HEART_RATE_SUMMARY) {
                                for (dp in dataSet.dataPoints) {
                                    avgHeartRate = dp.getValue(com.google.android.gms.fitness.data.Field.FIELD_AVERAGE).asFloat().toDouble()
                                }
                            }
                        }
                    }
                }
                
                proceedToResults(totalSteps, totalCalsBurned, avgHeartRate)
            }
            .addOnFailureListener { e ->
                android.util.Log.e("AiAnalysis", "Fit read failed", e)
                // Proceed with 0s on error
                proceedToResults(0, 0.0, 0.0)
            }
    }
    
    private fun proceedToResults(steps: Int, calsBurned: Double, heartRate: Double) {
        val progressBar = findViewById<android.widget.ProgressBar>(R.id.progressBarAi)
        val tvProgress = findViewById<android.widget.TextView>(R.id.tvProgress)
        
        // Complete the progress to 100%
        progressBar.progress = 100
        tvProgress.text = "100%"
    
        // Collect Nutrition Data passed from previous screen
        val intentIn = intent
        val nutCals = intentIn.getDoubleExtra("NUTRITION_CALS", 0.0)
        val nutPro = intentIn.getDoubleExtra("NUTRITION_PRO", 0.0)
        val nutCarbs = intentIn.getDoubleExtra("NUTRITION_CARBS", 0.0)
        val nutFat = intentIn.getDoubleExtra("NUTRITION_FAT", 0.0)
        
        // Wait a small delay to simulate processing (UX)
        Handler(Looper.getMainLooper()).postDelayed({
            val intentOut = Intent(this, AnalysisResultsActivity::class.java)
            // Pass EVERYTHING
            intentOut.putExtra("FIT_STEPS", steps)
            intentOut.putExtra("FIT_CALS_BURNED", calsBurned)
            
            // Prioritize Live Data if available
            val liveHr = intentIn.getIntExtra("LIVE_HEART_RATE", 0)
            val finalHr = if (liveHr > 0) liveHr.toDouble() else heartRate
            
            intentOut.putExtra("FIT_HEART_RATE", finalHr)
            
            intentOut.putExtra("NUT_CALS", nutCals)
            intentOut.putExtra("NUT_PRO", nutPro)
            intentOut.putExtra("NUT_CARBS", nutCarbs)
            intentOut.putExtra("NUT_FAT", nutFat)
            
            startActivity(intentOut)
            finish() // Close loading screen
        }, 500)
    }
    
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 1001) {
            // Retry fetch after permission
            fetchGoogleFitData()
        }
    }
}
