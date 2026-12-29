package com.james.telugubible.data.account

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "users",
    indices = [Index(value = ["email"], unique = true)]
)
data class UserAccount(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val email: String,
    val passwordHash: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "user_highlights",
    indices = [Index(value = ["userId", "bookId", "chapterNumber", "verseNumber"], unique = true)]
)
data class UserHighlight(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val userId: Long,
    val bookId: Int,
    val chapterNumber: Int,
    val verseNumber: Int,
    val colorHex: String = "#FFFFD54F",
    val verseText: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "user_notes",
    indices = [Index(value = ["userId", "bookId", "chapterNumber", "verseNumber"], unique = true)]
)
data class UserNote(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val userId: Long,
    val bookId: Int,
    val chapterNumber: Int,
    val verseNumber: Int,
    val noteText: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "user_bookmarks",
    indices = [Index(value = ["userId", "bookId", "chapterNumber", "verseNumber"], unique = true)]
)
data class UserBookmark(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val userId: Long,
    val bookId: Int,
    val chapterNumber: Int,
    val verseNumber: Int,
    val label: String = "",
    val verseText: String = "",
    val timestamp: Long = System.currentTimeMillis()
)
