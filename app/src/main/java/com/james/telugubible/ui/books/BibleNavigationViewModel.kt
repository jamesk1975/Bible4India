package com.james.telugubible.ui.books

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.james.telugubible.R
import com.james.telugubible.TeluguBibleApp
import com.james.telugubible.data.BibleRepository
import com.james.telugubible.models.BibleNavItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class BibleNavigationViewModel @Inject constructor(
    application: Application,
    private val repository: BibleRepository,
    private val savedStateHandle: SavedStateHandle
) : AndroidViewModel(application) {

    private val _bibleNavItems = MutableLiveData<List<BibleNavItem>>()
    val bibleNavItems: LiveData<List<BibleNavItem>> = _bibleNavItems

    private val TAG = "BibleNavViewModel"

    fun loadNavigationData() {
        val bookIdToOpen = savedStateHandle.get<Int>("bookIdToOpen") ?: -1
        Log.d(TAG, "loadNavigationData: Starting to load data. bookIdToOpen: $bookIdToOpen")

        viewModelScope.launch {
            Log.d(TAG, "loadNavigationData: Inside viewModelScope.launch")
            val chapterInfoList = repository.getAllBookChapterInfo()
            Log.d(TAG, "loadNavigationData: Fetched ${chapterInfoList.size} items from repository.")
            val chapterInfoMap = chapterInfoList.associateBy({ it.bookId }, { it.chapterCount })

            val oldTestamentBooks = (1..39).map { bookId ->
                BibleNavItem.Book(
                    bookId = bookId,
                    displayName = getBookName(bookId),
                    testamentId = "ot",
                    chapterCount = chapterInfoMap[bookId] ?: 0,
                    isExpanded = bookId == bookIdToOpen
                )
            }
            val newTestamentBooks = (40..66).map { bookId ->
                BibleNavItem.Book(
                    bookId = bookId,
                    displayName = getBookName(bookId),
                    testamentId = "nt",
                    chapterCount = chapterInfoMap[bookId] ?: 0,
                    isExpanded = bookId == bookIdToOpen
                )
            }

            val items = listOf(
                BibleNavItem.Testament(
                    id = "ot",
                    displayName = getApplication<Application>().getString(R.string.bible_section_old_testament),
                    books = oldTestamentBooks,
                    isExpanded = bookIdToOpen in 1..39
                ),
                BibleNavItem.Testament(
                    id = "nt",
                    displayName = getApplication<Application>().getString(R.string.bible_section_new_testament),
                    books = newTestamentBooks,
                    isExpanded = bookIdToOpen in 40..66
                )
            )
            Log.d(TAG, "loadNavigationData: Posting ${items.size} testament items to LiveData.")
            _bibleNavItems.value = items
        }
    }

    private fun getBookName(bookId: Int): String {
        val books = TeluguBibleApp.bibleBooks
        return if (bookId > 0 && bookId <= books.size) {
            books[bookId - 1]
        } else {
            "Unknown Book"
        }
    }
}
