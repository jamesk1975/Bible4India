package com.james.telugubible.data

import android.content.Context
import com.james.telugubible.data.local.Concordance
import com.james.telugubible.data.local.ConcordanceDao
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ConcordanceRepository @Inject constructor(
    private val concordanceDao: ConcordanceDao,
    @ApplicationContext private val context: Context
) {

    suspend fun clearConcordanceData() {
        concordanceDao.clearAll()
    }

    suspend fun loadConcordanceData() {
        withContext(Dispatchers.IO) {
            val concordances = mutableListOf<Concordance>()
            context.assets.open("translated_final_updated.csv").use {
                BufferedReader(InputStreamReader(it)).useLines { lines ->
                    lines.drop(1).forEach { line ->
                        val tokens = mutableListOf<String>()
                        val sb = StringBuilder()
                        var inQuotes = false
                        for (char in line) {
                            if (char == '"') {
                                inQuotes = !inQuotes
                            } else if (char == ',' && !inQuotes) {
                                tokens.add(sb.toString())
                                sb.clear()
                            } else {
                                sb.append(char)
                            }
                        }
                        tokens.add(sb.toString())

                        if (tokens.size >= 6) {
                            val concordance = Concordance(
                                type = tokens[0],
                                parentEnglish = tokens[1].ifEmpty { null },
                                englishSource = tokens[2],
                                hindi = tokens[3],
                                telugu = tokens[4],
                                verseIds = tokens.getOrNull(5)?.ifEmpty { null }
                            )
                            concordances.add(concordance)
                        }
                    }
                }
            }
            concordanceDao.insertAll(concordances)
        }
    }
}
