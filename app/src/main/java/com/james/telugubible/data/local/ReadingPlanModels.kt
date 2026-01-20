package com.james.telugubible.data.local

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import com.squareup.moshi.Json
import kotlinx.coroutines.flow.Flow

// This class directly matches the structure of your mcheyne_bible_plan.json file
data class McheynePlan(
    @Json(name = "data2") val dailyReadings: List<List<String>>
)

// This is a simpler class to use within the app
data class ReadingPortion(val display: String)

@Entity(tableName = "reading_plan_progress")
data class ReadingPlanProgress(
    @PrimaryKey val day: Int,
    val completed: Boolean
)

@Dao
interface ReadingPlanProgressDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(progress: ReadingPlanProgress)

    @Query("SELECT * FROM reading_plan_progress WHERE day = :day")
    suspend fun getProgressForDay(day: Int): ReadingPlanProgress?

    @Query("SELECT * FROM reading_plan_progress")
    fun getAllProgress(): Flow<List<ReadingPlanProgress>>
}
