package com.james.telugubible.utils

object ReadingPlanParser {

    // Map normalized lowercase, spaceless book names (and common plan aliases) to book IDs.
    private val bookNameToIdMap = mapOf(
        "genesis" to 1, "exodus" to 2, "leviticus" to 3, "numbers" to 4,
        "deuteronomy" to 5, "joshua" to 6, "judges" to 7, "ruth" to 8,
        "1samuel" to 9, "2samuel" to 10, "1kings" to 11, "2kings" to 12,
        "1chronicles" to 13, "2chronicles" to 14, "ezra" to 15, "nehemiah" to 16,
        "esther" to 17, "job" to 18, "psalms" to 19, "psalm" to 19, "proverbs" to 20,
        "ecclesiastes" to 21, "songofsolomon" to 22, "songofsongs" to 22, "isaiah" to 23,
        "jeremiah" to 24, "lamentations" to 25, "ezekiel" to 26, "daniel" to 27,
        "hosea" to 28, "joel" to 29, "amos" to 30, "obadiah" to 31, "jonah" to 32,
        "micah" to 33, "nahum" to 34, "habakkuk" to 35, "zephaniah" to 36,
        "haggai" to 37, "zechariah" to 38, "malachi" to 39, "matthew" to 40,
        "mark" to 41, "luke" to 42, "john" to 43, "acts" to 44, "romans" to 45,
        "1corinthians" to 46, "2corinthians" to 47, "galatians" to 48, "ephesians" to 49,
        "philippians" to 50, "colossians" to 51,
        "1thessalonians" to 52, "1thes" to 52, "2thessalonians" to 53, "2thes" to 53,
        "1timothy" to 54, "2timothy" to 55, "titus" to 56, "philemon" to 57,
        "hebrews" to 58, "james" to 59, "1peter" to 60, "2peter" to 61,
        "1john" to 62, "2john" to 63, "3john" to 64, "jude" to 65, "revelation" to 66
    )

    private val leadingChapterRegex = Regex("""^(\d+)""")

    fun parseReading(reading: String): Pair<Int, Int>? {
        val trimmed = reading.trim()
        val parts = trimmed.split(Regex("""\s+"""))
        if (parts.size < 2) return null

        // Preserve support for strings with localized book names in parentheses.
        val openParenIndex = trimmed.indexOf('(')
        val rawBookName = if (openParenIndex != -1) {
            trimmed.substring(0, openParenIndex).trim()
        } else {
            parts.dropLast(1).joinToString(" ")
        }

        val normalizedBookName = rawBookName.lowercase().replace(" ", "")
        val bookId = bookNameToIdMap[normalizedBookName] ?: return null

        // Support single chapters ("31"), chapter ranges ("9-10"), and verse ranges ("1:39-80").
        val chapter = leadingChapterRegex.find(parts.last())?.groupValues?.get(1)?.toIntOrNull()
            ?: return null

        return Pair(bookId, chapter)
    }
}
