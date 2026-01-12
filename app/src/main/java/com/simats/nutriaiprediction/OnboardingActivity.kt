package com.simats.nutriaiprediction

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import androidx.viewpager2.widget.ViewPager2

class OnboardingActivity : AppCompatActivity() {

    private lateinit var viewPager: ViewPager2

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_onboarding)

        viewPager = findViewById(R.id.viewPager)
        
        val adapter = OnboardingAdapter(this)
        viewPager.adapter = adapter
    }

    fun moveToNextPage() {
        viewPager.currentItem += 1
    }

    fun finishOnboarding() {
        // Navigate to Auth Option Screen (Ready to Start)
        // Navigate to Subscription Screen (Pre-Auth Paywall)
        val intent = Intent(this, SubscriptionActivity::class.java)
        startActivity(intent)
        finish()
    }

    private inner class OnboardingAdapter(activity: AppCompatActivity) : FragmentStateAdapter(activity) {
        override fun getItemCount(): Int = 3

        override fun createFragment(position: Int): Fragment {
            return when (position) {
                0 -> WelcomeFragment()
                1 -> FeaturesFragment()
                2 -> InsightsFragment()
                else -> WelcomeFragment()
            }
        }
    }
}
