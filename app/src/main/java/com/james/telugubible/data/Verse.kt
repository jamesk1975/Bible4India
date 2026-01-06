package com.james.telugubible.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "verses",
    indices = [Index(name = "ixb", value = ["book"]), Index(
        name = "ixbcv",
        value = ["book", "chapter", "verse"]
    ), Index(name = "ixc", value = ["chapter"]), Index(name = "ixv", value = ["verse"])]
)
data class Verse(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    val id: Int = 0, // Default to 0 for Room to auto-generate

    @ColumnInfo(name = "book")
    val bookId: Int, // Represents the ID of the book this verse belongs to

    @ColumnInfo(name = "chapter")
    val chapter: Int,

    @ColumnInfo(name = "verse")
    val verseNumber: Int, // Renamed from "verse" to avoid conflict with potential "verse" keyword in Kotlin/Java

    @ColumnInfo(name = "text")
    val text: String
)