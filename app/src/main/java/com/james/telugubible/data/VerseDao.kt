package com.james.telugubible.data

import androidx.room.Dao
import androidx.room.Query

@Dao
interface VerseDao {
    @Query("SELECT * FROM verses WHERE book = :bookNumber AND chapter = :chapterNumber AND verse = :verseNumber LIMIT 1")
    suspend fun getVerse(bookNumber: Int, chapterNumber: Int, verseNumber: Int): Verse?

    @Query("SELECT DISTINCT book FROM verses WHERE book BETWEEN 1 AND 39 ORDER BY book ASC")
    suspend fun getOldTestamentBookNumbers(): List<Int>

    @Query("SELECT DISTINCT book FROM verses WHERE book BETWEEN 40 AND 66 ORDER BY book ASC")
    suspend fun getNewTestamentBookNumbers(): List<Int>

    @Query("SELECT DISTINCT chapter FROM verses WHERE book = :bookNumber ORDER BY chapter ASC")
    suspend fun getChaptersForBook(bookNumber: Int): List<Int>

    @Query("SELECT * FROM verses WHERE book = :bookNumber AND chapter = :chapterNumber ORDER BY verse ASC")
    suspend fun getVersesForChapter(bookNumber: Int, chapterNumber: Int): List<Verse>

    @Query("SELECT * FROM verses WHERE LOWER(text) LIKE '%' || LOWER(:searchText) || '%'")
    suspend fun searchVerses(searchText: String): List<Verse>

//    @Query("SELECT * FROM verses ORDER BY RANDOM() LIMIT 1")
//    suspend fun getRandomVerse(): Verse?


    @Query("SELECT MAX(rowid) FROM verses")
    suspend fun getMaxRowId(): Long? // Or Int? if rowid fits in Int

    @Query("SELECT MIN(rowid) FROM verses")
    suspend fun getMinRowId(): Long? // Or Int? if rowid fits in Int

    // Get a verse at a specific rowid or the next available one
    @Query("SELECT * FROM verses WHERE rowid >= :randomRowId ORDER BY rowid ASC LIMIT 1")
    suspend fun getVerseByRandomRowId(randomRowId: Long): Verse?

    @Query("SELECT COUNT(*) FROM verses")
    suspend fun getCountForTest(): Int // Simple count

    @Query("SELECT * FROM verses LIMIT 1")
    suspend fun getAnySingleVerseForTest(): Verse? // Get literally any verse

    @Query("SELECT COUNT(DISTINCT chapter) FROM verses where book = :bookId")
    suspend fun getChapterCount(bookId: Int): Int

    @Query("SELECT COUNT(*) FROM verses WHERE book = :bookId AND chapter = :chapterNum")
    suspend fun getVerseCount(bookId: Int, chapterNum: Int): Int

    @Query("SELECT book as bookId, COUNT(DISTINCT chapter) as chapterCount FROM verses GROUP BY book")
    suspend fun getAllBookChapterInfo(): List<BookChapterInfo>

}