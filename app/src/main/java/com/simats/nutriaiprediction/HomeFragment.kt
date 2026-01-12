package com.simats.nutriaiprediction

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment

class HomeFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_home, container, false)
    }

    private var userId: String = ""

    override fun onResume() {
        super.onResume()
        fetchData()
        loadProfileImage()
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        try {
            val ctx = context ?: return
            val prefs = ctx.getSharedPreferences("UserPrefs", android.content.Context.MODE_PRIVATE)
            userId = prefs.getString("USER_ID", "") ?: ""
            
            view.findViewById<View>(R.id.cardAiInsights)?.setOnClickListener {
                 parentFragmentManager.beginTransaction()
                    .replace(R.id.fragment_container, AiInsightsFragment())
                    .addToBackStack(null)
                    .commit()
            }

            view.findViewById<View>(R.id.cardWaterTracker)?.setOnClickListener {
                 startActivity(android.content.Intent(ctx, WaterTrackerActivity::class.java))
            }

            view.findViewById<View>(R.id.btnHome)?.setOnClickListener {
                val intent = android.content.Intent(ctx, LoginMethodActivity::class.java)
                intent.flags = android.content.Intent.FLAG_ACTIVITY_NEW_TASK or android.content.Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
            }

            view.findViewById<View>(R.id.ivNotification)?.setOnClickListener {
                 // Navigate to NotificationsActivity
                 startActivity(android.content.Intent(ctx, NotificationsActivity::class.java))
            }

            view.findViewById<View>(R.id.btnAddMeal)?.setOnClickListener {
                startActivity(android.content.Intent(ctx, AddMealActivity::class.java))
            }
            
            fetchData()
            
            view.findViewById<View>(R.id.ivProfileImage)?.setOnClickListener {
                 // Navigate to Profile
                 val bottomNav = requireActivity().findViewById<com.google.android.material.bottomnavigation.BottomNavigationView>(R.id.bottom_navigation)
                 bottomNav?.selectedItemId = R.id.nav_profile
            }
        } catch (e: Exception) {
            android.util.Log.e("HomeFragment", "Error in onViewCreated", e)
        }
    }

    private fun fetchData() {
        if (userId.isEmpty()) return
        
        Thread {
            try {
                val result = ApiClient.getJson("/get_meals.php", mapOf("user_id" to userId))
                val meals = result.json?.optJSONArray("items")
                
                if (result.ok && meals != null) {
                    var totalCals = 0
                    var totalPro = 0.0
                    var totalCarbs = 0.0
                    var totalFat = 0.0
                    
                    for (i in 0 until meals.length()) {
                        val obj = meals.optJSONObject(i) ?: continue
                        val isEaten = obj.optInt("is_eaten", 0) == 1
                        
                        if (isEaten) {
                            totalCals += obj.optInt("calories")
                            totalPro += obj.optDouble("protein")
                            totalCarbs += obj.optDouble("carbs")
                            totalFat += obj.optDouble("fat")
                        }
                    }
                    
                    activity?.runOnUiThread {
                        updateUI(totalCals, totalPro, totalCarbs, totalFat)
                    }
                }
            } catch (e: Exception) {
                android.util.Log.e("HomeFragment", "Error fetching data", e)
            }
        }.start()
    }

    private fun updateUI(cals: Int, pro: Double, carbs: Double, fat: Double) {
        val view = view ?: return
        val ctx = context ?: return // Use safe context
        
        try {
            // Read User Preferences
            val prefs = ctx.getSharedPreferences("UserPrefs", android.content.Context.MODE_PRIVATE)
            val goalCals = prefs.getInt("TARGET_CALS", 2000)
            val goalPro = prefs.getInt("TARGET_PRO", 150).toDouble()
            val goalCarbs = prefs.getInt("TARGET_CARBS", 250).toDouble()
            val goalFat = prefs.getInt("TARGET_FAT", 70).toDouble()
            
            // Calories
            view.findViewById<android.widget.ProgressBar>(R.id.pbCalories)?.apply {
                max = goalCals
                progress = cals.coerceAtMost(goalCals)
            }
            view.findViewById<android.widget.TextView>(R.id.tvCaloriesVal)?.text = "$cals"
            view.findViewById<android.widget.TextView>(R.id.tvCaloriesGoal)?.text = "Goal: $goalCals kcal"
            
            // Protein
            val proPct = ((pro / goalPro) * 100).toInt()
            view.findViewById<android.widget.ProgressBar>(R.id.pbProtein)?.progress = proPct.coerceAtMost(100)
            view.findViewById<android.widget.TextView>(R.id.tvProteinPct)?.text = "$proPct%"
            view.findViewById<android.widget.TextView>(R.id.tvProteinVal)?.text = "${pro.toInt()}/${goalPro.toInt()}g"
            
            // Carbs
            val carbsPct = ((carbs / goalCarbs) * 100).toInt()
            view.findViewById<android.widget.ProgressBar>(R.id.pbCarbs)?.progress = carbsPct.coerceAtMost(100)
            view.findViewById<android.widget.TextView>(R.id.tvCarbsPct)?.text = "$carbsPct%"
            view.findViewById<android.widget.TextView>(R.id.tvCarbsVal)?.text = "${carbs.toInt()}/${goalCarbs.toInt()}g"
            
            // Fats
            val fatPct = ((fat / goalFat) * 100).toInt()
            view.findViewById<android.widget.ProgressBar>(R.id.pbFats)?.progress = fatPct.coerceAtMost(100)
            view.findViewById<android.widget.TextView>(R.id.tvFatsPct)?.text = "$fatPct%"
            view.findViewById<android.widget.TextView>(R.id.tvFatsVal)?.text = "${fat.toInt()}/${goalFat.toInt()}g"
        } catch (e: Exception) {
             android.util.Log.e("HomeFragment", "Error updating UI", e)
        }
    }

    private fun loadProfileImage() {
        try {
            val ctx = context ?: return
            val userPrefs = ctx.getSharedPreferences("UserPrefs", android.content.Context.MODE_PRIVATE)
            val path = userPrefs.getString("PROFILE_IMG_PATH", null)
            val iv = view?.findViewById<android.widget.ImageView>(R.id.ivProfileImage) ?: return
            
            android.util.Log.d("HomeFragment", "Loading Profile Image. Path: $path")
            
            if (path != null) {
                val file = java.io.File(path)
                if (file.exists()) {
                    android.util.Log.d("HomeFragment", "File exists. Setting URI.")
                    iv.setImageURI(null) // Clear previous reference to force reload
                    iv.setImageURI(android.net.Uri.fromFile(file))
                } else {
                    android.util.Log.e("HomeFragment", "File path exists in opts but file NOT found: $path")
                    iv.setImageResource(R.drawable.ic_element_placeholder)
                }
            } else {
                 android.util.Log.d("HomeFragment", "No data path. Using placeholder.")
                 iv.setImageResource(R.drawable.ic_element_placeholder)
            }
        } catch (e: Exception) {
            android.util.Log.e("HomeFragment", "Error loading profile image", e)
            e.printStackTrace()
        }
    }
}
