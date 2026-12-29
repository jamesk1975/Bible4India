package com.james.telugubible.data.account

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface UserDataDao {

    // --- User Account Operations ---
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertUser(user: UserAccount): Long

    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun getUserByEmail(email: String): UserAccount?

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    suspend fun getUserById(id: Long): UserAccount?

    // --- Highlights ---
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHighlight(highlight: UserHighlight): Long

    @Query("DELETE FROM user_highlights WHERE userId = :userId AND bookId = :bookId AND chapterNumber = :chapterNumber AND verseNumber = :verseNumber")
    suspend fun deleteHighlight(userId: Long, bookId: Int, chapterNumber: Int, verseNumber: Int)

    @Query("SELECT * FROM user_highlights WHERE userId = :userId ORDER BY timestamp DESC")
    suspend fun getHighlightsForUser(userId: Long): List<UserHighlight>

    // --- Notes ---
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: UserNote): Long

    @Query("DELETE FROM user_notes WHERE id = :noteId AND userId = :userId")
    suspend fun deleteNote(noteId: Long, userId: Long)

    @Query("SELECT * FROM user_notes WHERE userId = :userId ORDER BY timestamp DESC")
    suspend fun getNotesForUser(userId: Long): List<UserNote>

    // --- Bookmarks ---
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmark(bookmark: UserBookmark): Long

    @Query("DELETE FROM user_bookmarks WHERE userId = :userId AND bookId = :bookId AND chapterNumber = :chapterNumber AND verseNumber = :verseNumber")
    suspend fun deleteBookmark(userId: Long, bookId: Int, chapterNumber: Int, verseNumber: Int)

    @Query("SELECT * FROM user_bookmarks WHERE userId = :userId ORDER BY timestamp DESC")
    suspend fun getBookmarksForUser(userId: Long): List<UserBookmark>
}
