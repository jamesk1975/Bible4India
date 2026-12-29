package com.james.telugubible.ui.books

import android.app.Application
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.james.telugubible.Language
import com.james.telugubible.TeluguBibleApp
import com.james.telugubible.data.ApiRepository
import com.james.telugubible.data.BibleRepository
import com.james.telugubible.data.Verse
import com.james.telugubible.data.account.AccountRepository
import com.james.telugubible.utils.AudioPlayerManager
import com.james.telugubible.utils.BookAbbreviationUtil
import com.james.telugubible.utils.Event
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import javax.inject.Inject

// The data class for a verse that is ready for display
data class DisplayVerse(
    val verseNumber: Int,
    val englishText: String,
    val primaryText: String,
    val highlightColorHex: String? = null,
    val hasNote: Boolean = false
)

// A data class to hold the arguments for navigating to the next chapter
data class NextChapterNavArgs(
    val bookId: Int,
    val chapterNumber: Int,
    val autoPlay: Boolean,
    val languageToPlay: String? // Changed to String
)


@HiltViewModel
class ChapterDisplayViewModel @Inject constructor(
    private val application: Application,
    private val localRepository: BibleRepository,
    private val apiRepository: ApiRepository,
    private val accountRepository: AccountRepository,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    val bookId: Int = savedStateHandle.get<Int>("bookId")!!
    val chapterNumber: Int = savedStateHandle.get<Int>("chapterNumber")!!
    private val autoPlay: Boolean = savedStateHandle.get<Boolean>("autoPlay") ?: false
    // Read the language name as a String and convert it to a Language enum
    private val languageToPlay: Language? = savedStateHandle.get<String>("languageToPlay")?.let { Language.valueOf(it) }

    private val _displayVerses = MutableLiveData<List<DisplayVerse>?>()
    val displayVerses: LiveData<List<DisplayVerse>?> = _displayVerses

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    private val _bookName = MutableLiveData<String?>()
    val bookName: LiveData<String?> = _bookName

    private val audioPlayerManager = AudioPlayerManager()
    val playerState: LiveData<AudioPlayerManager.PlayerState> = audioPlayerManager.playerState

    private val _currentlyPlayingLanguage = MutableLiveData<Language?>()
    val currentlyPlayingLanguage: LiveData<Language?> = _currentlyPlayingLanguage

    private val _navigationEvent = MutableLiveData<Event<NextChapterNavArgs>>()
    val navigationEvent: LiveData<Event<NextChapterNavArgs>> = _navigationEvent

    init {
        loadBookName()
        loadChapterVerses()
        setupAudioCompletionListener()

        if (autoPlay) {
            // Use the parsed language enum, or default to the app's selected language
            playAudioForLanguage(languageToPlay ?: TeluguBibleApp.selectedLanguage)
        }
    }

    private fun setupAudioCompletionListener() {
        audioPlayerManager.playbackCompleted.observeForever {
            it.getContentIfNotHandled()?.let {
                goToNextChapter(shouldAutoPlay = true)
            }
        }
    }

    private fun loadBookName() {
        viewModelScope.launch {
            val books = TeluguBibleApp.bibleBooks
            val fetchedBookName = if (bookId > 0 && bookId <= books.size) books[bookId - 1] else "Unknown Book"
            _bookName.postValue(fetchedBookName)
        }
    }

    fun loadChapterVerses() {
        _isLoading.value = true
        _error.value = null
        viewModelScope.launch {
            try {
                val bookAbbr = BookAbbreviationUtil.getAbbreviation(bookId)
                val selectedLanguage = TeluguBibleApp.selectedLanguage

                val primaryVerses: List<Verse>?
                val englishVerses: List<Verse>?

                if (selectedLanguage == Language.ENGLISH) {
                    primaryVerses = apiRepository.getChapterContent(Language.ENGLISH, bookAbbr, chapterNumber)
                    englishVerses = primaryVerses // They are the same
                } else {
                    val primaryDeferred = async {
                        if (selectedLanguage == Language.TELUGU) {
                            localRepository.getVersesForChapter(bookId, chapterNumber)
                        } else {
                            apiRepository.getChapterContent(selectedLanguage, bookAbbr, chapterNumber)
                        }
                    }
                    val englishDeferred = async {
                        apiRepository.getChapterContent(Language.ENGLISH, bookAbbr, chapterNumber)
                    }
                    primaryVerses = primaryDeferred.await()
                    englishVerses = englishDeferred.await()
                }

                val userHighlights = accountRepository.getHighlights()
                    .filter { it.bookId == bookId && it.chapterNumber == chapterNumber }
                    .associate { it.verseNumber to it.colorHex }

                val userNotes = accountRepository.getNotes()
                    .filter { it.bookId == bookId && it.chapterNumber == chapterNumber }
                    .map { it.verseNumber }
                    .toSet()

                val displayList = mergeVerseLists(englishVerses, primaryVerses, selectedLanguage, userHighlights, userNotes)
                _displayVerses.postValue(displayList)

                if (displayList.isNullOrEmpty()) {
                    _error.postValue("No content available for this chapter.")
                }

            } catch (e: Exception) {
                _error.postValue("Error loading chapter: ${e.message}")
                _displayVerses.postValue(emptyList())
            } finally {
                _isLoading.postValue(false)
            }
        }
    }

    fun playAudioForLanguage(language: Language) {
        if (currentlyPlayingLanguage.value == language && playerState.value != AudioPlayerManager.PlayerState.IDLE) {
            togglePlayPause()
        } else {
            viewModelScope.launch {
                val bookAbbr = BookAbbreviationUtil.getAbbreviation(bookId)
                val audioUrl = apiRepository.getAudioChapterUrl(language, bookAbbr, chapterNumber)
                if (audioUrl != null) {
                    audioPlayerManager.play(audioUrl)
                    _currentlyPlayingLanguage.postValue(language)
                } else {
                    _error.postValue("Audio not available for this chapter.")
                }
            }
        }
    }

    fun goToNextChapter(shouldAutoPlay: Boolean = false) {
        viewModelScope.launch {
            val languageToContinue = if (shouldAutoPlay) currentlyPlayingLanguage.value?.name else null
            val currentChapterCount = localRepository.getChapterCount(bookId)
            if (chapterNumber < currentChapterCount) {
                _navigationEvent.postValue(Event(NextChapterNavArgs(bookId, chapterNumber + 1, shouldAutoPlay, languageToContinue)))
            } else if (bookId < 66) {
                _navigationEvent.postValue(Event(NextChapterNavArgs(bookId + 1, 1, shouldAutoPlay, languageToContinue)))
            }
        }
    }

    fun goToPreviousChapter() {
        viewModelScope.launch {
            if (chapterNumber > 1) {
                _navigationEvent.postValue(Event(NextChapterNavArgs(bookId, chapterNumber - 1, false, null)))
            } else if (bookId > 1) {
                val previousBookChapterCount = localRepository.getChapterCount(bookId - 1)
                _navigationEvent.postValue(Event(NextChapterNavArgs(bookId - 1, previousBookChapterCount, false, null)))
            }
        }
    }

    fun togglePlayPause() {
        audioPlayerManager.togglePlayPause()
    }

    private fun mergeVerseLists(
        english: List<Verse>?,
        primary: List<Verse>?,
        selectedLanguage: Language,
        highlightsMap: Map<Int, String>,
        notesSet: Set<Int>
    ): List<DisplayVerse> {
        if (selectedLanguage == Language.ENGLISH) {
            return english?.map { DisplayVerse(it.verseNumber, it.text, "", highlightsMap[it.verseNumber], notesSet.contains(it.verseNumber)) } ?: emptyList()
        }

        val primaryMap = primary?.associateBy { it.verseNumber } ?: emptyMap()
        val englishMap = english?.associateBy { it.verseNumber } ?: emptyMap()

        val allVerseNumbers = (primaryMap.keys + englishMap.keys).sorted().distinct()

        return allVerseNumbers.map { verseNum ->
            DisplayVerse(
                verseNumber = verseNum,
                englishText = englishMap[verseNum]?.text ?: "",
                primaryText = primaryMap[verseNum]?.text ?: "",
                highlightColorHex = highlightsMap[verseNum],
                hasNote = notesSet.contains(verseNum)
            )
        }
    }

    override fun onCleared() {
        super.onCleared()
        audioPlayerManager.release()
    }
}
