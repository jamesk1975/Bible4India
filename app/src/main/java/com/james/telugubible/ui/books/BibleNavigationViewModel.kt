package com.james.telugubible.ui.books

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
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
    private val repository: BibleRepository
) : AndroidViewModel(application) {

    private val _bibleNavItems = MutableLiveData<List<BibleNavItem>>()
    val bibleNavItems: LiveData<List<BibleNavItem>> = _bibleNavItems

    fun loadNavigationData() {
        viewModelScope.launch {
            val oldTestamentBooks = (1..39).map { bookId ->
                BibleNavItem.Book(
                    bookId = bookId,
                    displayName = getBookName(bookId),
                    testamentId = "ot",
                    chapterCount = repository.getChapterCount(bookId)
                )
            }
            val newTestamentBooks = (40..66).map { bookId ->
                BibleNavItem.Book(
                    bookId = bookId,
                    displayName = getBookName(bookId),
                    testamentId = "nt",
                    chapterCount = repository.getChapterCount(bookId)
                )
            }

            val items = listOf(
                BibleNavItem.Testament(
                    id = "ot",
                    displayName = getApplication<Application>().getString(R.string.bible_section_old_testament),
                    books = oldTestamentBooks
                ),
                BibleNavItem.Testament(
                    id = "nt",
                    displayName = getApplication<Application>().getString(R.string.bible_section_new_testament),
                    books = newTestamentBooks
                )
            )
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
