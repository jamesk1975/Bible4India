package com.james.telugubible

import android.content.Context
import com.james.telugubible.data.AppDatabase
import com.james.telugubible.data.VerseDao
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
import javax.inject.Singleton
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return AppDatabase.getDatabase(context)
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
}
