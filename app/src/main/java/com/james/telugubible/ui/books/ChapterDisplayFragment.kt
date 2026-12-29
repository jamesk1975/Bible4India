package com.james.telugubible.ui.books

import android.os.Bundle
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.LinearLayoutManager
import com.james.telugubible.Language
import com.james.telugubible.R
import com.james.telugubible.TeluguBibleApp
import com.james.telugubible.databinding.FragmentChapterDisplayBinding
import com.james.telugubible.ui.verseoptions.NoteEditorBottomSheetFragment
import com.james.telugubible.ui.verseoptions.VerseOptionsBottomSheetFragment
import com.james.telugubible.utils.AudioPlayerManager
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ChapterDisplayFragment : Fragment() {

    private val viewModel: ChapterDisplayViewModel by viewModels()
    private val args: ChapterDisplayFragmentArgs by navArgs()
    private var _binding: FragmentChapterDisplayBinding? = null
    private val binding get() = _binding!!

    private var toolbarTitle: TextView? = null
    private var verseAdapter: VerseAdapter? = null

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

        if (args.fromReadingPlan) {
            binding.buttonBackToPlan.isVisible = true
            binding.buttonBackToPlan.setOnClickListener {
                if (!findNavController().popBackStack(R.id.nav_reading_plan, false)) {
                    val action = ChapterDisplayFragmentDirections.actionChapterDisplayFragmentToReadingPlanFragment()
                    findNavController().navigate(action)
                }
            }
        }

        if (args.fromConcordance) {
            binding.buttonBackToTopic.isVisible = true
            binding.buttonBackToTopic.setOnClickListener {
                findNavController().popBackStack(R.id.concordanceTopicFragment, false)
            }
        }

        toolbarTitle = activity?.findViewById(R.id.toolbar_title)
        toolbarTitle?.setOnClickListener {
            val action = ChapterDisplayFragmentDirections.actionChapterDisplayFragmentToBibleNavigationFragment(
                bookIdToOpen = viewModel.bookId
            )
            findNavController().navigate(action)
        }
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

    private fun handleVerseClick(verse: DisplayVerse, verseText: String) {
        val verseReference = "${viewModel.bookName.value} ${viewModel.chapterNumber}:${verse.verseNumber}"
        val bottomSheet = VerseOptionsBottomSheetFragment.newInstance(
            verseText,
            verseReference,
            viewModel.bookId,
            viewModel.chapterNumber,
            verse.verseNumber
        )

        bottomSheet.onDismissListener = {
            verseAdapter?.clearSelection()
        }

        bottomSheet.show(childFragmentManager, VerseOptionsBottomSheetFragment.TAG)
    }

    private fun handleVerseNoteClick(verse: DisplayVerse) {
        val verseReference = "${viewModel.bookName.value} ${viewModel.chapterNumber}:${verse.verseNumber}"
        val noteSheet = NoteEditorBottomSheetFragment.newInstance(
            bookId = viewModel.bookId,
            chapterNumber = viewModel.chapterNumber,
            verseNumber = verse.verseNumber,
            verseText = verse.englishText.ifBlank { verse.primaryText },
            verseReference = verseReference
        )
        noteSheet.show(childFragmentManager, NoteEditorBottomSheetFragment.TAG)
    }

    private fun setupAudioButtons() {
        binding.buttonPlayEnglishAudio.setOnClickListener { viewModel.playAudioForLanguage(Language.ENGLISH) }
        binding.buttonPlayPrimaryAudio.setOnClickListener { viewModel.playAudioForLanguage(TeluguBibleApp.selectedLanguage) }
    }

    private var hasScrolledToInitial = false

    private fun observeViewModel() {
        viewModel.displayVerses.observe(viewLifecycleOwner) { verses ->
            if (verses != null) {
                if (verseAdapter == null) {
                    verseAdapter = VerseAdapter(verses, this::handleVerseClick, this::handleVerseNoteClick)
                    binding.recyclerViewChapter.adapter = verseAdapter
                } else {
                    verseAdapter?.updateData(verses)
                }

                // Scroll to the specified verse if the argument is present
                val verseToScrollTo = arguments?.getInt("verseToScrollTo", -1) ?: -1
                if (verseToScrollTo > 0 && !hasScrolledToInitial) {
                    binding.recyclerViewChapter.scrollToPosition(verseToScrollTo - 1)
                    hasScrolledToInitial = true
                }
            }
        }

        viewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.progressBarChapter.isVisible = isLoading
            binding.recyclerViewChapter.isVisible = !isLoading
        }

        viewModel.bookName.observe(viewLifecycleOwner) { bookName ->
            val fullTitle = "$bookName ${viewModel.chapterNumber}"
            toolbarTitle?.text = fullTitle
            (requireActivity() as? AppCompatActivity)?.supportActionBar?.title = ""
        }

        viewModel.playerState.observe(viewLifecycleOwner) { state ->
            updateAudioButtons(state, viewModel.currentlyPlayingLanguage.value)
        }

        viewModel.currentlyPlayingLanguage.observe(viewLifecycleOwner) { language ->
            updateAudioButtons(viewModel.playerState.value, language)
        }

        viewModel.navigationEvent.observe(viewLifecycleOwner) { event ->
            event.getContentIfNotHandled()?.let { navArgs ->
                val action = ChapterDisplayFragmentDirections.actionChapterDisplayFragmentSelf(
                    bookId = navArgs.bookId,
                    chapterNumber = navArgs.chapterNumber,
                    autoPlay = navArgs.autoPlay,
                    languageToPlay = navArgs.languageToPlay,
                    fromReadingPlan = args.fromReadingPlan,
                    fromConcordance = args.fromConcordance
                )
                findNavController().navigate(action)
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
        activity?.findViewById<TextView>(R.id.toolbar_title)?.text = ""
        _binding = null
    }
}
