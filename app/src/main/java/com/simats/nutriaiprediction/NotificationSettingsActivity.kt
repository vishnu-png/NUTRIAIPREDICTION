package com.simats.nutriaiprediction

import android.app.AlarmManager
import android.app.PendingIntent
import android.app.TimePickerDialog
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.util.Calendar
import java.util.Locale

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.app.ActivityCompat

class NotificationSettingsActivity : AppCompatActivity() {

    private lateinit var prefs: SharedPreferences

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            Toast.makeText(this, "Permission granted", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(this, "Notifications permission is required for reminders", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_notification_settings)

        prefs = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)

        // Header
        findViewById<View>(R.id.ivBack).setOnClickListener { finish() }
        findViewById<View>(R.id.layHeader).setOnClickListener { finish() }
        
        findViewById<View>(R.id.cardAllowNotifications).setOnClickListener {
            openNotificationSettings()
        }

        // Setup Items
        setupItem(R.id.itemBreakfast, "Breakfast", "Start your day right", 8, 0)
        setupItem(R.id.itemLunch, "Lunch", "Keep your energy up", 13, 0)
        setupItem(R.id.itemSnack, "Snack", "A healthy boost", 16, 30) // 4:30 PM
        setupItem(R.id.itemDinner, "Dinner", "End the day well", 20, 0) // 8:00 PM
    }

    private fun setupItem(itemId: Int, label: String, summary: String, defaultHour: Int, defaultMin: Int) {
        val root = findViewById<View>(itemId)
        val tvLabel = root.findViewById<TextView>(R.id.tvLabel)
        val tvSummary = root.findViewById<TextView>(R.id.tvSummary)
        val tvTime = root.findViewById<TextView>(R.id.tvTime)
        val btnActivate = root.findViewById<TextView>(R.id.btnActivate)

        tvLabel.text = label
        tvSummary.text = summary

        // Load saved time or default
        val savedHour = prefs.getInt("NOTIF_${label.uppercase()}_HOUR", defaultHour)
        val savedMin = prefs.getInt("NOTIF_${label.uppercase()}_MIN", defaultMin)
        val isEnabled = prefs.getBoolean("NOTIF_${label.uppercase()}_ENABLED", false)

        tvTime.text = formatTime(savedHour, savedMin)
        updateActivateButtonState(btnActivate, isEnabled)

        tvTime.setOnClickListener {
            showTimePicker(label, savedHour, savedMin, tvTime)
        }
        
        btnActivate.setOnClickListener {
            // Check permission on Android 13+
            if (Build.VERSION.SDK_INT >= 33) {
                 if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                     requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                     return@setOnClickListener
                 }
            }

            val outputEnabled = !prefs.getBoolean("NOTIF_${label.uppercase()}_ENABLED", false)
             prefs.edit().putBoolean("NOTIF_${label.uppercase()}_ENABLED", outputEnabled).apply()
             updateActivateButtonState(btnActivate, outputEnabled)
             
             if (outputEnabled) {
                 scheduleAlarm(label, savedHour, savedMin)
                 Toast.makeText(this, "$label reminder activated!", Toast.LENGTH_SHORT).show()
                 
                 // TEST: Schedule a verification 5 secs later
                 val testIntent = Intent(this, MealReminderReceiver::class.java).apply {
                    putExtra("MEAL_TYPE", "$label (Test)")
                 }
                 val testPending = PendingIntent.getBroadcast(
                    this,
                    label.hashCode() + 999,
                    testIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                 )
                 val testManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager
                 
                 if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                     if (testManager.canScheduleExactAlarms()) {
                         testManager.setExact(AlarmManager.RTC_WAKEUP, System.currentTimeMillis() + 5000, testPending)
                     } else {
                         // Fallback to inexact or guide user (but for test just don't crash)
                         // Toast.makeText(this, "Exact alarm permission needed for precise test", Toast.LENGTH_SHORT).show()
                         testManager.set(AlarmManager.RTC_WAKEUP, System.currentTimeMillis() + 5000, testPending)
                     }
                 } else {
                     testManager.setExact(AlarmManager.RTC_WAKEUP, System.currentTimeMillis() + 5000, testPending)
                 }
                 
             } else {
                 cancelAlarm(label)
                 Toast.makeText(this, "$label reminder deactivated.", Toast.LENGTH_SHORT).show()
             }
        }
    }
    
    private fun updateActivateButtonState(btn: TextView, isEnabled: Boolean) {
        if (isEnabled) {
            btn.text = "Active"
            btn.setTextColor(applicationContext.getColor(R.color.brand_green)) // Assuming brand_green exists, else use hardcoded or theme color
            btn.alpha = 1.0f
        } else {
            btn.text = "Activate"
            btn.setTextColor(applicationContext.getColor(R.color.text_secondary)) // Grayish
            btn.alpha = 0.6f
        }
    }

    private fun showTimePicker(label: String, currentHour: Int, currentMin: Int, tvTime: TextView) {
        val picker = TimePickerDialog(this, { _, hourOfDay, minute ->
            // Update UI
            tvTime.text = formatTime(hourOfDay, minute)

            // Save Prefs
            prefs.edit()
                .putInt("NOTIF_${label.uppercase()}_HOUR", hourOfDay)
                .putInt("NOTIF_${label.uppercase()}_MIN", minute)
                .apply()

            // Schedule Alarm
            scheduleAlarm(label, hourOfDay, minute)

            Toast.makeText(this, "$label reminder set!", Toast.LENGTH_SHORT).show()

        }, currentHour, currentMin, false) // false = 12 hour format usually preferred for "AM/PM" UI
        picker.show()
    }

    private fun formatTime(hour: Int, min: Int): String {
        val cal = Calendar.getInstance()
        cal.set(Calendar.HOUR_OF_DAY, hour)
        cal.set(Calendar.MINUTE, min)
        // SimpleDateFormat "hh:mm a"
        val sdf = java.text.SimpleDateFormat("hh:mm a", Locale.getDefault())
        return sdf.format(cal.time)
    }

    private fun scheduleAlarm(label: String, hour: Int, min: Int) {
        val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(this, MealReminderReceiver::class.java).apply {
            putExtra("MEAL_TYPE", label)
        }
        
        // Unique ID based on label hash to update existing
        val requestCode = label.hashCode()

        val pendingIntent = PendingIntent.getBroadcast(
            this,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, min)
            set(Calendar.SECOND, 0)
        }
        
        // If time is past, schedule for tomorrow
        if (cal.timeInMillis <= System.currentTimeMillis()) {
            cal.add(Calendar.DAY_OF_YEAR, 1)
        }

        // Use setRepeating or setExact. For strict accuracy setExactAndAllowWhileIdle is best, 
        // but setInexactRepeating is better for battery. User asked for "real", implying reliability.
        // Let's use setRepeating for simplicity of daily recurrence.
        
        alarmManager.setRepeating(
            AlarmManager.RTC_WAKEUP,
            cal.timeInMillis,
            AlarmManager.INTERVAL_DAY,
            pendingIntent
        )
    }

    private fun cancelAlarm(label: String) {
        val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(this, MealReminderReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            this,
            label.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
    }

    private fun openNotificationSettings() {
        val intent = Intent()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            intent.action = android.provider.Settings.ACTION_APP_NOTIFICATION_SETTINGS
            intent.putExtra(android.provider.Settings.EXTRA_APP_PACKAGE, packageName)
        } else {
            intent.action = "android.settings.APP_NOTIFICATION_SETTINGS"
            intent.putExtra("app_package", packageName)
            intent.putExtra("app_uid", applicationInfo.uid)
        }
        startActivity(intent)
    }
}
