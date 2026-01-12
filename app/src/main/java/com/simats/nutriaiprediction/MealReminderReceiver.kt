package com.simats.nutriaiprediction

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.os.Build
import androidx.core.app.NotificationCompat
import org.json.JSONArray
import org.json.JSONObject

class MealReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val mealType = intent.getStringExtra("MEAL_TYPE") ?: "Meal"
        
        val title = "$mealType Time!"
        val message = "It's time for your $mealType. Don't forget to log it!"

        // 1. Show Notification
        showNotification(context, title, message)

        // 2. Save to History
        saveToHistory(context, title, message)
    }

    private fun showNotification(context: Context, title: String, message: String) {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channelId = "meal_reminders_channel"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Meal Reminders",
                NotificationManager.IMPORTANCE_HIGH
            )
            notificationManager.createNotificationChannel(channel)
        }

        val tapIntent = Intent(context, HomeFragment::class.java).apply { // Or AddMealActivity
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        // Note: Opening HomeFragment directly might need MainActivity wrapper, usually tap opens MainActivity
        val mainIntent = Intent(context, MainActivity::class.java)
        mainIntent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            mainIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_fire_orange) // Make sure this exists, or use ic_launcher
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)

        notificationManager.notify(System.currentTimeMillis().toInt(), builder.build())
    }

    private fun saveToHistory(context: Context, title: String, message: String) {
        val prefs = context.getSharedPreferences("NotificationHistory", Context.MODE_PRIVATE)
        val jsonString = prefs.getString("HISTORY_LIST", "[]")
        
        try {
            val jsonArray = JSONArray(jsonString)
            val newObj = JSONObject()
            newObj.put("title", title)
            newObj.put("message", message)
            newObj.put("timestamp", System.currentTimeMillis())
            
            // Add to beginning? JSON Array append adds to end. We can reverse when reading.
            jsonArray.put(newObj)
            
            prefs.edit().putString("HISTORY_LIST", jsonArray.toString()).apply()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
