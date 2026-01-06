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

class AudioApiTest {

    @Test
    fun testAudioApiAccess() = runBlocking {
        // Given
        val apiKey = "kiUB-_eiFunK4FezsVkJY"
        val englishBibleId = "105a06b6-146d-11e7-01"
        val hindiBibleId = "b35e70bce95d4261-01"
        val chapterId = "JHN.3"

        val logging = HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BODY }
        val client = OkHttpClient.Builder().addInterceptor(logging).build()
        val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()
        val retrofit = Retrofit.Builder()
            .baseUrl("https://rest.api.bible/")
            .client(client)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
        val service = retrofit.create(BibleApiService::class.java)

        // Test English
        try {
            println("--- Testing English Audio ---")
            val englishResponse = service.getAudioChapter(apiKey, englishBibleId, chapterId)
            val englishUrl = englishResponse.data.resourceUrl // Corrected property
            println("English Audio URL: $englishUrl")
            assert(englishUrl?.isNotBlank() == true)
        } catch (e: Exception) {
            println("English API call failed: ${e.message}")
            e.printStackTrace()
            assert(false) { "English API call threw an exception." }
        }

        // Test Hindi
        try {
            println("--- Testing Hindi Audio ---")
            val hindiResponse = service.getAudioChapter(apiKey, hindiBibleId, chapterId)
            val hindiUrl = hindiResponse.data.resourceUrl // Corrected property
            println("Hindi Audio URL: $hindiUrl")
            assert(hindiUrl?.isNotBlank() == true)
        } catch (e: Exception) {
            println("Hindi API call failed: ${e.message}")
            e.printStackTrace()
            assert(false) { "Hindi API call threw an exception." }
        }
    }
}
