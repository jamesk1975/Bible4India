package com.james.telugubible.data.local

import android.content.Context
import com.james.telugubible.AppModule
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.BufferedReader
import java.io.InputStreamReader
import java.util.regex.Pattern
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ConcordanceRepository @Inject constructor(
    private val concordanceDao: ConcordanceDao,
    @ApplicationContext private val context: Context
) {

    suspend fun syncConcordance() {
        concordanceDao.clearAll()
        prePopulateConcordance(context, concordanceDao)
    }

    private suspend fun prePopulateConcordance(context: Context, concordanceDao: ConcordanceDao) {
        try {
            val inputStream = context.assets.open("translated_final_updated.csv")
            val reader = BufferedReader(InputStreamReader(inputStream))
            reader.readLine() // Skip header
            var line: String?
            val pattern = Pattern.compile(""",(?=(?:[^"]*"[^"]*")*[^"]*$)""")
            while (reader.readLine().also { line = it } != null) {
                val tokens = pattern.split(line!!)
                if (tokens.size >= 5) {
                    val type = tokens[0].trim()
                    val parentEnglish = tokens[1].trim().removeSurrounding("\"")
                    val englishSource = tokens[2].trim().removeSurrounding("\"")
                    val hindi = tokens[3].trim().removeSurrounding("\"")
                    val telugu = tokens[4].trim().removeSurrounding("\"")
                    val verseIds = if (tokens.size > 5) tokens[5].trim().removeSurrounding("\"") else null
                    concordanceDao.insertAll(listOf(Concordance(
                        type = type,
                        parentEnglish = parentEnglish,
                        englishSource = englishSource,
                        hindi = hindi,
                        telugu = telugu,
                        verseIds = verseIds
                    )))
                }
            }
            reader.close()
            inputStream.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
