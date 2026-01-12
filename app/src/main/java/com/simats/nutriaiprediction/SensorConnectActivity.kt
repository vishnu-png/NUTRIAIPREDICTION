package com.simats.nutriaiprediction

import android.Manifest
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.bluetooth.le.BluetoothLeScanner
import android.bluetooth.le.ScanCallback
import android.bluetooth.le.ScanResult
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton
import androidx.core.app.ActivityCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView


class SensorConnectActivity : AppCompatActivity() {

    private lateinit var bluetoothAdapter: BluetoothAdapter
    private var bluetoothLeScanner: BluetoothLeScanner? = null
    private var scanning = false
    private val handler = Handler(Looper.getMainLooper())
    private val SCAN_PERIOD: Long = 10000

    private lateinit var rvDevices: RecyclerView
    private lateinit var deviceAdapter: DeviceAdapter
    private val devicesList = mutableListOf<ScannedDevice>()

    data class ScannedDevice(val device: BluetoothDevice, val displayName: String, val address: String)

    private lateinit var progressBarScanning: ProgressBar
    private lateinit var tvStatus: TextView
    private lateinit var btnScan: AppCompatButton

    // Google Fit
    private val fitnessOptions = com.google.android.gms.fitness.FitnessOptions.builder()
        .addDataType(com.google.android.gms.fitness.data.DataType.TYPE_STEP_COUNT_DELTA, com.google.android.gms.fitness.FitnessOptions.ACCESS_READ)
        .addDataType(com.google.android.gms.fitness.data.DataType.AGGREGATE_STEP_COUNT_DELTA, com.google.android.gms.fitness.FitnessOptions.ACCESS_READ)
        .addDataType(com.google.android.gms.fitness.data.DataType.TYPE_CALORIES_EXPENDED, com.google.android.gms.fitness.FitnessOptions.ACCESS_READ)
         .addDataType(com.google.android.gms.fitness.data.DataType.AGGREGATE_CALORIES_EXPENDED, com.google.android.gms.fitness.FitnessOptions.ACCESS_READ)
         .addDataType(com.google.android.gms.fitness.data.DataType.TYPE_HEART_RATE_BPM, com.google.android.gms.fitness.FitnessOptions.ACCESS_READ)
         .addDataType(com.google.android.gms.fitness.data.DataType.TYPE_HEART_POINTS, com.google.android.gms.fitness.FitnessOptions.ACCESS_READ)
         .addDataType(com.google.android.gms.fitness.data.DataType.AGGREGATE_HEART_POINTS, com.google.android.gms.fitness.FitnessOptions.ACCESS_READ)
         .addDataType(com.google.android.gms.fitness.data.DataType.TYPE_DISTANCE_DELTA, com.google.android.gms.fitness.FitnessOptions.ACCESS_READ)
         .addDataType(com.google.android.gms.fitness.data.DataType.AGGREGATE_DISTANCE_DELTA, com.google.android.gms.fitness.FitnessOptions.ACCESS_READ)
         .addDataType(com.google.android.gms.fitness.data.DataType.TYPE_MOVE_MINUTES, com.google.android.gms.fitness.FitnessOptions.ACCESS_READ)
         .addDataType(com.google.android.gms.fitness.data.DataType.AGGREGATE_MOVE_MINUTES, com.google.android.gms.fitness.FitnessOptions.ACCESS_READ)
        .build()

