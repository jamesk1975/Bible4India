package com.james.telugubible.utils

object ReadingPlanParser {

    // A simple approach to map book names to book IDs. This should be made more robust.
    private val bookNameToIdMap = mapOf(
        "Genesis" to 1, "Exodus" to 2, "Leviticus" to 3, "Numbers" to 4,
        "Deuteronomy" to 5, "Joshua" to 6, "Judges" to 7, "Ruth" to 8,
        "1 Samuel" to 9, "2 Samuel" to 10, "1 Kings" to 11, "2 Kings" to 12,
        "1 Chronicles" to 13, "2 Chronicles" to 14, "Ezra" to 15, "Nehemiah" to 16,
        "Esther" to 17, "Job" to 18, "Psalms" to 19, "Proverbs" to 20,
        "Ecclesiastes" to 21, "Song of Solomon" to 22, "Isaiah" to 23, "Jeremiah" to 24,
        "Lamentations" to 25, "Ezekiel" to 26, "Daniel" to 27, "Hosea" to 28,
        "Joel" to 29, "Amos" to 30, "Obadiah" to 31, "Jonah" to 32, "Micah" to 33,
        "Nahum" to 34, "Habakkuk" to 35, "Zephaniah" to 36, "Haggai" to 37,
        "Zechariah" to 38, "Malachi" to 39, "Matthew" to 40, "Mark" to 41,
        "Luke" to 42, "John" to 43, "Acts" to 44, "Romans" to 45, "1 Corinthians" to 46,
        "2 Corinthians" to 47, "Galatians" to 48, "Ephesians" to 49, "Philippians" to 50,
        "Colossians" to 51, "1 Thessalonians" to 52, "2 Thessalonians" to 53,
        "1 Timothy" to 54, "2 Timothy" to 55, "Titus" to 56, "Philemon" to 57,
        "Hebrews" to 58, "James" to 59, "1 Peter" to 60, "2 Peter" to 61,
        "1 John" to 62, "2 John" to 63, "3 John" to 64, "Jude" to 65, "Revelation" to 66
    )

    fun parseReading(reading: String): Pair<Int, Int>? {
        val parts = reading.split(" ")
        if (parts.size < 2) return null

        // Find the start of the parenthesis to correctly extract the English book name
        val openParenIndex = reading.indexOf('(')
        val bookName = if (openParenIndex != -1) {
            reading.substring(0, openParenIndex).trim()
        } else {
            // Fallback for strings without parenthesis (like the original json data)
            parts.dropLast(1).joinToString(" ")
        }

        val chapter = parts.last().toIntOrNull() ?: return null
        val bookId = bookNameToIdMap[bookName] ?: return null

        return Pair(bookId, chapter)
    }
}
