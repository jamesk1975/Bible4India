package com.james.telugubible.data.account

import android.content.SharedPreferences
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.security.MessageDigest
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AccountRepository @Inject constructor(
    private val userDataDao: UserDataDao,
    private val sharedPreferences: SharedPreferences
) {

    private val _currentUser = MutableStateFlow<UserAccount?>(null)
    val currentUser: StateFlow<UserAccount?> = _currentUser.asStateFlow()

    init {
        val savedUserId = sharedPreferences.getLong(KEY_LOGGED_IN_USER_ID, -1L)
        if (savedUserId != -1L) {
            CoroutineScope(Dispatchers.IO).launch {
                loadUserSession(savedUserId)
            }
        }
    }

    suspend fun loadUserSession(userId: Long) = withContext(Dispatchers.IO) {
        val user = userDataDao.getUserById(userId)
        _currentUser.value = user
    }

    suspend fun signUp(name: String, email: String, password: String): Result<UserAccount> = withContext(Dispatchers.IO) {
        val trimmedEmail = email.trim().lowercase()
        val trimmedName = name.trim()
        if (trimmedEmail.isBlank() || password.isBlank() || trimmedName.isBlank()) {
            return@withContext Result.failure(IllegalArgumentException("Please fill in all fields."))
        }

        val existingUser = userDataDao.getUserByEmail(trimmedEmail)
        if (existingUser != null) {
            return@withContext Result.failure(IllegalStateException("An account with this email already exists."))
        }

        val passwordHash = hashPassword(password)
        val newUser = UserAccount(name = trimmedName, email = trimmedEmail, passwordHash = passwordHash)
        val newId = userDataDao.insertUser(newUser)
        val createdUser = newUser.copy(id = newId)

        saveSession(createdUser)
        Result.success(createdUser)
    }

    suspend fun signIn(email: String, password: String): Result<UserAccount> = withContext(Dispatchers.IO) {
        val trimmedEmail = email.trim().lowercase()
        if (trimmedEmail.isBlank() || password.isBlank()) {
            return@withContext Result.failure(IllegalArgumentException("Email and password are required."))
        }

        val user = userDataDao.getUserByEmail(trimmedEmail)
            ?: return@withContext Result.failure(IllegalArgumentException("No account found with this email."))

        if (user.passwordHash != hashPassword(password)) {
            return@withContext Result.failure(IllegalArgumentException("Incorrect password."))
        }

        saveSession(user)
        Result.success(user)
    }

    fun logout() {
        sharedPreferences.edit().remove(KEY_LOGGED_IN_USER_ID).apply()
        _currentUser.value = null
    }

    private fun saveSession(user: UserAccount) {
        sharedPreferences.edit().putLong(KEY_LOGGED_IN_USER_ID, user.id).apply()
        _currentUser.value = user
    }

    // --- Highlights ---
    suspend fun addHighlight(bookId: Int, chapterNumber: Int, verseNumber: Int, colorHex: String = "#FFFFD54F", verseText: String = ""): Result<Unit> = withContext(Dispatchers.IO) {
        val user = _currentUser.value ?: return@withContext Result.failure(IllegalStateException("User not logged in."))
        val highlight = UserHighlight(
            userId = user.id,
            bookId = bookId,
            chapterNumber = chapterNumber,
            verseNumber = verseNumber,
            colorHex = colorHex,
            verseText = verseText.trim()
        )
        userDataDao.insertHighlight(highlight)
        Result.success(Unit)
    }

    suspend fun removeHighlight(bookId: Int, chapterNumber: Int, verseNumber: Int): Result<Unit> = withContext(Dispatchers.IO) {
        val user = _currentUser.value ?: return@withContext Result.failure(IllegalStateException("User not logged in."))
        userDataDao.deleteHighlight(user.id, bookId, chapterNumber, verseNumber)
        Result.success(Unit)
    }

    suspend fun getHighlights(): List<UserHighlight> = withContext(Dispatchers.IO) {
        val user = _currentUser.value ?: return@withContext emptyList()
        userDataDao.getHighlightsForUser(user.id)
    }

    // --- Notes ---
    suspend fun addNote(bookId: Int, chapterNumber: Int, verseNumber: Int, noteText: String): Result<Unit> = withContext(Dispatchers.IO) {
        val user = _currentUser.value ?: return@withContext Result.failure(IllegalStateException("User not logged in."))
        if (noteText.isBlank()) return@withContext Result.failure(IllegalArgumentException("Note text cannot be empty."))
        val note = UserNote(
            userId = user.id,
            bookId = bookId,
            chapterNumber = chapterNumber,
            verseNumber = verseNumber,
            noteText = noteText.trim()
        )
        userDataDao.insertNote(note)
        Result.success(Unit)
    }

    suspend fun deleteNote(noteId: Long): Result<Unit> = withContext(Dispatchers.IO) {
        val user = _currentUser.value ?: return@withContext Result.failure(IllegalStateException("User not logged in."))
        userDataDao.deleteNote(noteId, user.id)
        Result.success(Unit)
    }

    suspend fun getNotes(): List<UserNote> = withContext(Dispatchers.IO) {
        val user = _currentUser.value ?: return@withContext emptyList()
        userDataDao.getNotesForUser(user.id)
    }

    // --- Bookmarks ---
    suspend fun addBookmark(bookId: Int, chapterNumber: Int, verseNumber: Int, label: String = "", verseText: String = ""): Result<Unit> = withContext(Dispatchers.IO) {
        val user = _currentUser.value ?: return@withContext Result.failure(IllegalStateException("User not logged in."))
        val bookmark = UserBookmark(
            userId = user.id,
            bookId = bookId,
            chapterNumber = chapterNumber,
            verseNumber = verseNumber,
            label = label.trim(),
            verseText = verseText.trim()
        )
        userDataDao.insertBookmark(bookmark)
        Result.success(Unit)
    }

    suspend fun removeBookmark(bookId: Int, chapterNumber: Int, verseNumber: Int): Result<Unit> = withContext(Dispatchers.IO) {
        val user = _currentUser.value ?: return@withContext Result.failure(IllegalStateException("User not logged in."))
        userDataDao.deleteBookmark(user.id, bookId, chapterNumber, verseNumber)
        Result.success(Unit)
    }

    suspend fun getBookmarks(): List<UserBookmark> = withContext(Dispatchers.IO) {
        val user = _currentUser.value ?: return@withContext emptyList()
        userDataDao.getBookmarksForUser(user.id)
    }

    private fun hashPassword(password: String): String {
        val bytes = password.toByteArray()
        val md = MessageDigest.getInstance("SHA-256")
        val digest = md.digest(bytes)
        return digest.fold("") { str, it -> str + "%02x".format(it) }
    }

    companion object {
        private const val KEY_LOGGED_IN_USER_ID = "logged_in_user_id"
    }
}
