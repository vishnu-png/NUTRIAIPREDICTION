package com.simats.nutriaiprediction

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.cardview.widget.CardView
import android.content.Intent

class ProfileFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_profile, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Find views
        val cardPremium = view.findViewById<CardView>(R.id.cardPremium)
        val cardProfileInfo = view.findViewById<CardView>(R.id.cardProfileInfo)
        val cardHealthRecords = view.findViewById<CardView>(R.id.cardHealthRecords)
        val cardCloudBackup = view.findViewById<CardView>(R.id.cardCloudBackup)
        val cardNotifications = view.findViewById<CardView>(R.id.cardNotifications)
        val cardPrivacy = view.findViewById<CardView>(R.id.cardPrivacy)
        val cardPreferences = view.findViewById<CardView>(R.id.cardPreferences)
        val cardHelp = view.findViewById<CardView>(R.id.cardHelp)
        val btnSignOut = view.findViewById<View>(R.id.btnSignOut)
        val ivBack = view.findViewById<View>(R.id.ivBack)

        // Set Listeners (We'll implement activities for these next)
        
        val tvPremiumStatus = view.findViewById<TextView>(R.id.tvPremiumStatus)
        
        // Check subscription status
        val sharedPref = requireContext().getSharedPreferences("subscription_prefs", android.content.Context.MODE_PRIVATE)
        val isPremium = sharedPref.getBoolean("is_premium_user", false)
        
        if (isPremium) {
            tvPremiumStatus.text = "ACTIVE"
            tvPremiumStatus.setTextColor(android.graphics.Color.parseColor("#4CAF50")) // Green for Active
        } else {
            tvPremiumStatus.text = "NOT ACTIVE"
            tvPremiumStatus.setTextColor(android.graphics.Color.parseColor("#FFCC00")) // Yellow for Not Active
        }

        cardPremium.setOnClickListener {
             startActivity(Intent(requireContext(), SubscriptionActivity::class.java))
        }

        cardProfileInfo.setOnClickListener {
             startActivity(Intent(requireContext(), ProfileSettingsActivity::class.java))
        }

        cardHealthRecords.setOnClickListener {
             startActivity(Intent(requireContext(), HealthRecordsActivity::class.java))
        }

        view.findViewById<CardView>(R.id.cardNutritionTargets)?.setOnClickListener {
             startActivity(Intent(requireContext(), NutritionTargetsActivity::class.java))
        }

        cardCloudBackup.setOnClickListener {
             startActivity(Intent(requireContext(), CloudBackupActivity::class.java))
        }

        cardNotifications.setOnClickListener {
             startActivity(Intent(requireContext(), NotificationSettingsActivity::class.java))
        }

        cardPrivacy.setOnClickListener {
            startActivity(Intent(requireContext(), PrivacyActivity::class.java))
        }

        cardPreferences.setOnClickListener {
            startActivity(Intent(requireContext(), AppPreferencesActivity::class.java))
        }

        cardHelp.setOnClickListener {
            startActivity(Intent(requireContext(), AboutActivity::class.java))
        }
        
        ivBack.setOnClickListener {
            // Ideally go back to Home via bottom nav or just do nothing if this IS the root of the tab
            // Since it's a bottom nav tab, back usually doesn't do much unless we added to back stack.
            // Typically "Back" here isn't needed if it's a top level tab, but the design shows it.
            // Maybe it should switch to Home tab?
            val bottomNav = requireActivity().findViewById<com.google.android.material.bottomnavigation.BottomNavigationView>(R.id.bottom_navigation)
            bottomNav.selectedItemId = R.id.nav_home
        }

        btnSignOut.setOnClickListener {
            // Sign out logic (Clear data/prefs and go to Welcome screen)
            val intent = Intent(requireContext(), AuthOptionActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }
    }
}
