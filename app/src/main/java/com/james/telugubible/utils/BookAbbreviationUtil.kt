package com.james.telugubible.utils

object BookAbbreviationUtil {
    // Standard 3-letter abbreviations for Bible books
    private val abbreviations = listOf(
        "GEN", "EXO", "LEV", "NUM", "DEU", "JOS", "JDG", "RUT", "1SA", "2SA", "1KI", "2KI", "1CH", "2CH", "EZR", "NEH", "EST", "JOB", "PSA", "PRO", "ECC", "SNG", "ISA", "JER", "LAM", "EZK", "DAN", "HOS", "JOL", "AMO", "OBA", "JON", "MIC", "NAM", "HAB", "ZEP", "HAG", "ZEC", "MAL",
        "MAT", "MRK", "LUK", "JHN", "ACT", "ROM", "1CO", "2CO", "GAL", "EPH", "PHP", "COL", "1TH", "2TH", "1TI", "2TI", "TIT", "PHM", "HEB", "JAS", "1PE", "2PE", "1JN", "2JN", "3JN", "JUD", "REV"
    )

    fun getAbbreviation(bookId: Int): String {
        // bookId is 1-based, list is 0-based
        if (bookId > 0 && bookId <= abbreviations.size) {
            return abbreviations[bookId - 1]
        }
        return "GEN" // Default fallback
    }
}
