package com.james.telugubible.utils

import android.content.Context
import android.text.SpannableString
import android.text.Spanned
import android.text.TextPaint
import android.text.style.ClickableSpan
import android.view.View
import androidx.navigation.findNavController
import com.james.telugubible.ui.concordance.ConcordanceTopicFragmentDirections

object VerseReferenceUtils {

    private val bookNameMap = mapOf(
        "GEN" to mapOf("en" to "Genesis", "te" to "ఆదికాండము", "hi" to "उत्पत्ति"),
        "EXO" to mapOf("en" to "Exodus", "te" to "నిర్గమకాండము", "hi" to "निर्गमन"),
        "LEV" to mapOf("en" to "Leviticus", "te" to "లేవీయకాండము", "hi" to "लेव्यवस्था"),
        "NUM" to mapOf("en" to "Numbers", "te" to "సంఖ్యాకాండము", "hi" to "गिनती"),
        "DEU" to mapOf("en" to "Deuteronomy", "te" to "ద్వితీయోపదేశకాండము", "hi" to "व्यवस्थाविवरण"),
        "JOS" to mapOf("en" to "Joshua", "te" to "యెహోషువ", "hi" to "यहोशू"),
        "JDG" to mapOf("en" to "Judges", "te" to "న్యాయాధిపతులు", "hi" to "न्यायियों"),
        "RUT" to mapOf("en" to "Ruth", "te" to "రూతు", "hi" to "रूत"),
        "1SA" to mapOf("en" to "1 Samuel", "te" to "1 సమూయేలు", "hi" to "1 शमूएल"),
        "2SA" to mapOf("en" to "2 Samuel", "te" to "2 సమూయేలు", "hi" to "2 शमूएल"),
        "1KI" to mapOf("en" to "1 Kings", "te" to "1 రాజులు", "hi" to "1 राजा"),
        "2KI" to mapOf("en" to "2 Kings", "te" to "2 రాజులు", "hi" to "2 राजा"),
        "1CH" to mapOf("en" to "1 Chronicles", "te" to "1 దినవృత్తాంతములు", "hi" to "1 इतिहास"),
        "2CH" to mapOf("en" to "2 Chronicles", "te" to "2 దినవృత్తాంతములు", "hi" to "2 इतिहास"),
        "EZR" to mapOf("en" to "Ezra", "te" to "ఎజ్రా", "hi" to "एज्रा"),
        "NEH" to mapOf("en" to "Nehemiah", "te" to "నెహెమ్యా", "hi" to "नहेमायाह"),
        "EST" to mapOf("en" to "Esther", "te" to "ఎస్తేరు", "hi" to "एस्तेर"),
        "JOB" to mapOf("en" to "Job", "te" to "యోబు", "hi" to "अय्यूब"),
        "PSA" to mapOf("en" to "Psalms", "te" to "కీర్తనలు", "hi" to "भजन संहिता"),
        "PRO" to mapOf("en" to "Proverbs", "te" to "సామెతలు", "hi" to "नीतिवचन"),
        "ECC" to mapOf("en" to "Ecclesiastes", "te" to "ప్రసంగి", "hi" to "सभोपदेशक"),
        "SNG" to mapOf("en" to "Song of Solomon", "te" to "పరమగీతము", "hi" to "श्रेष्ठगीत"),
        "ISA" to mapOf("en" to "Isaiah", "te" to "యెషయా", "hi" to "यशायाह"),
        "JER" to mapOf("en" to "Jeremiah", "te" to "యిర్మీయా", "hi" to "यिर्मयाह"),
        "LAM" to mapOf("en" to "Lamentations", "te" to "విలాపవాక్యములు", "hi" to "विलापगीत"),
        "EZK" to mapOf("en" to "Ezekiel", "te" to "యెహెజ్కేలు", "hi" to "यहेजकेल"),
        "DAN" to mapOf("en" to "Daniel", "te" to "దానియేలు", "hi" to "दानिय्येल"),
        "HOS" to mapOf("en" to "Hosea", "te" to "హోషేయ", "hi" to "होशे"),
        "JOE" to mapOf("en" to "Joel", "te" to "యోవేలు", "hi" to "योएल"),
        "AMO" to mapOf("en" to "Amos", "te" to "ఆమోసు", "hi" to "आमोस"),
        "OBA" to mapOf("en" to "Obadiah", "te" to "ఓబద్యా", "hi" to "ओबद्याह"),
        "JON" to mapOf("en" to "Jonah", "te" to "యోనా", "hi" to "योना"),
        "MIC" to mapOf("en" to "Micah", "te" to "మీకా", "hi" to "मीका"),
        "NAH" to mapOf("en" to "Nahum", "te" to "నహూము", "hi" to "नहूम"),
        "HAB" to mapOf("en" to "Habakkuk", "te" to "హబక్కూకు", "hi" to "हबक्कूक"),
        "ZEP" to mapOf("en" to "Zephaniah", "te" to "జెఫన్యా", "hi" to "सपन्याह"),
        "HAG" to mapOf("en" to "Haggai", "te" to "హగ్గయి", "hi" to "हाग्गै"),
        "ZEC" to mapOf("en" to "Zechariah", "te" to "జకర్యా", "hi" to "जकर्याह"),
        "MAL" to mapOf("en" to "Malachi", "te" to "మలాకీ", "hi" to "मलाकी"),
        "MAT" to mapOf("en" to "Matthew", "te" to "మత్తయి", "hi" to "मत्ती"),
        "MRK" to mapOf("en" to "Mark", "te" to "మార్కు", "hi" to "मरकुस"),
        "LUK" to mapOf("en" to "Luke", "te" to "లూకా", "hi" to "लूका"),
        "JHN" to mapOf("en" to "John", "te" to "యోహాను", "hi" to "यूहन्ना"),
        "ACT" to mapOf("en" to "Acts", "te" to "అపొస్తలుల కార్యములు", "hi" to "प्रेरितों के काम"),
        "ROM" to mapOf("en" to "Romans", "te" to "రోమా", "hi" to "रोमियों"),
        "1CO" to mapOf("en" to "1 Corinthians", "te" to "1 కొరింథీయులకు", "hi" to "1 कुरिन्थियों"),
        "2CO" to mapOf("en" to "2 Corinthians", "te" to "2 కొరింథీయులకు", "hi" to "2 कुरिन्थियों"),
        "GAL" to mapOf("en" to "Galatians", "te" to "గలతీయులకు", "hi" to "गलातियों"),
        "EPH" to mapOf("en" to "Ephesians", "te" to "ఎఫెసీయులకు", "hi" to "इफिसियों"),
        "PHP" to mapOf("en" to "Philippians", "te" to "ఫిలిప్పీయులకు", "hi" to "फिलिप्पियों"),
        "COL" to mapOf("en" to "Colossians", "te" to "కొలొస్సయులకు", "hi" to "कुलुस्सियों"),
        "1TH" to mapOf("en" to "1 Thessalonians", "te" to "1 థెస్సలొనీకయులకు", "hi" to "1 थिस्सलुनीकियों"),
        "2TH" to mapOf("en" to "2 Thessalonians", "te" to "2 థెస్సలొనీకయులకు", "hi" to "2 थिस्सलुनीकियों"),
        "1TI" to mapOf("en" to "1 Timothy", "te" to "1 తిమోతికి", "hi" to "1 तीमुथियुस"),
        "2TI" to mapOf("en" to "2 Timothy", "te" to "2 తిమోతికి", "hi" to "2 तीमुथियुस"),
        "TIT" to mapOf("en" to "Titus", "te" to "తీతుకు", "hi" to "तीतुस"),
        "PHM" to mapOf("en" to "Philemon", "te" to "ఫిలేమోనుకు", "hi" to "फिलेमोन"),
        "HEB" to mapOf("en" to "Hebrews", "te" to "హెబ్రీయులకు", "hi" to "इब्रानियों"),
        "JAS" to mapOf("en" to "James", "te" to "యాకోబు", "hi" to "याकूब"),
        "1PE" to mapOf("en" to "1 Peter", "te" to "1 పేతురు", "hi" to "1 पतरस"),
        "2PE" to mapOf("en" to "2 Peter", "te" to "2 పేతురు", "hi" to "2 पतरस"),
        "1JN" to mapOf("en" to "1 John", "te" to "1 యోహాను", "hi" to "1 यूहन्ना"),
        "2JN" to mapOf("en" to "2 John", "te" to "2 యోహాను", "hi" to "2 यूहन्ना"),
        "3JN" to mapOf("en" to "3 John", "te" to "3 యోహాను", "hi" to "3 यूहन्ना"),
        "JUD" to mapOf("en" to "Jude", "te" to "యూదా", "hi" to "यहूदा"),
        "REV" to mapOf("en" to "Revelation", "te" to "ప్రకటన", "hi" to "प्रकाशितवाक्य")
    )

