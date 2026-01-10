package com.james.telugubible.ui.compare

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.james.telugubible.TeluguBibleApp
import com.james.telugubible.databinding.FragmentCompareVerseBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class CompareVerseFragment : Fragment() {

    private var _binding: FragmentCompareVerseBinding? = null
    private val binding get() = _binding!!

    private val viewModel: CompareVerseViewModel by viewModels()
    private lateinit var compareAdapter: CompareVerseAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCompareVerseBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        observeViewModel()

        arguments?.let {
            val bookId = it.getInt("bookId")
            val chapterNumber = it.getInt("chapterNumber")
            val verseNumber = it.getInt("verseNumber")

            // Display the reference in the current app language
            val bookName = TeluguBibleApp.bibleBooks[bookId - 1]
            binding.textViewVerseReference.text = "$bookName $chapterNumber:$verseNumber"
            
            viewModel.loadVerseInAllLanguages(bookId, chapterNumber, verseNumber)
        }
    }

    private fun setupRecyclerView() {
        compareAdapter = CompareVerseAdapter(emptyList())
        binding.recyclerViewCompare.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = compareAdapter
        }
    }

    private fun observeViewModel() {
        viewModel.comparisonResults.observe(viewLifecycleOwner) { results ->
            compareAdapter.updateData(results)
        }

        viewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.progressBarCompare.isVisible = isLoading
            binding.recyclerViewCompare.isVisible = !isLoading
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
