package com.james.telugubible.ui.account

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.james.telugubible.TeluguBibleApp
import com.james.telugubible.data.account.AccountRepository
import com.james.telugubible.data.account.UserAccount
import com.james.telugubible.data.account.UserBookmark
import com.james.telugubible.data.account.UserHighlight
import com.james.telugubible.data.account.UserNote
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class SavedItem(
    open val bookId: Int,
    open val chapterNumber: Int,
    open val verseNumber: Int,
    open val timestamp: Long
) {
    data class HighlightItem(
        val highlight: UserHighlight,
        val referenceStr: String
    ) : SavedItem(highlight.bookId, highlight.chapterNumber, highlight.verseNumber, highlight.timestamp)

    data class NoteItem(
        val note: UserNote,
        val referenceStr: String
    ) : SavedItem(note.bookId, note.chapterNumber, note.verseNumber, note.timestamp)

    data class BookmarkItem(
        val bookmark: UserBookmark,
        val referenceStr: String
    ) : SavedItem(bookmark.bookId, bookmark.chapterNumber, bookmark.verseNumber, bookmark.timestamp)
}

@HiltViewModel
class AccountViewModel @Inject constructor(
    private val repository: AccountRepository
) : ViewModel() {

    val currentUser: StateFlow<UserAccount?> = repository.currentUser

    private val _savedItems = MutableLiveData<List<SavedItem>>()
    val savedItems: LiveData<List<SavedItem>> = _savedItems

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _authError = MutableLiveData<String?>()
    val authError: LiveData<String?> = _authError

    private val _authSuccess = MutableLiveData<Boolean>()
    val authSuccess: LiveData<Boolean> = _authSuccess

    var currentTab: Int = 0 // 0: Highlights, 1: Notes, 2: Bookmarks

    fun loadHighlights() {
        currentTab = 0
        viewModelScope.launch {
            _isLoading.value = true
            val books = TeluguBibleApp.bibleBooks
            fun formatRef(bookId: Int, chapter: Int, verse: Int): String {
                val bookName = if (bookId > 0 && bookId <= books.size) books[bookId - 1] else "Book $bookId"
                return "$bookName $chapter:$verse"
            }
            val items = repository.getHighlights().map { SavedItem.HighlightItem(it, formatRef(it.bookId, it.chapterNumber, it.verseNumber)) }
            _savedItems.postValue(items)
            _isLoading.postValue(false)
        }
    }

    fun loadNotes() {
        currentTab = 1
        viewModelScope.launch {
            _isLoading.value = true
            val books = TeluguBibleApp.bibleBooks
            fun formatRef(bookId: Int, chapter: Int, verse: Int): String {
                val bookName = if (bookId > 0 && bookId <= books.size) books[bookId - 1] else "Book $bookId"
                return "$bookName $chapter:$verse"
            }
            val items = repository.getNotes().map { SavedItem.NoteItem(it, formatRef(it.bookId, it.chapterNumber, it.verseNumber)) }
            _savedItems.postValue(items)
            _isLoading.postValue(false)
        }
    }

    fun loadBookmarks() {
        currentTab = 2
        viewModelScope.launch {
            _isLoading.value = true
            val books = TeluguBibleApp.bibleBooks
            fun formatRef(bookId: Int, chapter: Int, verse: Int): String {
                val bookName = if (bookId > 0 && bookId <= books.size) books[bookId - 1] else "Book $bookId"
                return "$bookName $chapter:$verse"
            }
            val items = repository.getBookmarks().map { SavedItem.BookmarkItem(it, formatRef(it.bookId, it.chapterNumber, it.verseNumber)) }
            _savedItems.postValue(items)
            _isLoading.postValue(false)
        }
    }

    fun deleteItem(item: SavedItem) {
        viewModelScope.launch {
            when (item) {
                is SavedItem.HighlightItem -> repository.removeHighlight(item.bookId, item.chapterNumber, item.verseNumber)
                is SavedItem.NoteItem -> repository.deleteNote(item.note.id)
                is SavedItem.BookmarkItem -> repository.removeBookmark(item.bookId, item.chapterNumber, item.verseNumber)
            }
            when (currentTab) {
                0 -> loadHighlights()
                1 -> loadNotes()
                2 -> loadBookmarks()
            }
        }
    }

    fun signIn(email: String, pass: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _authError.value = null
            val result = repository.signIn(email, pass)
            _isLoading.value = false
            if (result.isSuccess) {
                _authSuccess.value = true
            } else {
                _authError.value = result.exceptionOrNull()?.message ?: "Sign in failed"
            }
        }
    }

    fun signUp(name: String, email: String, pass: String, confirmPass: String) {
        if (pass != confirmPass) {
            _authError.value = "Passwords do not match."
            return
        }
        viewModelScope.launch {
            _isLoading.value = true
            _authError.value = null
            val result = repository.signUp(name, email, pass)
            _isLoading.value = false
            if (result.isSuccess) {
                _authSuccess.value = true
            } else {
                _authError.value = result.exceptionOrNull()?.message ?: "Sign up failed"
            }
        }
    }

    fun logout() {
        repository.logout()
        _savedItems.value = emptyList()
    }

    fun clearAuthEvents() {
        _authError.value = null
        _authSuccess.value = false
    }
}
