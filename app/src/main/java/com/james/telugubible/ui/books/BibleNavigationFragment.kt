package com.james.telugubible.ui.books

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import com.james.telugubible.databinding.FragmentBibleNavigationBinding
import com.james.telugubible.models.BibleNavItem
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class BibleNavigationFragment : Fragment(), BibleNavAdapter.OnBibleNavItemClickListener {

    private var _binding: FragmentBibleNavigationBinding? = null
    private val binding get() = _binding!!

    private val viewModel: BibleNavigationViewModel by viewModels()

    private lateinit var navAdapter: BibleNavAdapter
    private var currentFlatList: MutableList<BibleNavItem> = mutableListOf()
    private val CHAPTER_GRID_COLUMNS = 6
    private val TAG = "BibleNavFragment"

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        Log.d(TAG, "onCreateView: View is being created.")
        _binding = FragmentBibleNavigationBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        Log.d(TAG, "onViewCreated: View has been created.")

        setupRecyclerView()

        Log.d(TAG, "onViewCreated: Setting up observer for bibleNavItems.")
        viewModel.bibleNavItems.observe(viewLifecycleOwner) { structuredItems ->
            Log.d(TAG, "bibleNavItems observer: Received ${structuredItems?.size ?: 0} items.")
            rebuildFlatList(structuredItems)
        }

        if (viewModel.bibleNavItems.value == null) {
            Log.d(TAG, "onViewCreated: bibleNavItems is null, calling loadNavigationData().")
            viewModel.loadNavigationData()
        }
    }

    private fun setupRecyclerView() {
        Log.d(TAG, "setupRecyclerView: Initializing adapter and layout manager.")
        navAdapter = BibleNavAdapter(emptyList(), this)
        val gridLayoutManager =
            GridLayoutManager(context, CHAPTER_GRID_COLUMNS)
        gridLayoutManager.spanSizeLookup = object : GridLayoutManager.SpanSizeLookup() {
            override fun getSpanSize(position: Int): Int {
                if (navAdapter.itemCount == 0 || position >= navAdapter.itemCount || position < 0) {
                    return CHAPTER_GRID_COLUMNS
                }
                return when (navAdapter.getItemViewType(position)) {
                    BibleNavAdapter.TYPE_CHAPTER -> 1
                    else -> CHAPTER_GRID_COLUMNS
                }
            }
        }
        binding.recyclerViewBibleNav.apply {
            layoutManager = gridLayoutManager
            adapter = navAdapter
        }
    }

    private fun rebuildFlatList(structuredItems: List<BibleNavItem>?) {
        Log.d(TAG, "rebuildFlatList: Starting to rebuild flat list.")
        currentFlatList.clear()
        structuredItems?.forEach { item ->
            currentFlatList.add(item) // Add testament
            if (item is BibleNavItem.Testament && item.isExpanded) {
                item.books.forEach { book ->
                    currentFlatList.add(book) // Add book
                    if (book.isExpanded) {
                        for (i in 1..book.chapterCount) {
                            val chapter = BibleNavItem.Chapter(
                                book.bookId,
                                i,
                                verseCount = fetchVerseCount(book.bookId, i)
                            )
                            currentFlatList.add(chapter)
                            if (chapter.isExpanded) {
                                for (v in 1..chapter.verseCount) {
                                    currentFlatList.add(BibleNavItem.VerseNumber(book.bookId, i, v))
                                }
                            }
                        }
                    }
                }
            }
        }
        Log.d(TAG, "rebuildFlatList: Rebuilt list has ${currentFlatList.size} items. Updating adapter.")
        navAdapter.updateData(ArrayList(currentFlatList))
    }

    // This is a placeholder. In a real app, this would be an async call to the ViewModel.
    private fun fetchVerseCount(bookId: Int, chapterNum: Int): Int = 20

    override fun onTestamentClick(testament: BibleNavItem.Testament, position: Int) {
        Log.d(TAG, "onTestamentClick: Testament '${testament.displayName}' clicked.")
        testament.isExpanded = !testament.isExpanded
        rebuildFlatList(viewModel.bibleNavItems.value)
    }

    override fun onBookClick(book: BibleNavItem.Book, position: Int) {
        Log.d(TAG, "onBookClick: Book '${book.displayName}' clicked.")
        book.isExpanded = !book.isExpanded
        rebuildFlatList(viewModel.bibleNavItems.value)
    }

    override fun onChapterClick(chapter: BibleNavItem.Chapter, position: Int) {
        Log.d(TAG, "onChapterClick: Chapter ${chapter.chapterNumber} of book ${chapter.bookId} clicked.")
        val action = BibleNavigationFragmentDirections.actionBibleNavigationFragmentToChapterDisplayFragment(
            bookId = chapter.bookId,
            chapterNumber = chapter.chapterNumber,
            languageToPlay = null // Pass null as we are not auto-playing from here
        )
        findNavController().navigate(action)
    }

    override fun onVerseNumberClick(verseNumber: BibleNavItem.VerseNumber) {
        Toast.makeText(
            context,
            "Verse Clicked: ${verseNumber.bookId}, Ch ${verseNumber.chapterNumber}, V ${verseNumber.verseNum}",
            Toast.LENGTH_SHORT
        ).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        Log.d(TAG, "onDestroyView: View is being destroyed.")
        _binding = null
    }
}
