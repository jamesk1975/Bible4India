package com.james.telugubible.data

import com.james.telugubible.Language
import com.james.telugubible.TeluguBibleApp
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BibleRepository @Inject constructor(private val verseDao: VerseDao) {

    suspend fun getRandomVerseEfficiently(): Verse? {
        if (TeluguBibleApp.selectedLanguage != Language.TELUGU) {
            return null
        }
        val minId = verseDao.getMinRowId() ?: return null
        val maxId = verseDao.getMaxRowId() ?: return null
        if (minId > maxId) return null
        val randomId = (minId..maxId).random()
        return verseDao.getVerseByRandomRowId(randomId)
    }

    suspend fun getChapterCount(bookId: Int): Int {
        return verseDao.getChapterCount(bookId)
    }

    suspend fun getAllBookChapterInfo(): List<BookChapterInfo> {
        return verseDao.getAllBookChapterInfo()
    }

    suspend fun getVersesForChapter(bookId: Int, chapterNumber: Int): List<Verse> {
        return verseDao.getVersesForChapter(bookId, chapterNumber)
    }
}
