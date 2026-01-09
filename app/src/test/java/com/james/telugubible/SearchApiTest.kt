package com.james.telugubible

import com.james.telugubible.data.network.BibleApiService
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.runBlocking
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory

class SearchApiTest {

    @Test
    fun testSearchApiAccess() = runBlocking {
        // Given
        val apiKey = "kiUB-_eiFunK4FezsVkJY"
        val bibleId = "9879dbb7cfe39e4d-01" // English Version
        val query = "world"

        // Create a logging interceptor to see request/response logs
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        // Create an OkHttpClient with the interceptor
        val client = OkHttpClient.Builder()
            .addInterceptor(logging)
            .build()

        // Create a Moshi instance for JSON parsing
        val moshi = Moshi.Builder()
            .add(KotlinJsonAdapterFactory())
            .build()

        // Create a Retrofit instance
        val retrofit = Retrofit.Builder()
            .baseUrl("https://rest.api.bible/")
            .client(client)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()

        // Create the service
        val service = retrofit.create(BibleApiService::class.java)

        // When
        try {
            val response = service.search(apiKey, bibleId, query)

            // Then
            println("Successfully fetched ${response.data.verses.size} verses for query '$query'.")
            assert(response.data.verses.isNotEmpty()) { "Search API call returned no verses." }
        } catch (e: Exception) {
            println("Search API call failed: ${e.message}")
            e.printStackTrace()
            assert(false) { "Search API call threw an exception." }
        }
    }
}
