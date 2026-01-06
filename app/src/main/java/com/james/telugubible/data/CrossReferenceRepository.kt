package com.james.telugubible.data

import com.james.telugubible.Language
import com.james.telugubible.TeluguBibleApp
import com.james.telugubible.data.network.BibleApiService
import com.james.telugubible.utils.BookAbbreviationUtil
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CrossReferenceRepository @Inject constructor(
    private val bibleApiService: BibleApiService
) {

    private val API_KEY = "kiUB-_eiFunK4FezsVkJY"

//    suspend fun getCrossReferences(bookId: Int, chapter: Int, verse: Int): List<CrossReference> {
//        val bookAbbr = BookAbbreviationUtil.getAbbreviation(bookId)
//        val verseId = "$bookAbbr.$chapter.$verse"
//        val bibleId = TeluguBibleApp.selectedLanguage.bibleId ?: return emptyList()
//
//        return try {
//            val response = bibleApiService.getVerse(API_KEY, bibleId, verseId)
//            // Map the network objects to the domain objects
//            response.data.crossReferences?.map { networkRef -> CrossReference(networkRef.reference) } ?: emptyList()
//        } catch (e: Exception) {
//            emptyList()
//        }
//    }
}
