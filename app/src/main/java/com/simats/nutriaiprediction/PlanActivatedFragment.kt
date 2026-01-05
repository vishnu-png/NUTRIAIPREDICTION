package com.simats.nutriaiprediction

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment

class PlanActivatedFragment : Fragment() {
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_plan_activated, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        // Back to Dashboard (Home)
        view.findViewById<View>(R.id.btnDashboard).setOnClickListener {
             // Navigate to MainActivity and clear back stack
             val intent = android.content.Intent(requireContext(), MainActivity::class.java)
             intent.flags = android.content.Intent.FLAG_ACTIVITY_NEW_TASK or android.content.Intent.FLAG_ACTIVITY_CLEAR_TASK
             startActivity(intent)
             activity?.finish()
        }

        // View Progress Charts
        view.findViewById<View>(R.id.btnCharts).setOnClickListener {
             parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, NutritionChartFragment())
                .addToBackStack(null)
                .commit()
        }
    }
}
