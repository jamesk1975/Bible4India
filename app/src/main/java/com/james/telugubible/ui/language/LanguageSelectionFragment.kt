package com.james.telugubible.ui.language

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.james.telugubible.MainActivity
import com.james.telugubible.databinding.FragmentLanguageSelectionBinding
import kotlin.system.exitProcess

class LanguageSelectionFragment : Fragment() {

    private var _binding: FragmentLanguageSelectionBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLanguageSelectionBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.buttonTelugu.setOnClickListener {
            setLanguageAndRestart("te")
        }

        binding.buttonHindi.setOnClickListener {
            setLanguageAndRestart("hi")
        }
    }

    private fun setLanguageAndRestart(languageCode: String) {
        // 1. Save the flag and language choice
        val sharedPreferences = requireActivity().getSharedPreferences("user_settings", Context.MODE_PRIVATE)
        with(sharedPreferences.edit()) {
            putBoolean("is_first_launch", false)
            putString("selected_language", languageCode)

            // ================== THE FIX ==================
            // Use commit() to write the data synchronously to disk before the app is killed.
            commit()
            // =============================================
        }

        // 2. Use a robust restart method that forces the process to end
        val packageManager = requireActivity().packageManager
        val intent = packageManager.getLaunchIntentForPackage(requireActivity().packageName)
        val componentName = intent!!.component
        val mainIntent = Intent.makeRestartActivityTask(componentName)

        // Start the new activity
        requireActivity().startActivity(mainIntent)

        // Force the current app process to exit. This is a crucial step to ensure
        // the new process starts with a completely clean state.
        exitProcess(0)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
