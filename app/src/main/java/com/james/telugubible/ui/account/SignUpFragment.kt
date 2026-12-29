package com.james.telugubible.ui.account

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.james.telugubible.R
import com.james.telugubible.databinding.FragmentSignUpBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class SignUpFragment : Fragment() {

    private val viewModel: AccountViewModel by viewModels()
    private var _binding: FragmentSignUpBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSignUpBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.clearAuthEvents()

        binding.buttonSubmitSignUp.setOnClickListener {
            val name = binding.editTextName.text?.toString().orEmpty()
            val email = binding.editTextEmail.text?.toString().orEmpty()
            val password = binding.editTextPassword.text?.toString().orEmpty()
            val confirmPassword = binding.editTextConfirmPassword.text?.toString().orEmpty()
            viewModel.signUp(name, email, password, confirmPassword)
        }

        binding.buttonGoToSignIn.setOnClickListener {
            findNavController().navigate(R.id.action_signUpFragment_to_signInFragment)
        }

        observeViewModel()
    }

    private fun observeViewModel() {
        viewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.progressBarSignUp.isVisible = isLoading
            binding.buttonSubmitSignUp.isEnabled = !isLoading
        }

        viewModel.authError.observe(viewLifecycleOwner) { error ->
            binding.textViewError.isVisible = !error.isNullOrBlank()
            binding.textViewError.text = error.orEmpty()
        }

        viewModel.authSuccess.observe(viewLifecycleOwner) { success ->
            if (success) {
                viewModel.clearAuthEvents()
                findNavController().popBackStack(R.id.nav_my_account, false)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