    private val googleFitLauncher = registerForActivityResult(androidx.activity.result.contract.ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == android.app.Activity.RESULT_OK) {
             accessGoogleFit()
        } else {
             Toast.makeText(this, "Google Fit permission denied", Toast.LENGTH_SHORT).show()
        }
    }

    private val requestBluetoothPermissions = registerForActivityResult(androidx.activity.result.contract.ActivityResultContracts.RequestMultiplePermissions()) { permissions ->
        val allGranted = permissions.entries.all { it.value }
        if (allGranted) {
            startScan()
        } else {
            Toast.makeText(this, "Bluetooth permissions are required to scan", Toast.LENGTH_LONG).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_sensor_connect)

        initializeViews()
        setupRecyclerView()
        setupBluetooth()

        btnScan.setOnClickListener {
            if (!scanning) {
                startScan()
            } else {
                stopScan()
            }
        }
        
        findViewById<androidx.cardview.widget.CardView>(R.id.cardGoogleFit).setOnClickListener {
            connectGoogleFit()
        }

        findViewById<LinearLayout>(R.id.layBack).setOnClickListener {
            finish()
        }
    }

    private fun connectGoogleFit() {
        val account = com.google.android.gms.auth.api.signin.GoogleSignIn.getAccountForExtension(this, fitnessOptions)
        if (!com.google.android.gms.auth.api.signin.GoogleSignIn.hasPermissions(account, fitnessOptions)) {
            com.google.android.gms.auth.api.signin.GoogleSignIn.requestPermissions(
                this,
                1001, // internal request code if needed
                account,
                fitnessOptions
            )
        } else {
            accessGoogleFit()
        }
    }
    
    // Handle requestPermissions result manually if needed, but often ActivityResultCallback is cleaner 
    // However, GoogleSignIn.requestPermissions uses startActivityForResult with an integer code.
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 1001) {
            val task = com.google.android.gms.auth.api.signin.GoogleSignIn.getSignedInAccountFromIntent(data)
            try {
                val account = task.getResult(com.google.android.gms.common.api.ApiException::class.java)
                accessGoogleFit()
            } catch (e: com.google.android.gms.common.api.ApiException) {
                Log.e("SensorConnect", "Google Sign-In failed code=${e.statusCode}", e)
                // Common codes: 10 = DEVELOPER_ERROR (SHA-1 mismatch), 12501 = CANCELLED
                val errorMessage = when(e.statusCode) {
                    10 -> "Configuration Error (10): Check SHA-1 in Cloud Console"
                    12501 -> "Sign-In Cancelled"
                    else -> "Google Fit failed: ${e.statusCode}"
                }
                Toast.makeText(this, errorMessage, Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun accessGoogleFit() {
        Toast.makeText(this, "Connected to Google Fit", Toast.LENGTH_SHORT).show()
        val intent = Intent(this, SensorDashboardActivity::class.java)
        intent.putExtra("USE_GOOGLE_FIT", true)
        startActivity(intent)
    }

    // ... Rest of Scanning Logic ...


    private fun initializeViews() {
        rvDevices = findViewById(R.id.rvDevices)
        progressBarScanning = findViewById(R.id.progressBarScanning)
        tvStatus = findViewById(R.id.tvStatus)
        btnScan = findViewById(R.id.btnScan)
    }

    private fun setupRecyclerView() {
        deviceAdapter = DeviceAdapter(devicesList) { scannedDevice ->
            connectToDevice(scannedDevice.device)
        }
        rvDevices.layoutManager = LinearLayoutManager(this)
        rvDevices.adapter = deviceAdapter
    }

    private fun setupBluetooth() {
        val bluetoothManager = getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager
        bluetoothAdapter = bluetoothManager.adapter
        bluetoothLeScanner = bluetoothAdapter.bluetoothLeScanner
    }

    private fun startScan() {
        if (!hasPermissions()) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                requestBluetoothPermissions.launch(arrayOf(
                    Manifest.permission.BLUETOOTH_SCAN,
                    Manifest.permission.BLUETOOTH_CONNECT,
                    Manifest.permission.ACCESS_FINE_LOCATION
                ))
            } else {
                requestBluetoothPermissions.launch(arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION
                ))
            }
            return
        }

        if (!bluetoothAdapter.isEnabled) {
             Toast.makeText(this, "Please enable Bluetooth", Toast.LENGTH_LONG).show()
             return
        }
        
        // Ensure Location is Enabled (Required for BLE often)
        val locationManager = getSystemService(Context.LOCATION_SERVICE) as android.location.LocationManager
        val isGpsEnabled = locationManager.isProviderEnabled(android.location.LocationManager.GPS_PROVIDER)
        val isNetworkEnabled = locationManager.isProviderEnabled(android.location.LocationManager.NETWORK_PROVIDER)
        
        if (!isGpsEnabled && !isNetworkEnabled) {
            androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Location Required")
                .setMessage("Location services must be enabled to scan for Bluetooth Low Energy devices.")
                .setPositiveButton("Enable") { _, _ -> 
                    startActivity(Intent(android.provider.Settings.ACTION_LOCATION_SOURCE_SETTINGS))
                }
                .setNegativeButton("Cancel", null)
                .show()
            return

        }

        // Re-init scanner in case BT was just enabled
        if (bluetoothLeScanner == null) {
            bluetoothLeScanner = bluetoothAdapter.bluetoothLeScanner
        }
        
        if (bluetoothLeScanner == null) {
             Toast.makeText(this, "Unable to access Bluetooth Scanner. Try restarting Bluetooth.", Toast.LENGTH_LONG).show()
             return
        }

        devicesList.clear()
        deviceAdapter.notifyDataSetChanged()

        scanning = true
        progressBarScanning.visibility = View.VISIBLE
        tvStatus.text = "Scanning..."
        btnScan.text = "Stop Scan"

        try {
            val settings = android.bluetooth.le.ScanSettings.Builder()
                .setScanMode(android.bluetooth.le.ScanSettings.SCAN_MODE_LOW_LATENCY)
                .build()
            bluetoothLeScanner?.startScan(null, settings, leScanCallback)
            Toast.makeText(this, "Scan started...", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
             Toast.makeText(this, "Scan failed to start: ${e.message}", Toast.LENGTH_LONG).show()
             stopScan()
        }

        handler.postDelayed({
            if (scanning) stopScan()
        }, SCAN_PERIOD)
    }

    private fun stopScan() {
        scanning = false
        progressBarScanning.visibility = View.GONE
        tvStatus.text = "Tap Scan to find devices"
        btnScan.text = "Scan for Devices"
        try {
            if (hasPermissions()) {
                bluetoothLeScanner?.stopScan(leScanCallback)
            }
        } catch (e: Exception) {
            Log.e("SensorConnect", "Error stopping scan: ${e.message}")
        }
    }

    private val leScanCallback: ScanCallback = object : ScanCallback() {
        override fun onScanResult(callbackType: Int, result: ScanResult) {
            val device = result.device
            val scanRecord = result.scanRecord
            val recordName = scanRecord?.deviceName
            val deviceName = device.name
            
            // Prioritize name sources: Device Name -> Scan Record Name -> "Unknown Device"
            val finalName = if (!deviceName.isNullOrEmpty()) {
                deviceName
            } else if (!recordName.isNullOrEmpty()) {
                recordName
            } else {
                "Unknown Device"
            }

            // Check if we already have this device
            val existingDeviceIndex = devicesList.indexOfFirst { it.address == device.address }
            
            if (existingDeviceIndex == -1) {
                // New device
                val scannedDevice = ScannedDevice(device, finalName, device.address)
                devicesList.add(scannedDevice)
                deviceAdapter.notifyItemInserted(devicesList.size - 1)
            } else {
                // Check if name needs updating (e.g. was Unknown, now we have a name)
                val existing = devicesList[existingDeviceIndex]
                if (existing.displayName == "Unknown Device" && finalName != "Unknown Device") {
                    devicesList[existingDeviceIndex] = existing.copy(displayName = finalName)
                    deviceAdapter.notifyItemChanged(existingDeviceIndex)
                }
            }
        }

        override fun onScanFailed(errorCode: Int) {
            super.onScanFailed(errorCode)
            runOnUiThread {
                Toast.makeText(this@SensorConnectActivity, "Scan failed with error: $errorCode", Toast.LENGTH_LONG).show()
                stopScan()
            }
        }
    }

    private fun connectToDevice(device: BluetoothDevice) {
        stopScan()
        // Pass device address to Dashboard
        val intent = Intent(this, SensorDashboardActivity::class.java)
        intent.putExtra("DEVICE_ADDRESS", device.address)
        startActivity(intent)
    }

    private fun hasPermissions(): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (ActivityCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_SCAN) != PackageManager.PERMISSION_GRANTED) {
                 Toast.makeText(this, "Missing: BLUETOOTH_SCAN", Toast.LENGTH_SHORT).show()
                 return false
            }
            if (ActivityCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED) {
                 Toast.makeText(this, "Missing: BLUETOOTH_CONNECT", Toast.LENGTH_SHORT).show()
                 return false
            }
             if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                 Toast.makeText(this, "Missing: ACCESS_FINE_LOCATION", Toast.LENGTH_SHORT).show()
                 return false
            }
        } else {
             if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                 Toast.makeText(this, "Missing: ACCESS_FINE_LOCATION", Toast.LENGTH_SHORT).show()
                 return false
            }
        }
        return true
    }

    // Inner Adapter Class
    inner class DeviceAdapter(
        private val devices: List<ScannedDevice>,
        private val onClick: (ScannedDevice) -> Unit
    ) : RecyclerView.Adapter<DeviceAdapter.ViewHolder>() {

        inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val tvName: TextView = view.findViewById(R.id.tvDeviceName)
            val tvAddress: TextView = view.findViewById(R.id.tvDeviceAddress)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_bluetooth_device, parent, false)
            return ViewHolder(view)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val scannedDevice = devices[position]
             
            holder.tvName.text = scannedDevice.displayName
            holder.tvAddress.text = scannedDevice.address
            
            holder.itemView.setOnClickListener { onClick(scannedDevice) }
        }

        override fun getItemCount() = devices.size
    }
}
