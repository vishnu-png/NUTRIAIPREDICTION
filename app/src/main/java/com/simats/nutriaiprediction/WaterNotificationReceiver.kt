package com.simats.nutriaiprediction

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import androidx.core.app.NotificationCompat
import android.os.Build

class WaterNotificationReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val amount = intent.getStringExtra("AMOUNT") ?: "200ml"
        val time = intent.getStringExtra("TIME") ?: "now"

        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channelId = "hydration_channel"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(channelId, "Hydration Reminders", NotificationManager.IMPORTANCE_HIGH)
            notificationManager.createNotificationChannel(channel)
        }

        val tapIntent = Intent(context, WaterTrackerActivity::class.java)
        tapIntent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        val pendingIntent = PendingIntent.getActivity(context, 0, tapIntent, PendingIntent.FLAG_IMMUTABLE)

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_water_drop)
            .setContentTitle("It's time to drink water!")
            .setContentText("Drink $amount at $time to stay on track.")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        notificationManager.notify(System.currentTimeMillis().toInt(), notification)
        
        // Save to In-App History for "Bell Icon"
        saveToHistory(context, "Hydration Alert", "Time to drink $amount water!")
    }

    private fun saveToHistory(context: Context, title: String, message: String) {
        val prefs = context.getSharedPreferences("NotificationHistory", Context.MODE_PRIVATE)
        val jsonString = prefs.getString("HISTORY_LIST", "[]")
        
        try {
            val jsonArray = org.json.JSONArray(jsonString)
            val newObj = org.json.JSONObject()
            newObj.put("title", title)
            newObj.put("message", message)
            newObj.put("timestamp", System.currentTimeMillis())
            
            jsonArray.put(newObj)
            
            prefs.edit().putString("HISTORY_LIST", jsonArray.toString()).apply()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
