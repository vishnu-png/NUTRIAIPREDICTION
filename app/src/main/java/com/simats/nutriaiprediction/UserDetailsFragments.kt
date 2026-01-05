package com.simats.nutriaiprediction

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import androidx.fragment.app.Fragment

class BasicDetailsFragment : Fragment() {
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_step_basic_details, container, false)
    }

    private var selectedGender: String? = null
    private lateinit var btnMale: com.google.android.material.button.MaterialButton
    private lateinit var btnFemale: com.google.android.material.button.MaterialButton

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        btnMale = view.findViewById(R.id.btnMale)
        btnFemale = view.findViewById(R.id.btnFemale)
        
        fun updateGenderSelection(gender: String) {
            selectedGender = gender
            
            // Reset both to default white
            btnMale.backgroundTintList = android.content.res.ColorStateList.valueOf(android.graphics.Color.WHITE)
            btnFemale.backgroundTintList = android.content.res.ColorStateList.valueOf(android.graphics.Color.WHITE)
            
            // Highlight selected
            if (gender == "Male") {
                btnMale.backgroundTintList = android.content.res.ColorStateList.valueOf(android.graphics.Color.parseColor("#E0F2F1"))
            } else {
                btnFemale.backgroundTintList = android.content.res.ColorStateList.valueOf(android.graphics.Color.parseColor("#E0F2F1"))
            }
        }

        btnMale.setOnClickListener { updateGenderSelection("Male") }
        btnFemale.setOnClickListener { updateGenderSelection("Female") }

        view.findViewById<Button>(R.id.btnNext).setOnClickListener {
            // Validate inputs
            val age = view.findViewById<android.widget.EditText>(R.id.etAge).text.toString()
            
            if (age.isEmpty()) {
                android.widget.Toast.makeText(context, "Please enter your age", android.widget.Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            
            if (selectedGender == null) {
                android.widget.Toast.makeText(context, "Please select your gender", android.widget.Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (selectedGender == null) {
                android.widget.Toast.makeText(context, "Please select your gender", android.widget.Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val activity = activity as? UserDetailsActivity
            if (activity != null) {
                activity.userAge = age.toIntOrNull() ?: 25
                activity.userGender = selectedGender ?: "Male"
                activity.moveToNextStep()
            }
        }
    }
}

class BodyMeasurementsFragment : Fragment() {
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_step_body_measurements, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        view.findViewById<Button>(R.id.btnNext).setOnClickListener {
            val etHeight = view.findViewById<android.widget.EditText>(R.id.etHeight)
            val etWeight = view.findViewById<android.widget.EditText>(R.id.etWeight)
            
            val heightStr = etHeight.text.toString()
            val weightStr = etWeight.text.toString()
            
            if (heightStr.isEmpty() || weightStr.isEmpty()) {
                android.widget.Toast.makeText(context, "Please enter height and weight", android.widget.Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            
            val activity = activity as? UserDetailsActivity
            if (activity != null) {
                activity.userHeightCm = heightStr.toFloatOrNull() ?: 170f
                activity.userWeightKg = weightStr.toFloatOrNull() ?: 70f
                activity.moveToNextStep()
            }
        }
    }
}

class ActivityLevelFragment : Fragment() {
    private var selectedCard: View? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_step_activity_level, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        val cards = listOf(
            view.findViewById<View>(R.id.cardSedentary),
            view.findViewById<View>(R.id.cardLightlyActive),
            view.findViewById<View>(R.id.cardModeratelyActive),
            view.findViewById<View>(R.id.cardVeryActive)
        )

        val defaultBackground = R.drawable.bg_edit_text // Assuming this is the unselected bg
        // You might need a selected background drawable, for now I'll use a color filter or just rely on 'isSelected' if the drawable supports it.
        // Or simpler: change background color/border.
        
        fun selectCard(card: View) {
            selectedCard = card
            cards.forEach { 
                it.isSelected = false 
                it.setBackgroundResource(R.drawable.bg_edit_text) 
            }
            card.isSelected = true
            // Ideally use a different drawable for selected state, e.g. green border
             card.setBackgroundColor(android.graphics.Color.parseColor("#E0F2F1")) // Light green highlight
        }

        cards.forEach { card ->
            card.setOnClickListener { selectCard(card) }
        }

        view.findViewById<Button>(R.id.btnNext).setOnClickListener {
            // Optional: Validate that a card is selected
            if (selectedCard != null) {
                val activity = activity as? UserDetailsActivity
                // Assuming cards order matches levels: Sedentary, Light, Moderate, Very
                // A better way would be tag the cards. For now, logic:
                val level = when(selectedCard?.id) {
                    R.id.cardSedentary -> "Sedentary"
                    R.id.cardLightlyActive -> "Lightly Active"
                    R.id.cardModeratelyActive -> "Moderately Active"
                    R.id.cardVeryActive -> "Very Active"
                    else -> "Sedentary"
                }
                if (activity != null) {
                    activity.userActivityLevel = level
                    activity.moveToNextStep()
                }
            } else {
                 android.widget.Toast.makeText(context, "Please select an activity level", android.widget.Toast.LENGTH_SHORT).show()
            }
        }
    }
}

class DietPreferencesFragment : Fragment() {
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_step_diet_preferences, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        val toggles = listOf(
            view.findViewById<androidx.appcompat.widget.AppCompatToggleButton>(R.id.btnVegetarian),
            view.findViewById<androidx.appcompat.widget.AppCompatToggleButton>(R.id.btnVegan),
            view.findViewById<androidx.appcompat.widget.AppCompatToggleButton>(R.id.btnPescatarian),
            view.findViewById<androidx.appcompat.widget.AppCompatToggleButton>(R.id.btnKeto),
            view.findViewById<androidx.appcompat.widget.AppCompatToggleButton>(R.id.btnPaleo),
            view.findViewById<androidx.appcompat.widget.AppCompatToggleButton>(R.id.btnNoRestrictions)
        )

        toggles.forEach { toggle ->
            toggle.setOnCheckedChangeListener { buttonView, isChecked ->
                if (isChecked) {
                    // Uncheck others (Single selection for now to simplify logic)
                    toggles.filter { it != buttonView }.forEach { it.isChecked = false }
                    
                    // Save to Activity
                    var diet = buttonView.text.toString().lowercase()
                    if (diet == "vegetarian") diet = "veg"
                    if (diet == "no restrictions") diet = "non-veg" // Default fallback
                    
                    (activity as? UserDetailsActivity)?.dietPreference = diet
                }
            }
        }

        view.findViewById<View>(R.id.btnNext).setOnClickListener {
            (activity as? UserDetailsActivity)?.moveToNextStep()
        }
    }
}

class HealthHistoryFragment : Fragment() {
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_step_health_history, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        view.findViewById<View>(R.id.btnNext).setOnClickListener {
            (activity as? UserDetailsActivity)?.moveToNextStep()
        }
    }
}

class BodyAnalysisFragment : Fragment() {
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_step_body_analysis, container, false)
    }

    override fun onResume() {
        super.onResume()
        calculateAndShowAnalysis()
    }

    private fun calculateAndShowAnalysis() {
        val activity = activity as? UserDetailsActivity ?: return
        val heightCm = activity.userHeightCm
        val weightKg = activity.userWeightKg
        val age = activity.userAge
        val gender = activity.userGender
        val activityLevel = activity.userActivityLevel
        
        // 1. BMI Calculation
        if (heightCm > 0) {
            val heightM = heightCm / 100
            val bmi = weightKg / (heightM * heightM)
            val bmiFormatted = String.format("%.1f", bmi)
            
            view?.findViewById<android.widget.TextView>(R.id.tvBmiValue)?.text = bmiFormatted
            
            val (status, colorHex, recommendation) = when {
                bmi < 18.5 -> Triple("Underweight", "#FFB300", "Focus on a nutrient-rich surplus to build healthy mass.")
                bmi < 24.9 -> Triple("Normal Weight", "#4CAF50", "Maintain your balanced diet and regular activity.")
                bmi < 29.9 -> Triple("Overweight", "#FF7043", "Aim for a slight caloric deficit and increased activity.")
                else -> Triple("Obese", "#F44336", "Consult a specialist for a structured weight loss plan.")
            }
            
            val tvStatus = view?.findViewById<android.widget.TextView>(R.id.tvBmiStatus)
            tvStatus?.text = status
            tvStatus?.setTextColor(android.graphics.Color.parseColor(colorHex))
            
            view?.findViewById<android.widget.TextView>(R.id.tvRecommendation)?.text = recommendation
        }

        // 2. Nutrition Calculation (Mifflin-St Jeor)
        var bmr = (10 * weightKg) + (6.25 * heightCm) - (5 * age)
        bmr += if (gender == "Male") 5.0 else -161.0
        
        val multiplier = when(activityLevel) {
            "Sedentary" -> 1.2
            "Lightly Active" -> 1.375
            "Moderately Active" -> 1.55
            "Very Active" -> 1.725
            else -> 1.2
        }
        
        val tdee = (bmr * multiplier).toInt()
        
        // Macros (Default Balanced: 50% Carbs, 25% Protein, 25% Fat)
        val proteinCals = tdee * 0.25
        val carbsCals = tdee * 0.50
        val fatsCals = tdee * 0.25
        
        val proteinG = (proteinCals / 4).toInt()
        val carbsG = (carbsCals / 4).toInt()
        val fatsG = (fatsCals / 9).toInt()

        // Update UI
        view?.findViewById<android.widget.TextView>(R.id.tvPreviewCalories)?.text = "$tdee kcal"
        view?.findViewById<android.widget.TextView>(R.id.tvPreviewProtein)?.text = "${proteinG}g"
        view?.findViewById<android.widget.TextView>(R.id.tvPreviewCarbs)?.text = "${carbsG}g"
        view?.findViewById<android.widget.TextView>(R.id.tvPreviewFats)?.text = "${fatsG}g"
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        view.findViewById<View>(R.id.btnNext).setOnClickListener {
            (activity as? UserDetailsActivity)?.moveToNextStep()
        }
    }
}

