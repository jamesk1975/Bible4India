package com.james.telugubible.ui.books

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.james.telugubible.data.ApiRepository
import com.james.telugubible.data.BibleRepository

class ChapterDisplayViewModelFactory(
    private val application: Application,
    private val localRepository: BibleRepository,
    private val apiRepository: ApiRepository,
    private val bookId: Int,
    private val chapterNumber: Int
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ChapterDisplayViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ChapterDisplayViewModel(application, localRepository, apiRepository, bookId, chapterNumber) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
