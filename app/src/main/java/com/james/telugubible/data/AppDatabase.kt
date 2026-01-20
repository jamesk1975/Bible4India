package com.james.telugubible.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.james.telugubible.data.local.ReadingPlanProgress
import com.james.telugubible.data.local.ReadingPlanProgressDao

@Database(entities = [Verse::class, ReadingPlanProgress::class], version = 2, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    abstract fun verseDao(): VerseDao
    abstract fun readingPlanProgressDao(): ReadingPlanProgressDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        private const val DATABASE_NAME = "bible_database.db"

        // This migration will add the ReadingPlanProgress table without destroying existing data.
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE TABLE IF NOT EXISTS `ReadingPlanProgress` (`day` INTEGER NOT NULL, `completed` INTEGER NOT NULL, PRIMARY KEY(`day`))")
            }
        }

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    DATABASE_NAME
                )
                    .createFromAsset("databases/telugu_bible_irv.sqlite")
                    .addMigrations(MIGRATION_1_2)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
