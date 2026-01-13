package com.james.telugubible.data.local

import android.content.Context
import com.squareup.moshi.Moshi
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ReadingPlanRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val moshi: Moshi
) {

    private var readingPlan: McheynePlan? = null

    init {
        loadReadingPlan()
    }

    private fun loadReadingPlan() {
        try {
            val jsonString = context.assets.open("mcheyne_bible_plan.json").bufferedReader().use { it.readText() }
            val adapter = moshi.adapter(McheynePlan::class.java)
            readingPlan = adapter.fromJson(jsonString)
        } catch (ioException: IOException) {
            ioException.printStackTrace()
        }
    }

    fun getReadingsForDay(dayOfYear: Int): List<ReadingPortion> {
        // The json is 0-indexed, so we subtract 1
        val readings = readingPlan?.dailyReadings?.getOrNull(dayOfYear - 1)
        return readings?.map { ReadingPortion(it) } ?: emptyList()
    }
}
