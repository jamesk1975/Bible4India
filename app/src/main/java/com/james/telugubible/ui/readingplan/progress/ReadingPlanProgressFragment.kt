package com.james.telugubible.ui.readingplan.progress

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.james.telugubible.databinding.FragmentReadingPlanProgressBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class ReadingPlanProgressFragment : Fragment() {

    private var _binding: FragmentReadingPlanProgressBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ReadingPlanProgressViewModel by viewModels()
    private lateinit var progressAdapter: ReadingPlanProgressAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentReadingPlanProgressBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        progressAdapter = ReadingPlanProgressAdapter { day ->
            val action = ReadingPlanProgressFragmentDirections.actionReadingPlanProgressFragmentToReadingPlanFragment(day)
            findNavController().navigate(action)
        }
        binding.recyclerView.adapter = progressAdapter

        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.progressList.collect { progressList ->
                    progressAdapter.submitList(progressList)
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
