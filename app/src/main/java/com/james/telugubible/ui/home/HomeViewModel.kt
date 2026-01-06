package com.james.telugubible.ui.home

import android.app.Application
import android.content.Context
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.james.telugubible.Language
import com.james.telugubible.TeluguBibleApp
import com.james.telugubible.data.ApiRepository
import com.james.telugubible.data.AppDatabase
import com.james.telugubible.data.BibleRepository
import com.james.telugubible.data.Verse
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    application: Application,
    private val apiRepository: ApiRepository
) : AndroidViewModel(application) {

    private val localRepository: BibleRepository by lazy {
        val verseDao = AppDatabase.getDatabase(getApplication()).verseDao()
        BibleRepository(verseDao)
    }

    interface VerseCallback {
        fun onVerseLoaded(verse: Verse?)
        fun onError(e: Exception?)
    }

    fun fetchVerseOfTheDayAsync(callback: VerseCallback?): Job {
        Log.d(TAG, "fetchVerseOfTheDayAsync called.")
        return viewModelScope.launch {
            try {
                val prefs = getApplication<Application>().getSharedPreferences("votd_cache", Context.MODE_PRIVATE)
                val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                val todayDateString = dateFormat.format(Date())
                val savedDate = prefs.getString("votd_date", null)

                if (savedDate == todayDateString) {
                    val savedText = prefs.getString("votd_text", null)
                    val savedBookId = prefs.getInt("votd_book_id", -1)
                    val savedChapter = prefs.getInt("votd_chapter", -1)
                    val savedVerseNum = prefs.getInt("votd_verse_num", -1)

                    if (savedText != null && savedBookId != -1) {
                        val cachedVerse = Verse(0, savedBookId, savedChapter, savedVerseNum, savedText)
                        withContext(Dispatchers.Main) {
                            callback?.onVerseLoaded(cachedVerse)
                        }
                        return@launch // Exit early if we have a cached verse for today
                    }
                }

                // No valid cache, so fetch a new verse
                val verse: Verse? = withContext(Dispatchers.IO) {
                    when (TeluguBibleApp.selectedLanguage) {
                        Language.TELUGU -> localRepository.getRandomVerseEfficiently()
                        else -> apiRepository.getVerseOfTheDay(TeluguBibleApp.selectedLanguage)
                    }
                }

                // Save the newly fetched verse
                if (verse != null) {
                    with(prefs.edit()) {
                        putString("votd_date", todayDateString)
                        putString("votd_text", verse.text)
                        putInt("votd_book_id", verse.bookId)
                        putInt("votd_chapter", verse.chapter)
                        putInt("votd_verse_num", verse.verseNumber)
                        apply()
                    }
                }

                withContext(Dispatchers.Main) {
                    callback?.onVerseLoaded(verse)
                }
            } catch (e: Exception) {
                Log.e(TAG, "Exception in fetchVerseOfTheDayAsync", e)
                withContext(Dispatchers.Main) {
                    callback?.onError(e)
                }
            }
        }
    }

    companion object {
        private const val TAG = "HomeViewModel_KT"
    }
}
