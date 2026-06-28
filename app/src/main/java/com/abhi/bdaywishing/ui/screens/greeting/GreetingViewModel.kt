package com.abhi.bdaywishing.ui.screens.greeting

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abhi.bdaywishing.data.local.entity.GreetingMessage
import com.abhi.bdaywishing.data.repository.AppRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class GreetingViewModel @Inject constructor(
    private val repository: AppRepository
) : ViewModel() {

    val allMessages: StateFlow<List<GreetingMessage>> = repository.allMessages
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun deleteMessage(message: GreetingMessage) {
        viewModelScope.launch {
            repository.deleteMessage(message)
        }
    }

    suspend fun getMessageById(id: Int): GreetingMessage? = repository.getMessageById(id)

    fun saveMessage(message: GreetingMessage) {
        viewModelScope.launch {
            if (message.id == 0) {
                repository.insertMessage(message)
            } else {
                repository.updateMessage(message)
            }
        }
    }

    fun setDefault(id: Int) {
        viewModelScope.launch {
            repository.setDefaultMessage(id)
        }
    }
}
