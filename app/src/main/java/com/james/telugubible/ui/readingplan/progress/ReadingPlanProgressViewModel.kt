package com.james.telugubible.ui.readingplan.progress

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.james.telugubible.data.local.ReadingPlanProgress
import com.james.telugubible.data.local.ReadingPlanProgressDao
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class ReadingPlanProgressViewModel @Inject constructor(
    private val progressDao: ReadingPlanProgressDao
) : ViewModel() {

    val progressList: StateFlow<List<ReadingPlanProgress>> =
        progressDao.getAllProgress()
            .map { progressList ->
                val progressMap = progressList.associateBy { it.day }
                (1..365).map { day ->
                    progressMap[day] ?: ReadingPlanProgress(day = day, completed = false)
                }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )
}
