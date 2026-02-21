package com.james.telugubible.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.james.telugubible.data.local.Concordance
import com.james.telugubible.data.local.ConcordanceDao
import com.james.telugubible.data.local.ReadingPlanProgress
import com.james.telugubible.data.local.ReadingPlanProgressDao

@Database(entities = [Verse::class, ReadingPlanProgress::class, Concordance::class], version = 5, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    abstract fun verseDao(): VerseDao
    abstract fun readingPlanProgressDao(): ReadingPlanProgressDao
    abstract fun concordanceDao(): ConcordanceDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        private const val DATABASE_NAME = "bible_database.db"

        // This migration will add the ReadingPlanProgress table without destroying existing data.
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE TABLE IF NOT EXISTS `ReadingPlanProgress` (`day` INTEGER NOT NULL, `completed` INTEGER NOT NULL, PRIMARY KEY(`day`))")
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE TABLE IF NOT EXISTS `concordance` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `type` TEXT NOT NULL, `parentEnglish` TEXT, `englishSource` TEXT NOT NULL, `hindi` TEXT NOT NULL, `telugu` TEXT NOT NULL, `verseIds` TEXT)")
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("DELETE FROM concordance")
            }
        }

        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("UPDATE concordance SET telugu = REPLACE(telugu, ', ది', '') WHERE telugu LIKE '%, ది'")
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
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
