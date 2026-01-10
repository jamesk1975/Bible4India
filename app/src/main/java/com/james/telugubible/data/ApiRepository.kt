package com.james.telugubible.data

import android.text.Html
import android.util.Log
import com.james.telugubible.Language
import com.james.telugubible.TeluguBibleApp
import com.james.telugubible.data.network.BibleApiService
import com.james.telugubible.data.network.BibleVerse
import com.james.telugubible.utils.BookAbbreviationUtil
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ApiRepository @Inject constructor(
    private val bibleApiService: BibleApiService
) {
    private val TAG = "ApiRepository"
    private val API_KEY = "kiUB-_eiFunK4FezsVkJY"

    suspend fun search(query: String, language: Language): List<BibleVerse> {
        val bibleId = language.bibleId
        if (bibleId == null) {
            Log.e(TAG, "Search failed: bibleId for language ${language.name} is null.")
            return emptyList()
        }

        Log.d(TAG, "Searching for '$query' in ${language.name} with bibleId: $bibleId")
        return try {
            val response = bibleApiService.search(API_KEY, bibleId, query)
            Log.d(TAG, "Search successful, found ${response.data.verses.size} verses.")
            response.data.verses
        } catch (e: Exception) {
            Log.e(TAG, "Failed to perform search for ${language.name}", e)
            emptyList()
        }
    }

    suspend fun getVerseById(language: Language, verseId: String): BibleVerse? {
        val bibleId = language.bibleId ?: return null
        Log.d(TAG, "Fetching verse '$verseId' for ${language.name} from API...")
        return try {
            val response = bibleApiService.getVerse(API_KEY, bibleId, verseId)
            BibleVerse(response.data.id, response.data.reference, Html.fromHtml(response.data.content, Html.FROM_HTML_MODE_LEGACY).toString().trim())
        } catch (e: Exception) {
            Log.e(TAG, "Failed to fetch verse from API for ${language.name}", e)
            null
        }
    }

    suspend fun getVerseOfTheDay(language: Language): Verse? {
        val bibleId = language.bibleId ?: return null
        Log.d(TAG, "[DEBUG] Fetching VOTD for ${language.name} from API...")
        return try {
            val verseId = TeluguBibleApp.verseOfTheDayReferences.random()
            val response = bibleApiService.getVerse(API_KEY, bibleId = bibleId, verseId = verseId)
            val cleanText = Html.fromHtml(response.data.content, Html.FROM_HTML_MODE_LEGACY).toString().trim()

            val parts = verseId.split(".")
            val bookAbbr = parts[0]
            val chapter = parts[1].toIntOrNull() ?: 0
            val verseNumber = parts[2].toIntOrNull() ?: 0
            
            Log.d(TAG, "[DEBUG] VOTD API returned bookAbbr: $bookAbbr. App language is ${TeluguBibleApp.selectedLanguage.name}")
            Log.d(TAG, "[DEBUG] Searching for '$bookAbbr' in bibleBooks: ${TeluguBibleApp.bibleBooks.joinToString()}")
            
            val bookId = TeluguBibleApp.bibleBooks.indexOfFirst { it.equals(bookAbbr, ignoreCase = true) } + 1
            Log.d(TAG, "[DEBUG] Calculated bookId: $bookId")

            Verse(id = 0, bookId = bookId, chapter = chapter, verseNumber = verseNumber, text = cleanText)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to fetch VOTD from API for ${language.name}", e)
            Verse(id = -1, bookId = 0, chapter = 0, verseNumber = 0, text = "Could not load Verse of the Day.")
        }
    }

    suspend fun getChapterContent(language: Language, bookAbbr: String, chapter: Int): List<Verse> {
        val bibleId = language.bibleId ?: return emptyList()
        val chapterId = "$bookAbbr.$chapter"

        Log.d(TAG, "Fetching chapter for ${language.name} from API: $chapterId")
        return try {
            val response = bibleApiService.getChapter(
                apiKey = API_KEY,
                bibleId = bibleId,
                chapterId = chapterId
            )
            parseChapterHtmlToVerses(response.data.content, chapter)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to fetch chapter from API for ${language.name}", e)
            listOf(Verse(id = -1, bookId = 0, chapter = 0, verseNumber = 0, text = "Could not load chapter. Please check internet connection."))
        }
    }

    suspend fun getAudioChapterUrl(language: Language, bookAbbr: String, chapter: Int): String? {
        val audioBibleId = language.audioBibleId ?: return null
        val chapterId = "$bookAbbr.$chapter"

        Log.d(TAG, "[DEBUG] Requesting audio URL with bibleId: $audioBibleId, chapterId: $chapterId")
        
        return try {
            val response = bibleApiService.getAudioChapter(
                apiKey = API_KEY,
                bibleId = audioBibleId,
                chapterId = chapterId
            )
            Log.d(TAG, "[DEBUG] Audio URL received: ${response.data.resourceUrl}")
            response.data.resourceUrl
        } catch (e: Exception) {
            Log.e(TAG, "Failed to fetch audio chapter URL from API for ${language.name}", e)
            null
        }
    }

    private fun parseChapterHtmlToVerses(htmlContent: String, chapter: Int): List<Verse> {
        val verses = mutableListOf<Verse>()
        val verseRegex = Regex("<span[^>]*?class=\"v\"[^>]*?>(\\d+)<\\/span>\\s*(.*?)(?=<span[^>]*?class=\"v\"|S=)")
        verseRegex.findAll(htmlContent).forEach { matchResult ->
            val verseNumber = matchResult.groupValues[1].toIntOrNull() ?: 0
            val verseTextHtml = matchResult.groupValues[2]
            val cleanText = Html.fromHtml(verseTextHtml, Html.FROM_HTML_MODE_LEGACY).toString().trim()

            if (cleanText.isNotEmpty()) {
                verses.add(
                    Verse(
                        id = verseNumber, 
                        bookId = 0, 
                        chapter = chapter,
                        verseNumber = verseNumber,
                        text = cleanText
                    )
                )
            }
        }
        return verses
    }
}
