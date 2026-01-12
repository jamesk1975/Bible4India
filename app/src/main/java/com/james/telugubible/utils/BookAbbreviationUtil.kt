package com.james.telugubible.utils

object BookAbbreviationUtil {

    private val bookAbbreviations = listOf(
        "GEN", "EXO", "LEV", "NUM", "DEU", "JOS", "JDG", "RUT", "1SA", "2SA", "1KI", "2KI",
        "1CH", "2CH", "EZR", "NEH", "EST", "JOB", "PSA", "PRO", "ECC", "SNG", "ISA", "JER",
        "LAM", "EZK", "DAN", "HOS", "JOL", "AMO", "OBA", "JON", "MIC", "NAM", "HAB", "ZEP",
        "HAG", "ZEC", "MAL", "MAT", "MRK", "LUK", "JHN", "ACT", "ROM", "1CO", "2CO", "GAL",
        "EPH", "PHP", "COL", "1TH", "2TH", "1TI", "2TI", "TIT", "PHM", "HEB", "JAS", "1PE",
        "2PE", "1JN", "2JN", "3JN", "JUD", "REV"
    )

    private val bookNames = listOf(
        "Genesis", "Exodus", "Leviticus", "Numbers", "Deuteronomy", "Joshua", "Judges", "Ruth",
        "1 Samuel", "2 Samuel", "1 Kings", "2 Kings", "1 Chronicles", "2 Chronicles", "Ezra",
        "Nehemiah", "Esther", "Job", "Psalms", "Proverbs", "Ecclesiastes", "Song of Solomon",
        "Isaiah", "Jeremiah", "Lamentations", "Ezekiel", "Daniel", "Hosea", "Joel", "Amos",
        "Obadiah", "Jonah", "Micah", "Nahum", "Habakkuk", "Zephaniah", "Haggai", "Zechariah",
        "Malachi", "Matthew", "Mark", "Luke", "John", "Acts", "Romans", "1 Corinthians",
        "2 Corinthians", "Galatians", "Ephesians", "Philippians", "Colossians", "1 Thessalonians",
        "2 Thessalonians", "1 Timothy", "2 Timothy", "Titus", "Philemon", "Hebrews", "James",
        "1 Peter", "2 Peter", "1 John", "2 John", "3 John", "Jude", "Revelation"
    )

    private val bookNameToAbbreviation = bookNames.zip(bookAbbreviations).toMap()

    fun getAbbreviation(bookId: Int): String {
        return if (bookId > 0 && bookId <= bookAbbreviations.size) {
            bookAbbreviations[bookId - 1]
        } else {
            ""
        }
    }

    fun getBookIdFromAbbreviation(abbr: String): Int {
        val index = bookAbbreviations.indexOfFirst { it.equals(abbr, ignoreCase = true) }
        return if (index != -1) index + 1 else 0
    }

    fun convertReferenceToApiId(reference: String): String? {
        val parts = reference.split(" ")
        if (parts.size < 2) return null

        val chapterAndVerse = parts.last()
        val bookName = parts.dropLast(1).joinToString(" ")

        val bookAbbr = bookNameToAbbreviation[bookName]
        val cvParts = chapterAndVerse.split(":")

        return if (bookAbbr != null && cvParts.size == 2) {
            "$bookAbbr.${cvParts[0]}.${cvParts[1]}"
        } else {
            null
        }
    }
}
