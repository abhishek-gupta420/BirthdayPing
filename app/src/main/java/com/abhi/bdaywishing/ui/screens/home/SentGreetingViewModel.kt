package com.abhi.bdaywishing.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abhi.bdaywishing.data.local.entity.SentGreeting
import com.abhi.bdaywishing.data.repository.AppRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject

@HiltViewModel
class SentGreetingViewModel @Inject constructor(
    private val repository: AppRepository
) : ViewModel() {

    private val today = LocalDate.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy"))

    val sentGreetingsToday: StateFlow<List<SentGreeting>> = repository.getSentGreetingsByDate(today)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allSentGreetings: StateFlow<List<SentGreeting>> = repository.getAllSentGreetings()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
}
