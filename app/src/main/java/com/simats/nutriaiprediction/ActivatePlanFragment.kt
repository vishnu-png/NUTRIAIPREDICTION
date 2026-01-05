package com.simats.nutriaiprediction

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import android.widget.Toast

class ActivatePlanFragment : Fragment() {
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_activate_plan, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        view.findViewById<View>(R.id.layBack).setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        view.findViewById<View>(R.id.btnActivatePlan).setOnClickListener {
             parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, PlanActivatedFragment())
                .addToBackStack(null) // Optional: add to back stack if we want user to be able to go back to Activate Plan, probably not for a success screen, but keeps flow consistant.
                // However, usually success screens shouldn't be backed into. I'll not add to backstack or clear it?
                // For simplicity let's just replace.
                .commit()
        }
    }
}
