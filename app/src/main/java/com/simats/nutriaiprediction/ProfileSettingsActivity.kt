package com.simats.nutriaiprediction

import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class ProfileSettingsActivity : AppCompatActivity() {

    private lateinit var etFullName: android.widget.EditText
    private lateinit var etEmail: android.widget.EditText
    private lateinit var etAge: android.widget.EditText
    private lateinit var etHeight: android.widget.EditText
    private lateinit var etWeight: android.widget.EditText
    private lateinit var etDiet: android.widget.EditText
    private lateinit var ivProfile: ImageView
    
    // Photo Picker & Cropper
    private val getContent = registerForActivityResult(androidx.activity.result.contract.ActivityResultContracts.GetContent()) { uri: android.net.Uri? ->
        uri?.let {
            startCrop(it)
        }
    }
    
    // uCrop Result Handler
    // Since uCrop uses startActivityForResult, we need to register a handler for it or use uCrop.of().start(this) which defaults to REQUEST_CROP
    // But Activity Result API is better. Since uCrop doesn't natively support ActivityResultContract cleanly without wrapper, 
    // we'll override onActivityResult to handle uCrop result.
    
    private fun startCrop(uri: android.net.Uri) {
        try {
            val destinationFileName = "profile_pic_${System.currentTimeMillis()}.jpg"
            val destinationFile = java.io.File(filesDir, destinationFileName)
             // Use standard uCrop options
             val options = com.yalantis.ucrop.UCrop.Options()
             options.setCircleDimmedLayer(true)
             options.setShowCropFrame(false)
             options.setShowCropGrid(false)
             options.setCompressionFormat(android.graphics.Bitmap.CompressFormat.JPEG)
             options.setCompressionQuality(90)
             
             com.yalantis.ucrop.UCrop.of(uri, android.net.Uri.fromFile(destinationFile))
                 .withAspectRatio(1f, 1f)
                 .withMaxResultSize(500, 500)
                 .withOptions(options)
                 .start(this)
        } catch (e: Exception) {
            android.util.Log.e("ProfileSettings", "Error starting crop", e)
            Toast.makeText(this, "Error starting image cropper", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: android.content.Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode == RESULT_OK && requestCode == com.yalantis.ucrop.UCrop.REQUEST_CROP) {
            val resultUri = com.yalantis.ucrop.UCrop.getOutput(data!!)
            resultUri?.let {
                val path = it.path
                android.util.Log.d("ProfileSettings", "Cropped image saved to: $path")
                
                // Display
                ivProfile.post { // Ensure UI thread update
                    ivProfile.setImageURI(null) // Clear first
                    ivProfile.setImageURI(it)
                    ivProfile.imageTintList = null 
                }
                
                // Save path
                val prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE)
                val oldPath = prefs.getString("PROFILE_IMG_PATH", null)
                
                // Cleanup old file if different
                if (oldPath != null && oldPath != path) {
                    val oldFile = java.io.File(oldPath)
                    if (oldFile.exists()) {
                        oldFile.delete()
                    }
                }
                
                prefs.edit().putString("PROFILE_IMG_PATH", path).apply()
                android.util.Log.d("ProfileSettings", "Path saved to Prefs")

                // Verify file existence
                if (path != null && java.io.File(path).exists()) {
                     android.util.Log.d("ProfileSettings", "File actually exists at $path")
                } else {
                     android.util.Log.e("ProfileSettings", "File DOES NOT exist at $path")
                }
                
                findViewById<View>(R.id.tvRemovePhoto)?.visibility = View.VISIBLE
            }
        } else if (resultCode == com.yalantis.ucrop.UCrop.RESULT_ERROR) {
            val cropError = com.yalantis.ucrop.UCrop.getError(data!!)
            android.util.Log.e("ProfileSettings", "Crop error: ${cropError?.message}")
            Toast.makeText(this, "Crop error: ${cropError?.message}", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile_settings)

        val ivBack = findViewById<ImageView>(R.id.ivBack)
        val layHeader = findViewById<View>(R.id.layHeader)
        val btnSaveChanges = findViewById<View>(R.id.btnSaveChanges)
        val flCameraBadge = findViewById<View>(R.id.flCameraBadge) 
        val tvRemovePhoto = findViewById<View>(R.id.tvRemovePhoto)

        etFullName = findViewById(R.id.etFullName)
        etEmail = findViewById(R.id.etEmail)
        etAge = findViewById(R.id.etAge)
        etHeight = findViewById(R.id.etHeight)
        etWeight = findViewById(R.id.etWeight)
        etDiet = findViewById(R.id.etDiet)
        
        ivProfile = findViewById(R.id.ivProfileImage) 

        // Load Data
        val prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE)
        etFullName.setText(prefs.getString("USER_NAME", ""))
        etEmail.setText(prefs.getString("USER_EMAIL", ""))
        
        val age = prefs.getInt("USER_AGE", 0)
        etAge.setText(if (age > 0) age.toString() else "")
        
        val height = prefs.getFloat("USER_HEIGHT", 0f)
        etHeight.setText(if (height > 0) height.toString() else "")
        
        val weight = prefs.getFloat("USER_WEIGHT", 0f)
        etWeight.setText(if (weight > 0) weight.toString() else "")

        etDiet.setText(prefs.getString("USER_DIET", ""))
        
        // Load Image
        val imgPath = prefs.getString("PROFILE_IMG_PATH", null)
        if (imgPath != null) {
            val file = java.io.File(imgPath)
            if (file.exists()) {
                ivProfile.setImageURI(android.net.Uri.fromFile(file))
                ivProfile.imageTintList = null // Clear tint for real photo
                tvRemovePhoto.visibility = View.VISIBLE
            }
        }

        // Setup Interaction (Dialogs)
        setupPickers()

        val backListener = View.OnClickListener { finish() }
        ivBack.setOnClickListener(backListener)
        layHeader.setOnClickListener(backListener)
        
        // Photo Interactions
        // 1. Badge -> Edit
        flCameraBadge.setOnClickListener {
             try {
                android.util.Log.d("ProfileSettings", "Badge Clicked")
                getContent.launch("image/*")
             } catch (e: Exception) {
                android.util.Log.e("ProfileSettings", "Error launching picker", e)
             }
        }
        
        // 2. Image -> View Full
        ivProfile.setOnClickListener {
             try {
                 android.util.Log.d("ProfileSettings", "Profile Image Clicked")
                 val currentPath = prefs.getString("PROFILE_IMG_PATH", null)
                 if (currentPath != null && java.io.File(currentPath).exists()) {
                     showFullImage(android.net.Uri.fromFile(java.io.File(currentPath)))
                 } else {
                     // If no image, maybe trigger picker too?
                     getContent.launch("image/*")
                 }
             } catch (e: Exception) {
                 android.util.Log.e("ProfileSettings", "Error handling profile click", e)
             }
        }
        
        // 3. Remove Option
        tvRemovePhoto.setOnClickListener {
            androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Remove Profile Photo")
                .setMessage("Are you sure you want to remove your profile photo?")
                .setPositiveButton("Remove") { _, _ ->
                    // Clear Image
                    ivProfile.setImageResource(R.drawable.ic_person)
                    ivProfile.setColorFilter(android.graphics.Color.parseColor("#0FA176")) // Restore tint
                    
                    // Clear Prefs
                    prefs.edit().remove("PROFILE_IMG_PATH").apply()
                    tvRemovePhoto.visibility = View.GONE
                    Toast.makeText(this, "Photo Removed", Toast.LENGTH_SHORT).show()
                }
                .setNegativeButton("Cancel", null)
                .show()
        }
        
        // 4. Food History
        findViewById<View>(R.id.btnFoodHistory)?.setOnClickListener {
            startActivity(android.content.Intent(this, FoodHistoryActivity::class.java))
        }



        btnSaveChanges.setOnClickListener {
            // Save Changes
            val newName = etFullName.text.toString()
            val newEmail = etEmail.text.toString()
            val newAge = etAge.text.toString().toIntOrNull() ?: 0
            val newHeight = etHeight.text.toString().toFloatOrNull() ?: 0f
            val newWeight = etWeight.text.toString().toFloatOrNull() ?: 0f
            val newDiet = etDiet.text.toString()

            with(prefs.edit()) {
                putString("USER_NAME", newName)
                putString("USER_EMAIL", newEmail)
                putInt("USER_AGE", newAge)
                putFloat("USER_HEIGHT", newHeight)
                putFloat("USER_WEIGHT", newWeight)
                putString("USER_DIET", newDiet)
                apply()
            }
            
            // Sync with Backend
            val userId = prefs.getString("USER_ID", "")
            if (!userId.isNullOrEmpty()) {
                Thread {
                    val params = mapOf(
                        "user_id" to userId,
                        "name" to newName,
                        "age" to newAge.toString(),
                        "weight" to newWeight.toString(),
                        "height" to newHeight.toString(),
                        // Map Display Value to Backend Enum
                        "diet_preference" to when (newDiet) {
                            "Vegetarian" -> "veg"
                            "Non-Vegetarian" -> "non-veg"
                            "Vegan" -> "vegan"
                            "Keto" -> "keto"
                            else -> "veg" // Default safe fallback
                        }
                    )
                    
                    val result = ApiClient.postForm("update_profile.php", params)
                    runOnUiThread {
                        if (result.ok) {
                            Toast.makeText(this, "Profile Updated & Synced!", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(this, "Saved locally. Sync failed: ${result.errorMessage}", Toast.LENGTH_SHORT).show()
                        }
                    }
                }.start()
            } else {
                Toast.makeText(this, "Profile Saved (Local Only)", Toast.LENGTH_SHORT).show()
            }

            finish()
        }
    }
    
    private fun showFullImage(uri: android.net.Uri) {
         val dialog = android.app.Dialog(this, android.R.style.Theme_Black_NoTitleBar_Fullscreen)
         
         val imageView = ImageView(this)
         imageView.setImageURI(uri) 
         imageView.layoutParams = android.view.ViewGroup.LayoutParams(
             android.view.ViewGroup.LayoutParams.MATCH_PARENT, 
             android.view.ViewGroup.LayoutParams.MATCH_PARENT
         )
         imageView.scaleType = ImageView.ScaleType.FIT_CENTER
         imageView.setBackgroundColor(android.graphics.Color.BLACK)
         
         dialog.setContentView(imageView)
         dialog.show()
         
         imageView.setOnClickListener { dialog.dismiss() }
    }
    
    private fun setupPickers() {
        // Diet Picker
        etDiet.isFocusable = false
        etDiet.isClickable = true
        etDiet.setOnClickListener {
            val diets = arrayOf("Vegetarian", "Non-Vegetarian", "Vegan", "Keto", "Paleo", "Mediterranean")
            androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Select Diet Preference")
                .setItems(diets) { _, which ->
                    etDiet.setText(diets[which])
                }
                .show()
        }

        // Age Picker
        etAge.isFocusable = false
        etAge.isClickable = true
        etAge.setOnClickListener {
            showNumberPicker("Select Age", 18, 100, etAge.text.toString().toIntOrNull() ?: 25) { valVal ->
                etAge.setText(valVal.toString())
            }
        }
        
        // Height Picker
        etHeight.isFocusable = false
        etHeight.isClickable = true
        etHeight.setOnClickListener {
             showNumberPicker("Select Height (cm)", 100, 250, etHeight.text.toString().toIntOrNull() ?: 170) { valVal ->
                etHeight.setText(valVal.toString())
            }
        }

        // Weight Picker
        etWeight.isFocusable = false
        etWeight.isClickable = true
        etWeight.setOnClickListener {
             showNumberPicker("Select Weight (kg)", 30, 200, etWeight.text.toString().toIntOrNull() ?: 70) { valVal ->
                etWeight.setText(valVal.toString())
            }
        }
    }

    private fun showNumberPicker(title: String, min: Int, max: Int, current: Int, onValueSelected: (Int) -> Unit) {
        // Programmatic View Creation 
        // Let's use basic View setup for now to avoid creating new XML if possible, or just standard DatePickerDialog style but for numbers? No standard NumberPickerDialog exists directly.
        // We'll build a custom view on the fly.
        
        val numberPicker = android.widget.NumberPicker(this)
        numberPicker.minValue = min
        numberPicker.maxValue = max
        numberPicker.value = current
        numberPicker.wrapSelectorWheel = false
        
        // Wrap in a FrameLayout for margins
        val layout = android.widget.FrameLayout(this)
        layout.addView(numberPicker, android.widget.FrameLayout.LayoutParams(
            android.widget.FrameLayout.LayoutParams.WRAP_CONTENT,
            android.widget.FrameLayout.LayoutParams.WRAP_CONTENT,
            android.view.Gravity.CENTER
        ))

        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle(title)
            .setView(layout)
            .setPositiveButton("OK") { _, _ ->
                onValueSelected(numberPicker.value)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}
