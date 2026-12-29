package com.james.telugubible.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.james.telugubible.data.account.UserAccount
import com.james.telugubible.data.account.UserBookmark
import com.james.telugubible.data.account.UserDataDao
import com.james.telugubible.data.account.UserHighlight
import com.james.telugubible.data.account.UserNote
import com.james.telugubible.data.local.Concordance
import com.james.telugubible.data.local.ConcordanceDao
import com.james.telugubible.data.local.ReadingPlanProgress
import com.james.telugubible.data.local.ReadingPlanProgressDao

@Database(
    entities = [Verse::class, ReadingPlanProgress::class, Concordance::class, UserAccount::class, UserHighlight::class, UserNote::class, UserBookmark::class],
    version = 9,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun verseDao(): VerseDao
    abstract fun readingPlanProgressDao(): ReadingPlanProgressDao
    abstract fun concordanceDao(): ConcordanceDao
    abstract fun userDataDao(): UserDataDao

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

        val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE TABLE IF NOT EXISTS `users` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `name` TEXT NOT NULL, `email` TEXT NOT NULL, `passwordHash` TEXT NOT NULL, `createdAt` INTEGER NOT NULL)")
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_users_email` ON `users` (`email`)")
                db.execSQL("CREATE TABLE IF NOT EXISTS `user_highlights` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `userId` INTEGER NOT NULL, `bookId` INTEGER NOT NULL, `chapterNumber` INTEGER NOT NULL, `verseNumber` INTEGER NOT NULL, `colorHex` TEXT NOT NULL, `timestamp` INTEGER NOT NULL)")
                db.execSQL("CREATE TABLE IF NOT EXISTS `user_notes` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `userId` INTEGER NOT NULL, `bookId` INTEGER NOT NULL, `chapterNumber` INTEGER NOT NULL, `verseNumber` INTEGER NOT NULL, `noteText` TEXT NOT NULL, `timestamp` INTEGER NOT NULL)")
                db.execSQL("CREATE TABLE IF NOT EXISTS `user_bookmarks` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `userId` INTEGER NOT NULL, `bookId` INTEGER NOT NULL, `chapterNumber` INTEGER NOT NULL, `verseNumber` INTEGER NOT NULL, `label` TEXT NOT NULL, `timestamp` INTEGER NOT NULL)")
            }
        }

        val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_user_highlights_userId_bookId_chapterNumber_verseNumber` ON `user_highlights` (`userId`, `bookId`, `chapterNumber`, `verseNumber`)")
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_user_bookmarks_userId_bookId_chapterNumber_verseNumber` ON `user_bookmarks` (`userId`, `bookId`, `chapterNumber`, `verseNumber`)")
            }
        }

        val MIGRATION_7_8 = object : Migration(7, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("DELETE FROM user_notes WHERE id NOT IN (SELECT MAX(id) FROM user_notes GROUP BY userId, bookId, chapterNumber, verseNumber)")
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_user_notes_userId_bookId_chapterNumber_verseNumber` ON `user_notes` (`userId`, `bookId`, `chapterNumber`, `verseNumber`)")
            }
        }

        val MIGRATION_8_9 = object : Migration(8, 9) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE user_highlights ADD COLUMN verseText TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE user_bookmarks ADD COLUMN verseText TEXT NOT NULL DEFAULT ''")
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
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6, MIGRATION_6_7, MIGRATION_7_8, MIGRATION_8_9)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
