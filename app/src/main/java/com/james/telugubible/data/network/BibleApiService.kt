package com.james.telugubible.data.network

import com.squareup.moshi.Json
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Path
import retrofit2.http.Query

// --- Text Chapter Data Classes ---
data class ChapterResponse(val data: ChapterData)
data class ChapterData(val content: String, val reference: String)

// --- Verse of the Day Data Classes ---
data class VerseResponse(val data: VerseData)
data class VerseData(val id: String, val reference: String, val content: String)

// --- Audio Chapter Data Classes ---
data class AudioChapterResponse(val data: AudioChapterData)
data class AudioChapterData(val resourceUrl: String?)

// --- Search Data Classes ---
data class SearchResponse(
    @Json(name = "data") val data: SearchData
)

data class SearchData(
    @Json(name = "verses") val verses: List<BibleVerse>
)

data class BibleVerse(
    @Json(name = "id") val id: String,
    @Json(name = "reference") val reference: String,
    @Json(name = "text") val text: String
)


interface BibleApiService {

    @GET("v1/bibles/{bibleId}/search")
    suspend fun search(
        @Header("api-key") apiKey: String,
        @Path("bibleId") bibleId: String,
        @Query("query") query: String,
        @Query("limit") limit: Int = 150, // Fetch more results
        @Query("sort") sort: String = "relevance"
    ): SearchResponse

    @GET("v1/bibles/{bibleId}/verses/{verseId}")
    suspend fun getVerse(
        @Header("api-key") apiKey: String,
        @Path("bibleId") bibleId: String,
        @Path("verseId") verseId: String
    ): VerseResponse

    @GET("v1/bibles/{bibleId}/chapters/{chapterId}")
    suspend fun getChapter(
        @Header("api-key") apiKey: String,
        @Path("bibleId") bibleId: String,
        @Path("chapterId") chapterId: String,
        @Query("content-type") contentType: String = "html",
        @Query("include-verse-numbers") includeVerseNumbers: Boolean = true
    ): ChapterResponse

    @GET("v1/audio-bibles/{bibleId}/chapters/{chapterId}")
    suspend fun getAudioChapter(
        @Header("api-key") apiKey: String,
        @Path("bibleId") bibleId: String,
        @Path("chapterId") chapterId: String
    ): AudioChapterResponse
}
