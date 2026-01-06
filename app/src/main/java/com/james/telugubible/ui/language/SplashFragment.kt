package com.james.telugubible.ui.language // Or wherever your SplashFragment is

import android.content.Context
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.james.telugubible.R

class SplashFragment : Fragment(R.layout.fragment_splash) { // Use the layout file directly

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Use a short delay so the splash screen is visible for a moment
        Handler(Looper.getMainLooper()).postDelayed({
            checkFirstLaunchAndNavigate()
        }, 1500) // 1.5-second delay
    }

    private fun checkFirstLaunchAndNavigate() {
        // Check if the fragment is still attached to an activity
        if (!isAdded) {
            return
        }

        val sharedPreferences = requireActivity().getSharedPreferences("user_settings", Context.MODE_PRIVATE)
        val isFirstLaunch = sharedPreferences.getBoolean("is_first_launch", true) // Default to TRUE

        if (isFirstLaunch) {
            // First time ever: go to Language Selection
            findNavController().navigate(R.id.action_splashFragment_to_languageSelectionFragment)
        } else {
            // Not the first time: go straight to Home
            findNavController().navigate(R.id.action_splashFragment_to_homeFragment)
        }
    }
}
