package com.james.telugubible.ui.concordance

import android.content.SharedPreferences
import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.james.telugubible.data.ConcordanceRepository
import com.james.telugubible.data.local.Concordance
import com.james.telugubible.data.local.ConcordanceDao
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ConcordanceViewModel @Inject constructor(
    private val concordanceDao: ConcordanceDao,
    private val concordanceRepository: ConcordanceRepository,
    private val sharedPreferences: SharedPreferences
) : ViewModel() {

    private val selectedLetter = MutableStateFlow(getInitialLetter())
    private val language = sharedPreferences.getString("selected_language", "en") ?: "en"

    val topics: LiveData<List<Concordance>> = selectedLetter.flatMapLatest {
        concordanceDao.getTopicsByLanguage(language, it)
    }.asLiveData()

    fun setLetter(letter: String) {
        selectedLetter.value = letter
    }

    fun getSubTopics(mainTopic: String): LiveData<List<Concordance>> {
        return concordanceDao.getSubTopics(mainTopic).asLiveData()
    }

    fun syncConcordance() {
        viewModelScope.launch {
            concordanceRepository.clearConcordanceData()
            concordanceRepository.loadConcordanceData()
        }
    }

    private fun getInitialLetter(): String {
        return when (language) {
            "te" -> "అ"
            "hi" -> "अ"
            else -> "A"
        }
    }

    fun getAlphabet(): List<String> {
        return when (language) {
            "te" -> listOf("అ", "ఆ", "ఇ", "ఈ", "ఉ", "ఊ", "ఋ", "ౠ", "ఎ", "ఏ", "ఐ", "ఒ", "ఓ", "ఔ", "అం", "అః", "క", "ఖ", "గ", "ఘ", "ఙ", "చ", "ఛ", "జ", "ఝ", "ఞ", "ట", "ఠ", "డ", "ఢ", "ణ", "త", "థ", "ద", "ధ", "న", "ప", "ఫ", "బ", "భ", "మ", "య", "ర", "ల", "వ", "శ", "ష", "స", "హ", "ళ", "క్ష", "ఱ")
            "hi" -> listOf("अ", "आ", "इ", "ई", "उ", "ऊ", "ए", "ऐ", "ओ", "औ", "अं", "अः", "क", "ख", "ग", "घ", "ङ", "च", "छ", "ज", "झ", "ञ", "ट", "ठ", "ड", "ढ", "ण", "त", "थ", "द", "ध", "न", "प", "फ", "ब", "भ", "म", "य", "र", "ल", "व", "श", "ष", "स", "ह")
            else -> ('A'..'Z').map { it.toString() }
        }
    }
}
