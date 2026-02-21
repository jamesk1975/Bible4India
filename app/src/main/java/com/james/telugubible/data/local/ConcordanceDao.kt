package com.james.telugubible.data.local

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "concordance")
data class Concordance(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val type: String,
    val parentEnglish: String?,
    val englishSource: String,
    val hindi: String,
    val telugu: String,
    val verseIds: String?
)

@Dao
interface ConcordanceDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(concordances: List<Concordance>)

    @Query("DELETE FROM concordance")
    suspend fun clearAll()

    @Query("SELECT * FROM concordance WHERE type = 'MAIN' AND englishSource LIKE :letter || '%' ORDER BY englishSource")
    fun getTopicsStartingWith(letter: String): Flow<List<Concordance>>

    @Query("SELECT * FROM concordance WHERE type = 'SUB' AND parentEnglish = :mainTopic ORDER BY englishSource")
    fun getSubTopics(mainTopic: String): Flow<List<Concordance>>

    @Query("SELECT * FROM concordance WHERE type = 'MAIN' AND " +
            "CASE :language " +
            "WHEN 'te' THEN telugu LIKE :letter || '%' " +
            "WHEN 'hi' THEN hindi LIKE :letter || '%' " +
            "ELSE englishSource LIKE :letter || '%' END " +
            "ORDER BY CASE :language " +
            "WHEN 'te' THEN telugu " +
            "WHEN 'hi' THEN hindi " +
            "ELSE englishSource END")
    fun getTopicsByLanguage(language: String, letter: String): Flow<List<Concordance>>
}