class DailyNutritionGoalsFragment : Fragment() {
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_step_daily_nutrition_goals, container, false)
    }


    override fun onResume() {
        super.onResume()
        calculateAndShowNutrition()
    }

    private fun calculateAndShowNutrition() {
        val activity = activity as? UserDetailsActivity ?: return
        val weight = activity.userWeightKg
        val height = activity.userHeightCm
        val age = activity.userAge
        val gender = activity.userGender
        val activityLevel = activity.userActivityLevel

        // Mifflin-St Jeor Equation
        var bmr = (10 * weight) + (6.25 * height) - (5 * age)
        bmr += if (gender == "Male") 5.0 else -161.0
        
        val multiplier = when(activityLevel) {
            "Sedentary" -> 1.2
            "Lightly Active" -> 1.375
            "Moderately Active" -> 1.55
            "Very Active" -> 1.725
            else -> 1.2
        }
        
        val tdee = (bmr * multiplier).toInt()
        
        // Macros (Default Balanced: 50% Carbs, 25% Protein, 25% Fat)
        val proteinCals = tdee * 0.25
        val carbsCals = tdee * 0.50
        val fatsCals = tdee * 0.25
        
        val proteinG = (proteinCals / 4).toInt()
        val carbsG = (carbsCals / 4).toInt()
        val fatsG = (fatsCals / 9).toInt()

        view?.findViewById<android.widget.EditText>(R.id.etCalories)?.setText(tdee.toString())
        view?.findViewById<android.widget.EditText>(R.id.etProtein)?.setText(proteinG.toString())
        view?.findViewById<android.widget.EditText>(R.id.etCarbs)?.setText(carbsG.toString())
        view?.findViewById<android.widget.EditText>(R.id.etFats)?.setText(fatsG.toString())
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        view.findViewById<View>(R.id.btnNext).setOnClickListener {
            val activity = activity as? UserDetailsActivity
            if (activity != null) {
                // Save values from EditTexts
                val etCal = view.findViewById<android.widget.EditText>(R.id.etCalories)
                val etProt = view.findViewById<android.widget.EditText>(R.id.etProtein)
                val etCarb = view.findViewById<android.widget.EditText>(R.id.etCarbs)
                val etFat = view.findViewById<android.widget.EditText>(R.id.etFats)
                
                activity.targetCalories = etCal.text.toString().toIntOrNull() ?: 2000
                activity.targetProtein = etProt.text.toString().toIntOrNull() ?: 150
                activity.targetCarbs = etCarb.text.toString().toIntOrNull() ?: 250
                activity.targetFats = etFat.text.toString().toIntOrNull() ?: 70
                
                activity.moveToNextStep()
            }
        }
    }
}

class ProfileCompletionFragment : Fragment() {
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_profile_completion, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        view.findViewById<View>(R.id.btnDashboard).setOnClickListener {
            // This button finishes the wizard and goes to Dashboard
             (activity as? UserDetailsActivity)?.finishWizard()
        }
    }
}
