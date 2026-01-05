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
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        val prefs = requireContext().getSharedPreferences("UserPrefs", android.content.Context.MODE_PRIVATE)
        userId = prefs.getString("USER_ID", "") ?: ""
        
        view.findViewById<View>(R.id.cardAiInsights).setOnClickListener {
             parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, AiInsightsFragment())
                .addToBackStack(null)
                .commit()
        }

        view.findViewById<View>(R.id.cardAiAlert).setOnClickListener {
             parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, HealthAlertFragment())
                .addToBackStack(null)
                .commit()
        }

        view.findViewById<View>(R.id.btnHome).setOnClickListener {
            val intent = android.content.Intent(requireContext(), LoginMethodActivity::class.java)
            intent.flags = android.content.Intent.FLAG_ACTIVITY_NEW_TASK or android.content.Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }

        view.findViewById<View>(R.id.ivNotification).setOnClickListener {
             // Navigate to NotificationsActivity
             startActivity(android.content.Intent(requireContext(), NotificationsActivity::class.java))
        }

        view.findViewById<View>(R.id.btnAddMeal).setOnClickListener {
            startActivity(android.content.Intent(requireContext(), AddMealActivity::class.java))
        }
        
        fetchData()
    }

    private fun fetchData() {
        if (userId.isEmpty()) return
        
        Thread {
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
        }.start()
    }

    private fun updateUI(cals: Int, pro: Double, carbs: Double, fat: Double) {
        val view = view ?: return
        
        // Goals (Hardcoded for now, ideally from user profile)
        val goalCals = 2000
        val goalPro = 150.0
        val goalCarbs = 250.0
        val goalFat = 70.0
        
        // Calories
        val pbCalories = view.findViewById<android.widget.ProgressBar>(R.id.pbCalories)
        val tvCaloriesVal = view.findViewById<android.widget.TextView>(R.id.tvCaloriesVal)
        val tvCaloriesGoal = view.findViewById<android.widget.TextView>(R.id.tvCaloriesGoal)
        
        pbCalories.max = goalCals
        pbCalories.progress = cals.coerceAtMost(goalCals)
        tvCaloriesVal.text = "$cals"
        tvCaloriesGoal.text = "Goal: $goalCals kcal"
        
        // Protein
        val pbPro = view.findViewById<android.widget.ProgressBar>(R.id.pbProtein)
        val tvProPct = view.findViewById<android.widget.TextView>(R.id.tvProteinPct)
        val tvProVal = view.findViewById<android.widget.TextView>(R.id.tvProteinVal)
        
        val proPct = ((pro / goalPro) * 100).toInt()
        pbPro.progress = proPct.coerceAtMost(100)
        tvProPct.text = "$proPct%"
        tvProVal.text = "${pro.toInt()}/${goalPro.toInt()}g"
        
        // Carbs
        val pbCarbs = view.findViewById<android.widget.ProgressBar>(R.id.pbCarbs)
        val tvCarbsPct = view.findViewById<android.widget.TextView>(R.id.tvCarbsPct)
        val tvCarbsVal = view.findViewById<android.widget.TextView>(R.id.tvCarbsVal)
        
        val carbsPct = ((carbs / goalCarbs) * 100).toInt()
        pbCarbs.progress = carbsPct.coerceAtMost(100)
        tvCarbsPct.text = "$carbsPct%"
        tvCarbsVal.text = "${carbs.toInt()}/${goalCarbs.toInt()}g"
        
        // Fats
        val pbFat = view.findViewById<android.widget.ProgressBar>(R.id.pbFats)
        val tvFatPct = view.findViewById<android.widget.TextView>(R.id.tvFatsPct)
        val tvFatVal = view.findViewById<android.widget.TextView>(R.id.tvFatsVal)
        
        val fatPct = ((fat / goalFat) * 100).toInt()
        pbFat.progress = fatPct.coerceAtMost(100)
        tvFatPct.text = "$fatPct%"
        tvFatVal.text = "${fat.toInt()}/${goalFat.toInt()}g"
    }
}
