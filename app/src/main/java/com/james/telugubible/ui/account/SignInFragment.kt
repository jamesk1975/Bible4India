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
import com.james.telugubible.databinding.FragmentSignInBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class SignInFragment : Fragment() {

    private val viewModel: AccountViewModel by viewModels()
    private var _binding: FragmentSignInBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSignInBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.clearAuthEvents()

        binding.buttonSubmitSignIn.setOnClickListener {
            val email = binding.editTextEmail.text?.toString().orEmpty()
            val password = binding.editTextPassword.text?.toString().orEmpty()
            viewModel.signIn(email, password)
        }

        binding.buttonGoToSignUp.setOnClickListener {
            findNavController().navigate(R.id.action_signInFragment_to_signUpFragment)
        }

        observeViewModel()
    }

    private fun observeViewModel() {
        viewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.progressBarSignIn.isVisible = isLoading
            binding.buttonSubmitSignIn.isEnabled = !isLoading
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
