package com.james.telugubible.ui.settings

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatDelegate
import androidx.fragment.app.Fragment
import com.james.telugubible.databinding.FragmentSettingsBinding

class SettingsFragment : Fragment() {

    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val sharedPreferences = requireActivity().getSharedPreferences("user_settings", Context.MODE_PRIVATE)

        fun updateThemeSelection() {
            val currentTheme = sharedPreferences.getString("color_theme", "light")
            binding.buttonLightTheme.isSelected = currentTheme == "light"
            binding.buttonDarkTheme.isSelected = currentTheme == "dark"
        }

        binding.buttonLightTheme.setOnClickListener {
            if (sharedPreferences.getString("color_theme", "light") != "light") {
                sharedPreferences.edit().putString("color_theme", "light").apply()
                requireActivity().recreate()
            }
        }

        binding.buttonDarkTheme.setOnClickListener {
            if (sharedPreferences.getString("color_theme", "light") != "dark") {
                sharedPreferences.edit().putString("color_theme", "dark").apply()
                requireActivity().recreate()
            }
        }

        // Set the initial selection
        updateThemeSelection()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
