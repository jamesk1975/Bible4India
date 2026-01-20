package com.james.telugubible.ui.readingplan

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
import androidx.recyclerview.widget.LinearLayoutManager
import com.james.telugubible.databinding.FragmentReadingPlanBinding
import com.james.telugubible.utils.ReadingPlanParser
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class ReadingPlanFragment : Fragment() {

    private var _binding: FragmentReadingPlanBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ReadingPlanViewModel by viewModels()
    private lateinit var dayAdapter: ReadingPlanDayAdapter
    private lateinit var readingAdapter: ReadingPlanAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentReadingPlanBinding.inflate(inflater, container, false)
        binding.lifecycleOwner = viewLifecycleOwner
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupAdapters()
        setupObservers()

        binding.markCompleteButton.setOnClickListener {
            viewModel.markAsComplete()
        }

        val dayToLoad = arguments?.getInt("day", -1) ?: -1
        viewModel.ensureInitialDayLoaded(dayToLoad)
    }

    private fun setupAdapters() {
        dayAdapter = ReadingPlanDayAdapter { day ->
            viewModel.loadReadingsForDay(day)
        }
        binding.daysRecyclerView.adapter = dayAdapter

        readingAdapter = ReadingPlanAdapter { reading ->
            ReadingPlanParser.parseReading(reading.display)?.let { (bookId, chapter) ->
                val action = ReadingPlanFragmentDirections.actionReadingPlanFragmentToChapterDisplayFragment(
                    bookId = bookId,
                    chapterNumber = chapter,
                    languageToPlay = null
                )
                findNavController().navigate(action)
            }
        }
        binding.readingsRecyclerView.adapter = readingAdapter
    }

    private fun setupObservers() {
        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.dayItems.collect { dayItems ->
                    dayAdapter.submitList(dayItems)
                }
            }
        }

        viewModel.readings.observe(viewLifecycleOwner) { readings ->
            readings?.let { readingAdapter.submitList(it) }
        }

        viewModel.selectedDay.observe(viewLifecycleOwner) { day ->
            binding.daysRecyclerView.post {  // Use post to wait for the layout
                val layoutManager = binding.daysRecyclerView.layoutManager as? LinearLayoutManager
                val view = layoutManager?.findViewByPosition(day - 1)
                if (view != null) {
                    val screenWidth = binding.daysRecyclerView.width
                    val scrollOffset = (screenWidth / 2) - (view.width / 2)
                    layoutManager.scrollToPositionWithOffset(day - 1, scrollOffset)
                } else {
                    // Fallback for initial load
                    layoutManager?.scrollToPosition(day - 1)
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
