package com.james.telugubible.ui.home

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.PopupMenu
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.james.telugubible.R
import com.james.telugubible.TeluguBibleApp
import com.james.telugubible.data.Verse
import com.james.telugubible.databinding.FragmentHomeBinding
import com.james.telugubible.ui.home.HomeViewModel.VerseCallback
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Job
import java.util.concurrent.CancellationException

@AndroidEntryPoint
class HomeFragment : Fragment(), VerseCallback {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private var fetchVerseJob: Job? = null
    private val homeViewModel: HomeViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupClickListeners()
        loadVerseOfTheDay()
    }

    private fun setupClickListeners() {
        binding.buttonBrowse.setOnClickListener {
            findNavController().navigate(R.id.action_homeFragment_to_bookListFragment)
        }

        binding.buttonShare.setOnClickListener {
            Toast.makeText(requireContext(), "Share clicked", Toast.LENGTH_SHORT).show()
        }

        binding.buttonMore.setOnClickListener { view ->
            showPopupMenu(view)
        }
    }

    private fun showPopupMenu(view: View) {
        val popup = PopupMenu(requireContext(), view)
        popup.menuInflater.inflate(R.menu.votd_options_menu, popup.menu)

        popup.setOnMenuItemClickListener { menuItem ->
            when (menuItem.itemId) {
                R.id.action_read_chapter -> {
                    Toast.makeText(requireContext(), "Read Full Chapter clicked", Toast.LENGTH_SHORT).show()
                    true
                }
                R.id.action_compare_versions -> {
                    Toast.makeText(requireContext(), "Compare Versions clicked", Toast.LENGTH_SHORT).show()
                    true
                }
                R.id.action_create_image -> {
                    Toast.makeText(requireContext(), "Create Image clicked", Toast.LENGTH_SHORT).show()
                    true
                }
                else -> false
            }
        }
        popup.show()
    }

    private fun loadVerseOfTheDay() {
        binding.progressBarVotd.visibility = View.VISIBLE
        binding.textViewVerseOfTheDayReference.visibility = View.INVISIBLE
        binding.textViewVerseOfTheDayText.visibility = View.INVISIBLE

        fetchVerseJob?.cancel(CancellationException("Cancelling old fetch job"))

        fetchVerseJob = homeViewModel.fetchVerseOfTheDayAsync(this)
    }

    override fun onVerseLoaded(verse: Verse?) {
        if (!isAdded || _binding == null) {
            return
        }
        binding.progressBarVotd.visibility = View.GONE
        if (verse != null) {
            displayVerse(verse)
            binding.textViewVerseOfTheDayReference.visibility = View.VISIBLE
            binding.textViewVerseOfTheDayText.visibility = View.VISIBLE
        } else {
            binding.textViewVerseOfTheDayReference.text = getString(R.string.na_placeholder)
            binding.textViewVerseOfTheDayReference.visibility = View.VISIBLE
            binding.textViewVerseOfTheDayText.text = getString(R.string.could_not_load_votd_placeholder)
            binding.textViewVerseOfTheDayText.visibility = View.VISIBLE
            Log.w(TAG, "Verse of the Day data is null.")
        }
    }

    override fun onError(e: Exception?) {
        if (!isAdded || _binding == null) {
            return
        }
        binding.progressBarVotd.visibility = View.GONE
        binding.textViewVerseOfTheDayReference.text = getString(R.string.error_placeholder)
        binding.textViewVerseOfTheDayReference.visibility = View.VISIBLE
        binding.textViewVerseOfTheDayText.text = getString(R.string.failed_to_load_votd_placeholder)
        binding.textViewVerseOfTheDayText.visibility = View.VISIBLE
        Log.e(TAG, "Error loading Verse of the Day", e)
    }

    private fun displayVerse(verse: Verse) {
        val bookName = if (verse.bookId > 0 && verse.bookId <= TeluguBibleApp.bibleBooks.size) {
            TeluguBibleApp.bibleBooks[verse.bookId - 1]
        } else {
            "John" // Fallback name for our English API verse
        }
        binding.textViewVerseOfTheDayReference.text = "$bookName ${verse.chapter}:${verse.verseNumber}"

        binding.textViewVerseOfTheDayText.text = verse.text
    }

    override fun onDestroyView() {
        super.onDestroyView()
        fetchVerseJob?.cancel(CancellationException("View being destroyed, cancelling job"))
        _binding = null
    }

    companion object {
        private const val TAG = "HomeFragment"
    }
}
