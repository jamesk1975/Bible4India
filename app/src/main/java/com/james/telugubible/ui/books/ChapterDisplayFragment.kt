package com.james.telugubible.ui.books

import android.os.Bundle
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.james.telugubible.Language
import com.james.telugubible.R
import com.james.telugubible.TeluguBibleApp
import com.james.telugubible.data.ApiRepository
import com.james.telugubible.data.AppDatabase
import com.james.telugubible.data.BibleRepository
import com.james.telugubible.databinding.FragmentChapterDisplayBinding
import com.james.telugubible.utils.AudioPlayerManager
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class ChapterDisplayFragment : Fragment() {

    private val bookId: Int by lazy { requireArguments().getInt("bookId") }
    private val chapterNumber: Int by lazy { requireArguments().getInt("chapterNumber") }

    @Inject
    lateinit var apiRepository: ApiRepository

    private val viewModel: ChapterDisplayViewModel by viewModels {
        val application = requireActivity().application
        val verseDao = AppDatabase.getDatabase(requireContext()).verseDao()
        val localRepository = BibleRepository(verseDao)
        ChapterDisplayViewModelFactory(application, localRepository, apiRepository, bookId, chapterNumber)
    }

    private var _binding: FragmentChapterDisplayBinding? = null
    private val binding get() = _binding!!

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setHasOptionsMenu(true)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentChapterDisplayBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        observeViewModel()
        setupAudioButtons()
    }

    override fun onCreateOptionsMenu(menu: Menu, inflater: MenuInflater) {
        inflater.inflate(R.menu.chapter_display_menu, menu)
        super.onCreateOptionsMenu(menu, inflater)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_previous_chapter -> {
                viewModel.goToPreviousChapter()
                true
            }
            R.id.action_next_chapter -> {
                viewModel.goToNextChapter()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun setupRecyclerView() {
        binding.recyclerViewChapter.layoutManager = LinearLayoutManager(context)
    }

    private fun setupAudioButtons() {
        binding.buttonPlayEnglishAudio.setOnClickListener {
            viewModel.playAudioForLanguage(Language.ENGLISH)
        }
        binding.buttonPlayPrimaryAudio.setOnClickListener {
            viewModel.playAudioForLanguage(TeluguBibleApp.selectedLanguage)
        }
    }

    private fun observeViewModel() {
        viewModel.displayVerses.observe(viewLifecycleOwner) { verses ->
            if (verses != null) {
                binding.recyclerViewChapter.adapter = VerseAdapter(verses)
            }
        }

        viewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.progressBarChapter.isVisible = isLoading
            binding.recyclerViewChapter.isVisible = !isLoading
        }

        viewModel.bookName.observe(viewLifecycleOwner) { bookName ->
            val fullTitle = "$bookName $chapterNumber"
            (requireActivity() as? AppCompatActivity)?.supportActionBar?.title = fullTitle
        }

        viewModel.playerState.observe(viewLifecycleOwner) { state ->
            updateAudioButtons(state, viewModel.currentlyPlayingLanguage.value)
        }

        viewModel.currentlyPlayingLanguage.observe(viewLifecycleOwner) { language ->
            updateAudioButtons(viewModel.playerState.value, language)
        }

        viewModel.navigationEvent.observe(viewLifecycleOwner) { event ->
            event.getContentIfNotHandled()?.let { (book, chapter) ->
                val bundle = Bundle().apply {
                    putInt("bookId", book)
                    putInt("chapterNumber", chapter)
                }
                findNavController().navigate(R.id.chapterDisplayFragment, bundle)
            }
        }
    }

    private fun updateAudioButtons(state: AudioPlayerManager.PlayerState?, currentlyPlaying: Language?) {
        val selectedLanguage = TeluguBibleApp.selectedLanguage

        val isEnglishPlaying = currentlyPlaying == Language.ENGLISH
        val isPrimaryPlaying = currentlyPlaying == selectedLanguage

        binding.buttonPlayEnglishAudio.text = when {
            isEnglishPlaying && state == AudioPlayerManager.PlayerState.PLAYING -> "Pause English"
            isEnglishPlaying && state == AudioPlayerManager.PlayerState.PAUSED -> "Resume English"
            else -> "Play English"
        }

        binding.buttonPlayPrimaryAudio.text = when {
            isPrimaryPlaying && state == AudioPlayerManager.PlayerState.PLAYING -> "Pause ${selectedLanguage.name}"
            isPrimaryPlaying && state == AudioPlayerManager.PlayerState.PAUSED -> "Resume ${selectedLanguage.name}"
            else -> "Play ${selectedLanguage.name}"
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
