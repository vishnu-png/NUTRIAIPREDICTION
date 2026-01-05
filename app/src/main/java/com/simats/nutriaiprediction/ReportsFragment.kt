package com.simats.nutriaiprediction

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment

class ReportsFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_reports, container, false)
        fetchReport(view)
        return view
    }

    private fun fetchReport(view: View) {
        val prefs = requireContext().getSharedPreferences("UserPrefs", android.content.Context.MODE_PRIVATE)
        val userId = prefs.getString("USER_ID", "") ?: return

        Thread {
            // Standard targets (hardcoded for now as default)
            val tCal = 2000
            val tPro = 150
            val tCarb = 250
            val tFat = 70

            // Fetch Meals
            val result = ApiClient.getJson("/get_meals.php", mapOf("user_id" to userId))
            val items = result.json?.optJSONArray("items")
            
            var cals = 0
            var pro = 0.0
            var carb = 0.0
            var fat = 0.0
            
            if (items != null) {
                for (i in 0 until items.length()) {
                    val item = items.optJSONObject(i)
                    if (item.optInt("is_eaten") == 1) {
                         cals += item.optInt("calories")
                         pro += item.optDouble("protein")
                         carb += item.optDouble("carbs")
                         fat += item.optDouble("fat")
                    }
                }
            }

            activity?.runOnUiThread {
                // Update Progress
                val pbCal = view.findViewById<android.widget.ProgressBar>(R.id.pbCalories)
                if (pbCal != null) {
                    pbCal.max = tCal
                    pbCal.progress = cals
                    view.findViewById<android.widget.TextView>(R.id.tvCalorieStatus).text = "$cals / $tCal kcal"
                }

                val pbPro = view.findViewById<android.widget.ProgressBar>(R.id.pbProtein)
                if (pbPro != null){
                    pbPro.max = tPro
                    pbPro.progress = pro.toInt()
                    view.findViewById<android.widget.TextView>(R.id.tvProteinStatus).text = "${pro.toInt()} / ${tPro}g"
                }

                val pbCarb = view.findViewById<android.widget.ProgressBar>(R.id.pbCarbs)
                if (pbCarb != null){
                    pbCarb.max = tCarb
                    pbCarb.progress = carb.toInt()
                    view.findViewById<android.widget.TextView>(R.id.tvCarbsStatus).text = "${carb.toInt()} / ${tCarb}g"
                }

                val pbFat = view.findViewById<android.widget.ProgressBar>(R.id.pbFat)
                if (pbFat != null){
                    pbFat.max = tFat
                    pbFat.progress = fat.toInt()
                    view.findViewById<android.widget.TextView>(R.id.tvFatStatus).text = "${fat.toInt()} / ${tFat}g"
                }

                // Generate Summary
                val summary = StringBuilder()
                if (cals < tCal * 0.5) {
                    summary.append("You've consumed less than 50% of your daily calorie goal. Don't skip meals! 🍎")
                } else if (cals > tCal) {
                     summary.append("You've exceeded your daily calorie goal. Try a lighter dinner next time! 🏃‍♂️")
                } else {
                     summary.append("You are on track with your calories! Great job maintaining balance. ✅")
                }
                
                if (pro < tPro * 0.8) {
                    summary.append("\n\nTry to include more protein-rich foods like dal, paneer, or eggs to hit your muscle goals. 💪")
                }

                val tvSummary = view.findViewById<android.widget.TextView>(R.id.tvSummary)
                tvSummary?.text = summary.toString()
            }
        }.start()
    }
}
