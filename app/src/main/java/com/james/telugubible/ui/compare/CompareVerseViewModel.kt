package com.james.telugubible.ui.compare

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.james.telugubible.Language
import com.james.telugubible.data.ApiRepository
import com.james.telugubible.data.network.BibleVerse
import com.james.telugubible.utils.BookAbbreviationUtil
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CompareVerseViewModel @Inject constructor(
    private val apiRepository: ApiRepository
) : ViewModel() {

    private val _comparisonResults = MutableLiveData<List<Pair<String, BibleVerse>>>()
    val comparisonResults: LiveData<List<Pair<String, BibleVerse>>> = _comparisonResults

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    fun loadVerseInAllLanguages(bookId: Int, chapterNumber: Int, verseNumber: Int) {
        // Get the language-independent book abbreviation (e.g., "JHN")
        val bookAbbr = BookAbbreviationUtil.getAbbreviation(bookId)
        if (bookAbbr.isEmpty()) {
            _isLoading.value = false
            return
        }

        val apiVerseId = "$bookAbbr.$chapterNumber.$verseNumber"

        viewModelScope.launch {
            _isLoading.value = true
            val results = mutableListOf<Pair<String, BibleVerse>>()
            val languagesToCompare = listOf(Language.ENGLISH, Language.TELUGU, Language.HINDI)

            for (language in languagesToCompare) {
                val verse = apiRepository.getVerseById(language, apiVerseId)
                if (verse != null) {
                    results.add(Pair(language.name, verse))
                }
            }
            _comparisonResults.value = results
            _isLoading.value = false
        }
    }
}
