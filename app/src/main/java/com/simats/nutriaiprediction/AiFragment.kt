package com.simats.nutriaiprediction

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment

class AiFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_ai_analysis, container, false)
        return view
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        view.findViewById<View>(R.id.cardOptionAnalysis).setOnClickListener {
            val intent = android.content.Intent(requireContext(), NutritionAnalysisActivity::class.java)
            startActivity(intent)
        }

        view.findViewById<View>(R.id.cardOptionRecommendations).setOnClickListener {
            val intent = android.content.Intent(requireContext(), RecommendationsActivity::class.java)
            startActivity(intent)
        }

        view.findViewById<View>(R.id.cardOptionAdjustment).setOnClickListener {
            val intent = android.content.Intent(requireContext(), MealAdjustmentActivity::class.java)
            startActivity(intent)
        }
    }
}
