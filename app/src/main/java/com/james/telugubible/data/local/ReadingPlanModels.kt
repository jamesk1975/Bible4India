package com.james.telugubible.data.local

import com.squareup.moshi.Json

// This class directly matches the structure of your mcheyne_bible_plan.json file
data class McheynePlan(
    @Json(name = "data2") val dailyReadings: List<List<String>>
)

// This is a simpler class to use within the app
data class ReadingPortion(val display: String)
