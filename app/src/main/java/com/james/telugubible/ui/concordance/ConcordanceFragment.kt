package com.james.telugubible.ui.concordance

import android.content.Context
import android.content.pm.ApplicationInfo
import android.os.Bundle
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.james.telugubible.R
import com.james.telugubible.databinding.FragmentConcordanceBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ConcordanceFragment : Fragment() {

    private var _binding: FragmentConcordanceBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ConcordanceViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentConcordanceBinding.inflate(inflater, container, false)
        setHasOptionsMenu(true)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val sharedPreferences = requireActivity().getSharedPreferences("user_settings", Context.MODE_PRIVATE)
        val language = sharedPreferences.getString("selected_language", "en") ?: "en"

        val concordanceAdapter = ConcordanceAdapter(language) { concordance ->
            val translatedTopic = when (language) {
                "te" -> concordance.telugu
                "hi" -> concordance.hindi
                else -> concordance.englishSource
            }
            val action = ConcordanceFragmentDirections.actionConcordanceFragmentToConcordanceTopicFragment(
                mainTopic = concordance.englishSource,
                translatedTopic = translatedTopic
            )
            findNavController().navigate(action)
        }

        binding.topicsRecyclerView.adapter = concordanceAdapter
        binding.topicsRecyclerView.layoutManager = LinearLayoutManager(requireContext())

        viewModel.topics.observe(viewLifecycleOwner) {
            concordanceAdapter.submitList(it)
        }

        val alphabet = viewModel.getAlphabet()
        val alphabetAdapter = AlphabetAdapter(alphabet) { letter ->
            viewModel.setLetter(letter)
        }
        binding.alphabetRecyclerView.adapter = alphabetAdapter
        binding.alphabetRecyclerView.layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)

        if (alphabet.isNotEmpty()) {
            viewModel.setLetter(alphabet[0])
        }
    }

    override fun onCreateOptionsMenu(menu: Menu, inflater: MenuInflater) {
        inflater.inflate(R.menu.concordance_menu, menu)
        super.onCreateOptionsMenu(menu, inflater)
    }

    override fun onPrepareOptionsMenu(menu: Menu) {
        super.onPrepareOptionsMenu(menu)
        val syncItem = menu.findItem(R.id.action_sync)
        val isDebuggable = (requireContext().applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0
        syncItem.isVisible = isDebuggable
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_sync -> {
                viewModel.syncConcordance()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
