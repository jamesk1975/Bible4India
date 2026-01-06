package com.james.telugubible.models

// In a new file, e.g., BibleNavigationModels.kt

// Represents an item in your expandable list
sealed class BibleNavItem {
    data class Testament(
        val id: String, // e.g., "ot" or "nt"
        val displayName: String,
        var isExpanded: Boolean = false,
        val books: List<Book>
    ) : BibleNavItem()

    data class Book(
        val bookId: Int, // Your existing database book ID
        val displayName: String, // Telugu book name
        val testamentId: String, // "ot" or "nt"
        var isExpanded: Boolean = false,
        val chapterCount: Int // You'll need this from your DB or a known source
        // No need to store all chapters here initially for performance; fetch them on demand or store only numbers
    ) : BibleNavItem()

    data class Chapter(
        val bookId: Int,
        val chapterNumber: Int,
        var isExpanded: Boolean = false,
        val verseCount: Int // You'll need this from your DB or a known source
    ) : BibleNavItem()

    data class VerseNumber(
        val bookId: Int,
        val chapterNumber: Int,
        val verseNum: Int
    ) : BibleNavItem()

    // Add a simple type for the main "Bible" header if it's part of the same RecyclerView
    data class Header(val title: String) : BibleNavItem()
}