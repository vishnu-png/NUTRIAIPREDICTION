
package com.simats.nutriaiprediction


import android.Manifest
import android.bluetooth.*
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton
import androidx.core.app.ActivityCompat
import java.util.*

class SensorDashboardActivity : AppCompatActivity() {
    private var bluetoothGatt: BluetoothGatt? = null
    private var deviceAddress: String? = null
    private var sharedPreferences: android.content.SharedPreferences? = null
    private var useGoogleFit = false

    // UUIDs
    private val HEART_RATE_SERVICE_UUID = UUID.fromString("0000180d-0000-1000-8000-00805f9b34fb")
    private val HEART_RATE_MEASUREMENT_CHAR_UUID = UUID.fromString("00002a37-0000-1000-8000-00805f9b34fb")
    private val CLIENT_CHARACTERISTIC_CONFIG_UUID = UUID.fromString("00002902-0000-1000-8000-00805f9b34fb")

    // UI Elements
    private lateinit var tvHeartRateValue: TextView
    private lateinit var tvLiveStatus: TextView
    private lateinit var tvConnectedDevice: TextView
    
    // Data holders
    private var heartPtsForIntent = 0
    private var stepCountForIntent = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_sensor_dashboard)

        initializeViews()
        sharedPreferences = getSharedPreferences("SensorPrefs", Context.MODE_PRIVATE)
        
        useGoogleFit = intent.getBooleanExtra("USE_GOOGLE_FIT", false)
        val passedAddress = intent.getStringExtra("DEVICE_ADDRESS")
        
        if (useGoogleFit) {
             connectToGoogleFit()
        } else if (passedAddress != null) {
            deviceAddress = passedAddress
            saveDeviceAddress(passedAddress)
            connectToDevice(passedAddress)
        } else {
            // Auto-reconnect try
            val savedAddress = sharedPreferences?.getString("LAST_DEVICE_ADDRESS", null)
            if (savedAddress != null) {
                deviceAddress = savedAddress
                connectToDevice(savedAddress)
            } else {
                Toast.makeText(this, "No device to auto-connect", Toast.LENGTH_SHORT).show()
                tvConnectedDevice.text = "No device connected"
            }
        }

        // Back button removed as it's not in layout
    }

    private fun connectToGoogleFit() {
         try {
             tvConnectedDevice.text = "Connected to: Google Fit"
             tvLiveStatus.text = "Reading phone sensors..."
             
             // Toggle UI: Data-Driven
             findViewById<androidx.cardview.widget.CardView>(R.id.cardHeartRate).visibility = android.view.View.GONE
             
             // Show New Fit UI
             findViewById<android.widget.FrameLayout>(R.id.layRings).visibility = android.view.View.VISIBLE
             findViewById<android.widget.LinearLayout>(R.id.layStats).visibility = android.view.View.VISIBLE
             findViewById<android.widget.LinearLayout>(R.id.layLegend).visibility = android.view.View.VISIBLE
         
         // Read Daily Steps & Calories & NEW Types
         // Read Daily Steps & Calories & NEW Types
         val fitnessOptions = com.google.android.gms.fitness.FitnessOptions.builder()
            .addDataType(com.google.android.gms.fitness.data.DataType.TYPE_STEP_COUNT_DELTA, com.google.android.gms.fitness.FitnessOptions.ACCESS_READ)
            .addDataType(com.google.android.gms.fitness.data.DataType.AGGREGATE_STEP_COUNT_DELTA, com.google.android.gms.fitness.FitnessOptions.ACCESS_READ)
            .addDataType(com.google.android.gms.fitness.data.DataType.TYPE_CALORIES_EXPENDED, com.google.android.gms.fitness.FitnessOptions.ACCESS_READ)
            .addDataType(com.google.android.gms.fitness.data.DataType.AGGREGATE_CALORIES_EXPENDED, com.google.android.gms.fitness.FitnessOptions.ACCESS_READ)
            .addDataType(com.google.android.gms.fitness.data.DataType.TYPE_HEART_POINTS, com.google.android.gms.fitness.FitnessOptions.ACCESS_READ)
            .addDataType(com.google.android.gms.fitness.data.DataType.AGGREGATE_HEART_POINTS, com.google.android.gms.fitness.FitnessOptions.ACCESS_READ)
            .addDataType(com.google.android.gms.fitness.data.DataType.TYPE_DISTANCE_DELTA, com.google.android.gms.fitness.FitnessOptions.ACCESS_READ)
            .addDataType(com.google.android.gms.fitness.data.DataType.AGGREGATE_DISTANCE_DELTA, com.google.android.gms.fitness.FitnessOptions.ACCESS_READ)
            .addDataType(com.google.android.gms.fitness.data.DataType.TYPE_MOVE_MINUTES, com.google.android.gms.fitness.FitnessOptions.ACCESS_READ)
            .addDataType(com.google.android.gms.fitness.data.DataType.AGGREGATE_MOVE_MINUTES, com.google.android.gms.fitness.FitnessOptions.ACCESS_READ)
            .build()
            
         val account = com.google.android.gms.auth.api.signin.GoogleSignIn.getAccountForExtension(this, fitnessOptions)
         
         if (!com.google.android.gms.auth.api.signin.GoogleSignIn.hasPermissions(account, fitnessOptions)) {
             com.google.android.gms.auth.api.signin.GoogleSignIn.requestPermissions(
                 this,
                 1001,
                 account,
                 fitnessOptions
             )
             return
         }
         
         // 1. Steps
         com.google.android.gms.fitness.Fitness.getHistoryClient(this, account)
            .readDailyTotal(com.google.android.gms.fitness.data.DataType.TYPE_STEP_COUNT_DELTA)
            .addOnSuccessListener { result ->
                val totalSteps = if (result.dataPoints.isEmpty()) 0 else result.dataPoints[0].getValue(com.google.android.gms.fitness.data.Field.FIELD_STEPS).asInt()
                findViewById<TextView>(R.id.tvCenterSteps).text = java.text.NumberFormat.getNumberInstance(java.util.Locale.US).format(totalSteps)
                
                // Update Progress (Goal: 10000)
                val progress = ((totalSteps.toFloat() / 10000f) * 100).toInt()
                findViewById<android.widget.ProgressBar>(R.id.progressSteps).progress = progress.coerceAtMost(100)
                
                stepCountForIntent = totalSteps // Save for intent
            }
            .addOnFailureListener { Log.e("Dashboard", "Steps failed", it) }
            
         // 2. Calories
         com.google.android.gms.fitness.Fitness.getHistoryClient(this, account)
            .readDailyTotal(com.google.android.gms.fitness.data.DataType.TYPE_CALORIES_EXPENDED)
            .addOnSuccessListener { result ->
                val totalCals = if (result.dataPoints.isEmpty()) 0f else result.dataPoints[0].getValue(com.google.android.gms.fitness.data.Field.FIELD_CALORIES).asFloat()
                findViewById<TextView>(R.id.tvCalsVal).text = totalCals.toInt().toString()
            }
            
        // 3. Heart Points
         com.google.android.gms.fitness.Fitness.getHistoryClient(this, account)
            .readDailyTotal(com.google.android.gms.fitness.data.DataType.TYPE_HEART_POINTS)
            .addOnSuccessListener { result ->
                val pts = if (result.dataPoints.isEmpty()) 0f else result.dataPoints[0].getValue(com.google.android.gms.fitness.data.Field.FIELD_INTENSITY).asFloat()
                findViewById<TextView>(R.id.tvCenterVal).text = pts.toInt().toString()
                
                // Update Progress (Goal: 150)
                val progress = ((pts / 150f) * 100).toInt()
                findViewById<android.widget.ProgressBar>(R.id.progressHeart).progress = progress.coerceAtMost(100)
                
                heartPtsForIntent = pts.toInt()
            }
            
        // 4. Distance
         com.google.android.gms.fitness.Fitness.getHistoryClient(this, account)
            .readDailyTotal(com.google.android.gms.fitness.data.DataType.TYPE_DISTANCE_DELTA)
            .addOnSuccessListener { result ->
                val dist = if (result.dataPoints.isEmpty()) 0f else result.dataPoints[0].getValue(com.google.android.gms.fitness.data.Field.FIELD_DISTANCE).asFloat()
                val km = dist / 1000
                findViewById<TextView>(R.id.tvDistVal).text = String.format("%.2f", km)
            }
            
             // 5. Move Min
          com.google.android.gms.fitness.Fitness.getHistoryClient(this, account)
             .readDailyTotal(com.google.android.gms.fitness.data.DataType.TYPE_MOVE_MINUTES)
             .addOnSuccessListener { result ->
                 val mins = if (result.dataPoints.isEmpty()) 0 else result.dataPoints[0].getValue(com.google.android.gms.fitness.data.Field.FIELD_DURATION).asInt()
                 findViewById<TextView>(R.id.tvMoveMinVal).text = mins.toString()
             }
      } catch (e: Exception) {
            Log.e("FitCrash", "Error in connectToGoogleFit", e)
            Toast.makeText(this, "Fit Error: ${e.message}", Toast.LENGTH_LONG).show()
      }
    }

    private fun initializeViews() {
        tvHeartRateValue = findViewById(R.id.tvHeartRateValue)
        tvLiveStatus = findViewById(R.id.tvLiveStatus)
        tvConnectedDevice = findViewById(R.id.tvConnectedDevice)
        
        findViewById<AppCompatButton>(R.id.btnViewNutrition).setOnClickListener {
            val intent = Intent(this, NutritionReportActivity::class.java)
            // Pass the last measured heart rate
            val currentHr = try {
                 tvHeartRateValue.text.toString().toInt()
            } catch (e: Exception) { 0 }
            
            intent.putExtra("LIVE_HEART_RATE", currentHr)
            startActivity(intent)
        }
        
        // Detail View Click
        findViewById<android.widget.FrameLayout>(R.id.layRings).setOnClickListener {
             val intent = Intent(this, FitDetailActivity::class.java)
             intent.putExtra("HEART_PTS", heartPtsForIntent)
             intent.putExtra("STEPS", stepCountForIntent)
             startActivity(intent)
        }
        findViewById<AppCompatButton>(R.id.btnHomePage).setOnClickListener {
             val intent = Intent(this, LoginMethodActivity::class.java)
             intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
             startActivity(intent)
        }
        
        findViewById<android.view.View>(R.id.containerProfile).setOnClickListener {
            startActivity(Intent(this, ProfileSettingsActivity::class.java))
        }

        findViewById<android.view.View>(R.id.cardAiInsights)?.setOnClickListener {
            startActivity(Intent(this, InsightDetailActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        loadProfileImage()
    }

    private fun loadProfileImage() {
        try {
            val userPrefs = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)
            val path = userPrefs.getString("PROFILE_IMG_PATH", null)
            val iv = findViewById<ImageView>(R.id.ivProfileImage)
            
            if (path != null) {
                val file = java.io.File(path)
                if (file.exists()) {
                    iv.setImageURI(android.net.Uri.fromFile(file))
                }
            } else {
                 // Reset if no image (optional, in case user removed it)
                 iv.setImageResource(R.drawable.ic_profile_placeholder)
            }
        } catch (e: Exception) {
            Log.e("Dashboard", "Error loading profile image", e)
        }
    }

    private fun saveDeviceAddress(address: String) {
        sharedPreferences?.edit()?.putString("LAST_DEVICE_ADDRESS", address)?.apply()
    }

    private fun connectToDevice(address: String) {
        val bluetoothManager = getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager
        val adapter = bluetoothManager.adapter
        try {
             val device = adapter.getRemoteDevice(address)
             runOnUiThread { 
                 tvConnectedDevice.text = "Connecting to: ${device.name ?: address}..."
                 
                 // Show Live UI, Hide Fit UI
                 findViewById<androidx.cardview.widget.CardView>(R.id.cardHeartRate).visibility = android.view.View.VISIBLE
                 findViewById<android.widget.FrameLayout>(R.id.layRings).visibility = android.view.View.GONE
                 findViewById<android.widget.LinearLayout>(R.id.layStats).visibility = android.view.View.GONE
                 findViewById<android.widget.LinearLayout>(R.id.layLegend).visibility = android.view.View.GONE
             }
             
             if (ActivityCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_CONNECT) == PackageManager.PERMISSION_GRANTED) {
                 // Connect with autoConnect=false for faster initial connection
                 // Use TRANSPORT_LE to force Low Energy transport, helpful for dual-mode devices
                 if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
                    bluetoothGatt = device.connectGatt(this, false, gattCallback, BluetoothDevice.TRANSPORT_LE)
                 } else {
                    bluetoothGatt = device.connectGatt(this, false, gattCallback)
                 }
             }
        } catch (e: IllegalArgumentException) {
            Toast.makeText(this, "Invalid Device Address", Toast.LENGTH_SHORT).show()
        }
    }

    private val gattCallback = object : BluetoothGattCallback() {
        override fun onConnectionStateChange(gatt: BluetoothGatt, status: Int, newState: Int) {
            if (newState == BluetoothProfile.STATE_CONNECTED) {
                if (ActivityCompat.checkSelfPermission(this@SensorDashboardActivity, Manifest.permission.BLUETOOTH_CONNECT) == PackageManager.PERMISSION_GRANTED) {
                     // 1. Bond if needed
                     if (gatt.device.bondState == BluetoothDevice.BOND_NONE) {
                         gatt.device.createBond()
                         runOnUiThread { tvConnectedDevice.text = "Pairing with ${gatt.device.name ?: "Device"}..." }
                     }
                     
                     gatt.requestConnectionPriority(BluetoothGatt.CONNECTION_PRIORITY_HIGH)
                     
                     val deviceName = gatt.device.name ?: gatt.device.address
                     runOnUiThread { 
                         Toast.makeText(this@SensorDashboardActivity, "Connected", Toast.LENGTH_SHORT).show() 
                         tvConnectedDevice.text = "Connected to: $deviceName"
                         tvLiveStatus.text = "Live Signal Active"
                         tvLiveStatus.setTextColor(android.graphics.Color.parseColor("#0FA176"))
                     }
                    gatt.discoverServices()
                }
            } else if (newState == BluetoothProfile.STATE_DISCONNECTED) {
                 runOnUiThread { 
                     tvConnectedDevice.text = "Signal lost. Reconnecting..."
                     tvLiveStatus.text = "Searching..."
                     tvLiveStatus.setTextColor(android.graphics.Color.RED)
                 }
                 android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                     if (deviceAddress != null) {
                         connectToDevice(deviceAddress!!)
                     }
                 }, 1000)
            }
        }

        override fun onServicesDiscovered(gatt: BluetoothGatt, status: Int) {
            if (status == BluetoothGatt.GATT_SUCCESS) {
                subscribeToHeartRate(gatt)
            }
        }

        override fun onCharacteristicChanged(gatt: BluetoothGatt, characteristic: BluetoothGattCharacteristic) {
            if (characteristic.uuid == HEART_RATE_MEASUREMENT_CHAR_UUID) {
                val data = characteristic.value
                if (data != null && data.isNotEmpty()) {
                    val flag = data[0].toInt()
                    val format = if ((flag and 0x01) != 0) {
                        BluetoothGattCharacteristic.FORMAT_UINT16
                    } else {
                        BluetoothGattCharacteristic.FORMAT_UINT8
                    }
                    val heartRate = characteristic.getIntValue(format, 1)
                    
                    runOnUiThread {
                        tvHeartRateValue.text = heartRate.toString()
                        tvLiveStatus.text = "Data Rx: ${heartRate}bpm"
                    }
                }
            }
        }

        override fun onDescriptorWrite(gatt: BluetoothGatt?, descriptor: BluetoothGattDescriptor?, status: Int) {
            super.onDescriptorWrite(gatt, descriptor, status)
            if (status == BluetoothGatt.GATT_SUCCESS) {
                runOnUiThread {
                    Toast.makeText(this@SensorDashboardActivity, "Sync Active: Reading data...", Toast.LENGTH_SHORT).show()
                    tvLiveStatus.text = "Sensors Active. Waiting for data..."
                }
            } else {
                Log.e("Dashboard", "Descriptor write failed: $status")
            }
        }
    }

    private fun subscribeToHeartRate(gatt: BluetoothGatt) {
        val service = gatt.getService(HEART_RATE_SERVICE_UUID)
        if (service == null) {
            runOnUiThread {
                Toast.makeText(this, "Standard HR Service not found.", Toast.LENGTH_LONG).show()
                tvLiveStatus.text = "Device Incompatible (No HR Service)"
                tvLiveStatus.setTextColor(android.graphics.Color.RED)
            }
            return
        }

        val characteristic = service.getCharacteristic(HEART_RATE_MEASUREMENT_CHAR_UUID)
        if (characteristic != null) {
             val properties = characteristic.properties
             
             runOnUiThread { tvLiveStatus.text = "Service Found. Props: $properties" }

             if (ActivityCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED) return

             if ((properties and BluetoothGattCharacteristic.PROPERTY_NOTIFY) > 0) {
                 gatt.setCharacteristicNotification(characteristic, true)
                 val descriptor = characteristic.getDescriptor(CLIENT_CHARACTERISTIC_CONFIG_UUID)
                 if (descriptor != null) {
                     descriptor.value = BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE
                     gatt.writeDescriptor(descriptor)
                 }
             } else if ((properties and BluetoothGattCharacteristic.PROPERTY_INDICATE) > 0) {
                 // Try Indication if Notify not available
                 gatt.setCharacteristicNotification(characteristic, true)
                 val descriptor = characteristic.getDescriptor(CLIENT_CHARACTERISTIC_CONFIG_UUID)
                 if (descriptor != null) {
                     descriptor.value = BluetoothGattDescriptor.ENABLE_INDICATION_VALUE
                     gatt.writeDescriptor(descriptor)
                 }
             } else {
                 runOnUiThread { Toast.makeText(this, "Device doesn't support HR Sync", Toast.LENGTH_LONG).show() }
             }
        } else {
             runOnUiThread { Toast.makeText(this, "HR Characteristic not found", Toast.LENGTH_SHORT).show() }
        }
    }
    
    // Bond Receiver
    private val bondReceiver = object : android.content.BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action == BluetoothDevice.ACTION_BOND_STATE_CHANGED) {
                val state = intent.getIntExtra(BluetoothDevice.EXTRA_BOND_STATE, BluetoothDevice.ERROR)
                if (state == BluetoothDevice.BOND_BONDED) {
                    runOnUiThread { 
                        Toast.makeText(context, "Paired Successfully!", Toast.LENGTH_SHORT).show()
                        tvConnectedDevice.text = "Paired & Connected"
                    }
                    // Re-discover services after bonding to ensure access
                    bluetoothGatt?.discoverServices()
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        val filter = android.content.IntentFilter(BluetoothDevice.ACTION_BOND_STATE_CHANGED)
        registerReceiver(bondReceiver, filter)
    }

    override fun onStop() {
        super.onStop()
        try {
            unregisterReceiver(bondReceiver)
        } catch (e: Exception) { e.printStackTrace() }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_CONNECT) == PackageManager.PERMISSION_GRANTED) {
             bluetoothGatt?.close()
             bluetoothGatt = null
        }
    }
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 1001) {
            connectToGoogleFit() // Retry connection
        }
    }
}

