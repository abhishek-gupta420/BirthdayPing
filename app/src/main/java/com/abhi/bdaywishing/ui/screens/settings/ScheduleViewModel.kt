package com.abhi.bdaywishing.ui.screens.settings

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.abhi.bdaywishing.util.PreferenceManager
import com.abhi.bdaywishing.util.WorkerUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ScheduleViewModel @Inject constructor(
    application: Application,
    private val preferenceManager: PreferenceManager
) : AndroidViewModel(application) {

    val scheduleHour: StateFlow<Int> = preferenceManager.scheduleHour
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 7)

    val scheduleMinute: StateFlow<Int> = preferenceManager.scheduleMinute
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    fun updateSchedule(hour: Int, minute: Int) {
        viewModelScope.launch {
            preferenceManager.updateScheduleTime(hour, minute)
            WorkerUtils.scheduleDailyBirthdayWorker(getApplication(), preferenceManager)
        }
    }
}
