package com.james.telugubible

import android.app.Application
import android.content.Context
import android.content.res.Configuration
import dagger.hilt.android.HiltAndroidApp
import java.util.Locale

// Add the new audioBibleId property
enum class Language(val bibleId: String? = null, val audioBibleId: String? = null) {
    ENGLISH("9879dbb7cfe39e4d-04", "105a06b6146d11e7-01"), // KJV = de4e12af7f28f599-01
    TELUGU(audioBibleId = "0d7b2453e9ae4513-01"), // No text API, but has audio
    HINDI("1e8ab327edbce67f-01", "b35e70bce95d4261-01")   // Text and Audio IDs
}

@HiltAndroidApp
class TeluguBibleApp : Application() {

    companion object {
        lateinit var instance: TeluguBibleApp
            private set

        lateinit var bibleBooks: Array<String>
            private set

        var selectedLanguage: Language = Language.ENGLISH
            private set

        val verseOfTheDayReferences = listOf(
            "GEN.1.1", "EXO.20.3", "PSA.23.1", "ISA.9.6", "JHN.3.16",
            "ROM.8.28", "1CO.13.4", "GAL.5.22", "EPH.2.8", "PHP.4.13"
        )
    }

    override fun attachBaseContext(base: Context) {
        val sharedPreferences = base.getSharedPreferences("user_settings", Context.MODE_PRIVATE)
        val savedLanguage = sharedPreferences.getString("selected_language", null)

        val languageToUse = savedLanguage ?: Locale.getDefault().language

        selectedLanguage = when (languageToUse) {
            "te" -> Language.TELUGU
            "hi" -> Language.HINDI
            else -> Language.ENGLISH
        }

        val locale = Locale(languageToUse)
        Locale.setDefault(locale)
        val config = Configuration(base.resources.configuration)
        config.setLocale(locale)
        val newContext = base.createConfigurationContext(config)

        super.attachBaseContext(newContext)
    }

    override fun onCreate() {
        super.onCreate()
        instance = this
        bibleBooks = resources.getStringArray(R.array.bible_books)
    }
}
