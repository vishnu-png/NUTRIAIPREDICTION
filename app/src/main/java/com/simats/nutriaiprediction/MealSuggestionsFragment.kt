package com.simats.nutriaiprediction

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment

class MealSuggestionsFragment : Fragment() {
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_meal_suggestions, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        view.findViewById<View>(R.id.layBack).setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        view.findViewById<View>(R.id.btnCreatePlan).setOnClickListener {
             parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, ImprovementPlanFragment())
                .addToBackStack(null)
                .commit()
        }

        // Load Diet Preference
        val prefs = requireContext().getSharedPreferences("UserPrefs", android.content.Context.MODE_PRIVATE)
        val dietPref = prefs.getString("USER_DIET", "Veg") ?: "Veg" // Default to Veg if not set
        
        val tvMeal1Name = view.findViewById<android.widget.TextView>(R.id.tvMeal1Name)
        val tvMeal2Name = view.findViewById<android.widget.TextView>(R.id.tvMeal2Name)
        val tvMeal1Iron = view.findViewById<android.widget.TextView>(R.id.tvMeal1Iron)
        val tvMeal2Iron = view.findViewById<android.widget.TextView>(R.id.tvMeal2Iron)
        
        if (dietPref.contains("Non", ignoreCase = true) || dietPref.contains("Keto", ignoreCase = true) || dietPref.contains("Paleo", ignoreCase = true)) {
            // Non-Veg / High Protein
            tvMeal1Name.text = "Grilled Chicken Salad"
            tvMeal1Iron.text = "1.5mg"
            
            tvMeal2Name.text = "Grilled Salmon with Asparagus"
            tvMeal2Iron.text = "0.8mg"
        } else {
             // Veg / Vegan
            tvMeal1Name.text = "Spinach & Feta Omelette"
            tvMeal1Iron.text = "4.2mg"
            
            tvMeal2Name.text = "Lentil Curry (Dal) with Rice"
            tvMeal2Iron.text = "6.0mg"
        }
    }
}
