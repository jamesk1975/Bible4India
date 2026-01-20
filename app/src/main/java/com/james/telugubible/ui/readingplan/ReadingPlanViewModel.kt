package com.james.telugubible.ui.readingplan

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asFlow
import androidx.lifecycle.viewModelScope
import com.james.telugubible.data.local.ReadingPlanProgress
import com.james.telugubible.data.local.ReadingPlanProgressDao
import com.james.telugubible.data.local.ReadingPlanRepository
import com.james.telugubible.data.local.ReadingPortion
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

@HiltViewModel
class ReadingPlanViewModel @Inject constructor(
    private val readingPlanRepository: ReadingPlanRepository,
    private val progressDao: ReadingPlanProgressDao
) : ViewModel() {

    private val _readings = MutableLiveData<List<ReadingPortion>?>()
    val readings: LiveData<List<ReadingPortion>?> = _readings

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _selectedDay = MutableLiveData<Int>()
    val selectedDay: LiveData<Int> = _selectedDay

    private val progressList: StateFlow<List<ReadingPlanProgress>> = progressDao.getAllProgress()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val dayItems: StateFlow<List<DayItem>> = combine(
        progressList,
        _selectedDay.asFlow().filterNotNull()
    ) { allProgress, daySelected ->
        val progressMap = allProgress.associateBy { it.day }
        (1..365).map {
            DayItem(
                progress = progressMap[it] ?: ReadingPlanProgress(day = it, completed = false),
                isSelected = it == daySelected
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun ensureInitialDayLoaded(dayToLoad: Int = -1) {
        if (_selectedDay.value == null) {
            val initialDay = if (dayToLoad != -1) dayToLoad else Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
            loadReadingsForDay(initialDay)
        }
    }

    fun loadReadingsForDay(day: Int) {
        _isLoading.value = true
        viewModelScope.launch {
            _selectedDay.value = day
            _readings.value = readingPlanRepository.getReadingsForDay(day)
            _isLoading.value = false
        }
    }

    fun markAsComplete() {
        _selectedDay.value?.let {
            viewModelScope.launch {
                progressDao.insertOrUpdate(ReadingPlanProgress(day = it, completed = true))
            }
        }
    }
}
