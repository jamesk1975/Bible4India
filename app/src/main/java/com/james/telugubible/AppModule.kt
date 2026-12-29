package com.james.telugubible

import android.content.Context
import android.content.SharedPreferences
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.james.telugubible.data.AppDatabase
import com.james.telugubible.data.VerseDao
import com.james.telugubible.data.local.ConcordanceDao
import com.james.telugubible.data.local.ReadingPlanProgressDao
import com.james.telugubible.data.local.ReadingPlanRepository
import com.james.telugubible.data.network.BibleApiService
import com.james.telugubible.utils.AudioPlayerManager
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.io.BufferedReader
import java.io.InputStreamReader
import java.util.regex.Pattern
import javax.inject.Singleton

import com.james.telugubible.data.account.UserDataDao

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context.applicationContext,
            AppDatabase::class.java,
            "bible_database.db"
        )
            .createFromAsset("databases/telugu_bible_irv.sqlite")
            .addMigrations(
                AppDatabase.MIGRATION_1_2,
                AppDatabase.MIGRATION_2_3,
                AppDatabase.MIGRATION_3_4,
                AppDatabase.MIGRATION_4_5,
                AppDatabase.MIGRATION_5_6
            )
            .addCallback(object : RoomDatabase.Callback() {
                override fun onOpen(db: SupportSQLiteDatabase) {
                    super.onOpen(db)
                    CoroutineScope(Dispatchers.IO).launch {
                        prePopulateConcordance(context, db)
                    }
                }
            })
            .build()
    }

    @Provides
    @Singleton
    fun provideSharedPreferences(@ApplicationContext context: Context): SharedPreferences {
        return context.getSharedPreferences("user_settings", Context.MODE_PRIVATE)
    }

    @Provides
    @Singleton
    fun provideVerseDao(appDatabase: AppDatabase): VerseDao {
        return appDatabase.verseDao()
    }

    @Provides
    @Singleton
    fun provideReadingPlanProgressDao(appDatabase: AppDatabase): ReadingPlanProgressDao {
        return appDatabase.readingPlanProgressDao()
    }

    @Provides
    @Singleton
    fun provideConcordanceDao(appDatabase: AppDatabase): ConcordanceDao {
        return appDatabase.concordanceDao()
    }

    @Provides
    @Singleton
    fun provideUserDataDao(appDatabase: AppDatabase): UserDataDao {
        return appDatabase.userDataDao()
    }

    @Provides
    @Singleton
    fun provideAudioPlayerManager(): AudioPlayerManager {
        return AudioPlayerManager()
    }

    @Provides
    @Singleton
    fun provideReadingPlanRepository(@ApplicationContext context: Context, moshi: Moshi): ReadingPlanRepository {
        return ReadingPlanRepository(context, moshi)
    }

    // --- Networking Providers ---
    @Provides
    @Singleton
    fun provideMoshi(): Moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient {
        val logging = HttpLoggingInterceptor().setLevel(HttpLoggingInterceptor.Level.BODY)
        return OkHttpClient.Builder().addInterceptor(logging).build()
    }

    @Provides
    @Singleton
    fun provideBibleApiService(moshi: Moshi, client: OkHttpClient): BibleApiService {
        val retrofit = Retrofit.Builder()
            .baseUrl("https://rest.api.bible/") // Base URL can be for any of the APIs
            .client(client)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
        return retrofit.create(BibleApiService::class.java)
    }

    private fun prePopulateConcordance(context: Context, db: SupportSQLiteDatabase) {
        val cursor = db.query("SELECT COUNT(*) FROM concordance")
        cursor.moveToFirst()
        val count = cursor.getInt(0)
        cursor.close()
        if (count > 0) {
            return // Data already populated
        }

        try {
            val inputStream = context.assets.open("translated_final_updated.csv")
            val reader = BufferedReader(InputStreamReader(inputStream))
            reader.readLine() // Skip header
            var line: String?
            val pattern = Pattern.compile(""",(?=(?:[^"]*"[^"]*")*[^"]*$)""")
            while (reader.readLine().also { line = it } != null) {
                val tokens = pattern.split(line!!)
                if (tokens.size >= 5) {
                    val type = tokens[0].trim()
                    val parentEnglish = tokens[1].trim().removeSurrounding("\"")
                    val englishSource = tokens[2].trim().removeSurrounding("\"")
                    val hindi = tokens[3].trim().removeSurrounding("\"")
                    val telugu = tokens[4].trim().removeSurrounding("\"")
                    val verseIds = if (tokens.size > 5) tokens[5].trim().removeSurrounding("\"") else null
                    db.execSQL(
                        "INSERT INTO concordance (type, parentEnglish, englishSource, hindi, telugu, verseIds) VALUES (?, ?, ?, ?, ?, ?)",
                        arrayOf(type, parentEnglish, englishSource, hindi, telugu, verseIds)
                    )
                }
            }
            reader.close()
            inputStream.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