    fun formatVerseReferences(context: Context, verseIds: String?, language: String): SpannableString {
        if (verseIds.isNullOrEmpty()) {
            return SpannableString("")
        }

        val cleanedVerseIds = verseIds.replace("\"", "")
        val formattedVerses = cleanedVerseIds.split(",").joinToString(" ") { verseId ->
            val parts = verseId.split(".")
            if (parts.size == 3) {
                val bookAbbr = parts[0]
                val chapter = parts[1]
                val verse = parts[2]
                val bookName = bookNameMap[bookAbbr]?.get(language) ?: bookAbbr
                "$bookName $chapter:$verse"
            } else {
                verseId
            }
        }

        val spannableString = SpannableString(formattedVerses)
        val verseList = cleanedVerseIds.split(",")
        var start = 0
        for (verseId in verseList) {
            val parts = verseId.split(".")
            if (parts.size == 3) {
                val bookAbbr = parts[0]
                val chapter = parts[1]
                val verseRange = parts[2]
                val verse = verseRange.split("-")[0].toIntOrNull() ?: 1
                val bookName = bookNameMap[bookAbbr]?.get(language) ?: bookAbbr
                val formattedVerse = "$bookName $chapter:$verseRange"
                val end = start + formattedVerse.length
                val clickableSpan = object : ClickableSpan() {
                    override fun onClick(widget: View) {
                        val bookId = BookAbbreviationUtil.getBookIdFromAbbreviation(bookAbbr)
                        if (bookId != 0) {
                            val action = ConcordanceTopicFragmentDirections.actionConcordanceTopicFragmentToChapterDisplayFragment(
                                bookId = bookId,
                                chapterNumber = chapter.toInt(),
                                verseToScrollTo = verse,
                                fromConcordance = true,
                                languageToPlay = null
                            )
                            widget.findNavController().navigate(action)
                        }
                    }

                    override fun updateDrawState(ds: TextPaint) {
                        super.updateDrawState(ds)
                        ds.isUnderlineText = true
                    }
                }
                spannableString.setSpan(clickableSpan, start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                start = end + 1 // +1 for the space
            }
        }
        return spannableString
    }
}
