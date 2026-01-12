package com.simats.nutriaiprediction

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.view.Gravity
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import java.text.SimpleDateFormat
import java.util.*

class WaterTrackerActivity : AppCompatActivity() {

    private lateinit var prefs: SharedPreferences
    private val SCHEDULE_PREFS = "WaterSchedule"
    
    // Config
    private var goalAmount = 2500 // ml
    private val wakeTime = 7 // 7 AM
    private val bedTime = 22 // 10 PM
    private val interval = 2 // Every 2 hours
    private var slotAmount = 250 // ml per slot approx

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_water_tracker)
        
        prefs = getSharedPreferences(SCHEDULE_PREFS, Context.MODE_PRIVATE)

        findViewById<android.view.View>(R.id.btnBack).setOnClickListener { finish() }

        // Request Permission for Notifications (Android 13+)
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 101)
            }
        }
        
        // 1. Calculate Goal (Mock logic based on user stats if available, else default)
        // Weight * 35ml. Let's assume 70kg -> 2450ml ~ 2500ml
        // Steps: Add 300ml for activity.
        calculateGoal()

        // 2. Check for Daily Reset
        checkDailyReset()

        // 3. Render Schedule
        renderSchedule()
        
        // 4. Update Progress
        updateProgress()
        
        // 5. Schedule Notifications (Simple one-time setup check)
        if (!prefs.getBoolean("NOTIFICATIONS_SET", false)) {
            scheduleNotifications()
            prefs.edit().putBoolean("NOTIFICATIONS_SET", true).apply()
        }
    }
    
    private fun calculateGoal() {
         val userPrefs = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)
         val weight = userPrefs.getFloat("USER_WEIGHT", 70f)
         
         // Formula: Weight (kg) * 35ml
         goalAmount = (weight * 35).toInt()
         
         findViewById<TextView>(R.id.tvWaterGoal).text = "Goal: $goalAmount ml"
         
         // Update subtitle
         val subtitle = findViewById<TextView>(R.id.tvScheduleSubtitle) // Need to add ID to XML
         if (subtitle != null) {
             subtitle.text = "Based on your weight (${weight.toInt()}kg) and activity"
         }
    }

    private fun checkDailyReset() {
        val sdf = SimpleDateFormat("yyyyMMdd", Locale.getDefault())
        val today = sdf.format(Date())
        val lastDay = prefs.getString("LAST_LOG_DATE", "")
        
        if (lastDay != today) {
            // New Day: Clear all checks
            prefs.edit().clear().putString("LAST_LOG_DATE", today).apply()
        }
    }

    private fun renderSchedule() {
        val container = findViewById<LinearLayout>(R.id.laySchedule)
        container.removeAllViews()
        
        // Dynamic Slot Calculation
        // Calculate number of slots
        var count = 0
        var t = wakeTime
        while (t < bedTime) {
            count++
            t += interval
        }
        
        // Calculate amount per slot
        // e.g. 2450 / 8 = 306.25 -> 306ml
        if (count > 0) {
            slotAmount = goalAmount / count
        }
        
        var time = wakeTime
        while (time < bedTime) {
            val defaultKey = "SLOT_$time"
            // Check if user has a custom time for this slot
            val customTimeHour = prefs.getInt("SLOT_TIME_HOUR_$time", time)
            val customTimeMin = prefs.getInt("SLOT_TIME_MIN_$time", 0)
            
            val timeStr = formatTime(customTimeHour, customTimeMin)
            val isChecked = prefs.getBoolean(defaultKey, false)
            
            val itemRow = LinearLayout(this)
            itemRow.orientation = LinearLayout.HORIZONTAL
            itemRow.gravity = Gravity.CENTER_VERTICAL
            itemRow.setPadding(0, 16, 0, 16)
            
            // Time Text (Clickable to Edit)
            val tvTime = TextView(this)
            tvTime.text = timeStr
            tvTime.layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            tvTime.textSize = 16f
            tvTime.setTextColor(android.graphics.Color.DKGRAY)
            tvTime.setTypeface(null, android.graphics.Typeface.BOLD)
            
            // Edit Icon (Optional indication)
            val editIcon = ImageView(this)
            editIcon.setImageResource(android.R.drawable.ic_menu_edit)
            editIcon.setColorFilter(android.graphics.Color.GRAY)
            editIcon.layoutParams = LinearLayout.LayoutParams(40, 40)
            editIcon.setPadding(0,0,10,0)
            
            val timeLayout = LinearLayout(this)
            timeLayout.orientation = LinearLayout.HORIZONTAL
            timeLayout.gravity = Gravity.CENTER_VERTICAL
            timeLayout.layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            timeLayout.addView(tvTime)
            timeLayout.addView(editIcon)
            
            timeLayout.setOnClickListener {
                // Open Time Picker
                val picker = android.app.TimePickerDialog(this, { _, h, m ->
                    prefs.edit()
                        .putInt("SLOT_TIME_HOUR_$time", h)
                        .putInt("SLOT_TIME_MIN_$time", m)
                        .apply()
                    renderSchedule() // Re-render
                    scheduleNotifications() // Re-schedule
                }, customTimeHour, customTimeMin, false)
                picker.show()
            }
            
            // Amount Text
            val tvAmount = TextView(this)
            tvAmount.text = "${slotAmount}ml"
            tvAmount.textSize = 14f
            tvAmount.setTextColor(android.graphics.Color.GRAY)
            tvAmount.setPadding(0, 0, 32, 0)
            
            // Checkbox
            val checkbox = CheckBox(this)
            checkbox.isChecked = isChecked
            checkbox.buttonTintList = android.content.res.ColorStateList.valueOf(android.graphics.Color.parseColor("#0288D1"))
            
            checkbox.setOnCheckedChangeListener { _, checked ->
                prefs.edit().putBoolean(defaultKey, checked).apply()
                updateProgress()
                
                if (checked) {
                    Toast.makeText(this, "Great job! +${slotAmount}ml", Toast.LENGTH_SHORT).show()
                }
            }
            
            itemRow.addView(timeLayout) // Use the layout with icon
            itemRow.addView(tvAmount)
            itemRow.addView(checkbox)
            
            container.addView(itemRow)
            
            // Divider
            val div = android.view.View(this)
            div.layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 2)
            div.setBackgroundColor(android.graphics.Color.parseColor("#E0E0E0"))
            container.addView(div)
            
            time += interval
        }
    }
    
    private fun updateProgress() {
        var current = 0
        var time = wakeTime
        while (time < bedTime) {
            if (prefs.getBoolean("SLOT_$time", false)) {
                current += slotAmount
            }
            time += interval
        }
        
        val pb = findViewById<ProgressBar>(R.id.pbWater)
        val tvIntake = findViewById<TextView>(R.id.tvWaterIntake)
        
        pb.max = goalAmount
        pb.progress = current
        tvIntake.text = "$current ml"
    }
    
    private fun scheduleNotifications() {
        val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager
        
        // Loop through slots
        var time = wakeTime
        while (time < bedTime) {
            // Custom Time Logic
            val customTimeHour = prefs.getInt("SLOT_TIME_HOUR_$time", time)
            val customTimeMin = prefs.getInt("SLOT_TIME_MIN_$time", 0)
            
            val intent = Intent(this, WaterNotificationReceiver::class.java)
            // Use time as ID (seed) but unique enough
            val requestCode = time * 100 
            
            intent.putExtra("TIME", formatTime(customTimeHour, customTimeMin))
            intent.putExtra("AMOUNT", "${slotAmount}ml")

            val pendingIntent = PendingIntent.getBroadcast(
                this,
                requestCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            
            // Set Calendar
            var cal = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, customTimeHour)
                set(Calendar.MINUTE, customTimeMin)
                set(Calendar.SECOND, 0)
            }
            
            if (cal.timeInMillis <= System.currentTimeMillis()) {
               cal.add(Calendar.DAY_OF_YEAR, 1) // Schedule for tomorrow
            }
            
            // Allow Exact Alarm for reliability (Requires permission on Android 12+)
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
                if (alarmManager.canScheduleExactAlarms()) {
                     alarmManager.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        cal.timeInMillis,
                        pendingIntent
                    )
                } else {
                    // Fallback to inexact to prevent crash
                    alarmManager.set(
                        AlarmManager.RTC_WAKEUP,
                        cal.timeInMillis,
                        pendingIntent
                    )
                }
            } else {
                 alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    cal.timeInMillis,
                    pendingIntent
                )
            }
            
            time += interval
        }
        
        Toast.makeText(this, "Water reminders scheduled!", Toast.LENGTH_SHORT).show()
        
        // Trigger Immediate Feedback Notification
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as android.app.NotificationManager
        val channelId = "hydration_channel"
        
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            val channel = android.app.NotificationChannel(channelId, "Hydration Reminders", android.app.NotificationManager.IMPORTANCE_HIGH)
            notificationManager.createNotificationChannel(channel)
        }

        val notification = androidx.core.app.NotificationCompat.Builder(this, channelId)
            .setSmallIcon(R.drawable.ic_water_drop)
            .setContentTitle("Water Tracker Activated")
            .setContentText("We'll remind you to drink water throughout the day.")
            .setPriority(androidx.core.app.NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(999, notification) // ID 999 for setup
        
        // Save this setup notification to history too, so Bell Icon isn't empty
        val prefs = getSharedPreferences("NotificationHistory", Context.MODE_PRIVATE)
        val jsonString = prefs.getString("HISTORY_LIST", "[]")
        try {
            val jsonArray = org.json.JSONArray(jsonString)
            val newObj = org.json.JSONObject()
            newObj.put("title", "Water Tracker Activated")
            newObj.put("message", "We'll remind you to drink water throughout the day.")
            newObj.put("timestamp", System.currentTimeMillis())
            jsonArray.put(newObj)
            prefs.edit().putString("HISTORY_LIST", jsonArray.toString()).apply()
        } catch (e: Exception) { e.printStackTrace() }
        
        triggerTestNotification(alarmManager)
    }

    private fun triggerTestNotification(alarmManager: AlarmManager) {
        // --- DEBUG: Schedule a Test Notification for 15 seconds from now ---
        val testIntent = Intent(this, WaterNotificationReceiver::class.java)
        testIntent.putExtra("TIME", "Test")
        testIntent.putExtra("AMOUNT", "Test 100ml")
        val testPendingIntent = PendingIntent.getBroadcast(
            this,
            8888, 
            testIntent, 
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        val testTime = System.currentTimeMillis() + 15000 // 15 seconds
        
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
             if (alarmManager.canScheduleExactAlarms()) {
                 alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, testTime, testPendingIntent)
             } else {
                 // Fallback to inexact
                 alarmManager.set(AlarmManager.RTC_WAKEUP, testTime, testPendingIntent)
             }
        } else {
             alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, testTime, testPendingIntent)
        }
    }

    private fun formatTime(hour: Int, min: Int = 0): String {
        val minStr = if (min < 10) "0$min" else "$min"
        return if (hour < 12) "$hour:$minStr AM" else if (hour == 12) "12:$minStr PM" else "${hour - 12}:$minStr PM"
    }
}
