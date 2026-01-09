package com.james.telugubible.ui.search

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.james.telugubible.Language
import com.james.telugubible.data.ApiRepository
import com.james.telugubible.data.network.BibleVerse
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val apiRepository: ApiRepository
) : ViewModel() {

    private val _searchResults = MutableLiveData<List<BibleVerse>>()
    val searchResults: LiveData<List<BibleVerse>> = _searchResults

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    fun search(query: String, language: Language) {
        viewModelScope.launch {
            _isLoading.value = true
            val results = apiRepository.search(query, language)
            _searchResults.value = results
            _isLoading.value = false
        }
    }
}
