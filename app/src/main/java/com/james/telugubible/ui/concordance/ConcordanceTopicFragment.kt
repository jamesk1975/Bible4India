package com.james.telugubible.ui.concordance

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.LinearLayoutManager
import com.james.telugubible.databinding.FragmentConcordanceTopicBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ConcordanceTopicFragment : Fragment() {

    private var _binding: FragmentConcordanceTopicBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ConcordanceViewModel by viewModels()
    private val args: ConcordanceTopicFragmentArgs by navArgs()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentConcordanceTopicBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        (activity as? AppCompatActivity)?.supportActionBar?.title = "${args.translatedTopic} (${args.mainTopic})"

        val sharedPreferences = requireActivity().getSharedPreferences("user_settings", Context.MODE_PRIVATE)
        val language = sharedPreferences.getString("selected_language", "en") ?: "en"

        val subTopicsAdapter = ConcordanceSubTopicAdapter(language)
        binding.subtopicsRecyclerView.adapter = subTopicsAdapter
        binding.subtopicsRecyclerView.layoutManager = LinearLayoutManager(requireContext())

        viewModel.getSubTopics(args.mainTopic).observe(viewLifecycleOwner) {
            subTopicsAdapter.submitList(it)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
