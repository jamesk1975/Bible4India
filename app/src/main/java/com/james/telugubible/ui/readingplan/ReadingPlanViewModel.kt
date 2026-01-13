package com.james.telugubible.ui.readingplan

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.james.telugubible.data.local.ReadingPlanRepository
import com.james.telugubible.data.local.ReadingPortion
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class ReadingPlanViewModel @Inject constructor(
    private val readingPlanRepository: ReadingPlanRepository
) : ViewModel() {

    private val _readings = MutableLiveData<List<ReadingPortion>?>()
    val readings: LiveData<List<ReadingPortion>?> = _readings

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _currentDate = MutableLiveData<String>()
    val currentDate: LiveData<String> = _currentDate

    init {
        loadReadings()
    }

    private fun loadReadings() {
        _isLoading.value = true
        viewModelScope.launch {
            val calendar = Calendar.getInstance()
            val dayOfYear = calendar.get(Calendar.DAY_OF_YEAR)
            _readings.value = readingPlanRepository.getReadingsForDay(dayOfYear)
            _currentDate.value = getFormattedDate(calendar)
            _isLoading.value = false
        }
    }

    private fun getFormattedDate(calendar: Calendar): String {
        val sdf = SimpleDateFormat("MMMM d", Locale.getDefault())
        return sdf.format(calendar.time)
    }
}
