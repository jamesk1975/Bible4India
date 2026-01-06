package com.james.telugubible.ui.books

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels // <-- IMPORTANT: Use this import
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import com.james.telugubible.databinding.FragmentBibleNavigationBinding
import com.james.telugubible.models.BibleNavItem
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class BibleNavigationFragment : Fragment(), BibleNavAdapter.OnBibleNavItemClickListener {

    private var _binding: FragmentBibleNavigationBinding? = null
    private val binding get() = _binding!!

    // ================== THE FIX START ==================
    // Use the "by viewModels()" delegate. Because the fragment is an @AndroidEntryPoint,
    // Hilt will automatically create the ViewModel and all its dependencies.
    private val viewModel: BibleNavigationViewModel by viewModels()
    // =================== THE FIX END ===================

    private lateinit var navAdapter: BibleNavAdapter
    private var currentFlatList: MutableList<BibleNavItem> = mutableListOf()
    private val CHAPTER_GRID_COLUMNS = 6
    private val TAG = "BibleNavigationFragment"

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentBibleNavigationBinding.inflate(inflater, container, false)
        // The manual ViewModelProvider line has been removed.
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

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

        viewModel.bibleNavItems.observe(viewLifecycleOwner) { structuredItems ->
            rebuildFlatList(structuredItems)
        }

        if (viewModel.bibleNavItems.value == null) {
            viewModel.loadNavigationData()
        }
    }

    private fun rebuildFlatList(structuredItems: List<BibleNavItem>?) {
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
        navAdapter.updateData(ArrayList(currentFlatList))
    }

    // This is a placeholder. In a real app, this would be an async call to the ViewModel.
    private fun fetchVerseCount(bookId: Int, chapterNum: Int): Int = 20

    override fun onTestamentClick(testament: BibleNavItem.Testament, position: Int) {
        testament.isExpanded = !testament.isExpanded
        rebuildFlatList(viewModel.bibleNavItems.value)
    }

    override fun onBookClick(book: BibleNavItem.Book, position: Int) {
        book.isExpanded = !book.isExpanded
        rebuildFlatList(viewModel.bibleNavItems.value)
    }

    override fun onChapterClick(chapter: BibleNavItem.Chapter, position: Int) {
        val action = BibleNavigationFragmentDirections.actionBibleNavigationFragmentToChapterDisplayFragment(
            bookId = chapter.bookId,
            chapterNumber = chapter.chapterNumber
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
        _binding = null
    }
}
