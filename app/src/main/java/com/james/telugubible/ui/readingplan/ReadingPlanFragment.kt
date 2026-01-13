package com.james.telugubible.ui.readingplan

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.james.telugubible.R
import com.james.telugubible.databinding.FragmentReadingPlanBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ReadingPlanFragment : Fragment() {

    private var _binding: FragmentReadingPlanBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ReadingPlanViewModel by viewModels()
    private lateinit var readingPlanAdapter: ReadingPlanAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentReadingPlanBinding.inflate(inflater, container, false)
        binding.viewModel = viewModel
        binding.lifecycleOwner = viewLifecycleOwner
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        readingPlanAdapter = ReadingPlanAdapter { reading ->
            ReadingPlanParser.parseReading(reading.display)?.let { (bookId, chapter) ->
                val action = ReadingPlanFragmentDirections.actionReadingPlanFragmentToChapterDisplayFragment(
                    bookId = bookId,
                    chapterNumber = chapter,
                    languageToPlay = null
                )
                findNavController().navigate(action)
            }
        }
        binding.recyclerView.adapter = readingPlanAdapter

        viewModel.readings.observe(viewLifecycleOwner) { readings ->
            readings?.let {
                readingPlanAdapter.submitList(it)
            }
        }

        viewModel.currentDate.observe(viewLifecycleOwner) { date ->
            binding.date.text = date
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
