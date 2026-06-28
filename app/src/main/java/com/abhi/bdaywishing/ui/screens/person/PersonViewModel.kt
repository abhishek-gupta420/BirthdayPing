package com.abhi.bdaywishing.ui.screens.person

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abhi.bdaywishing.data.local.entity.Person
import com.abhi.bdaywishing.data.repository.AppRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PersonViewModel @Inject constructor(
    private val repository: AppRepository
) : ViewModel() {

    val allPersons: StateFlow<List<Person>> = repository.allPersons
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun deletePerson(person: Person) {
        viewModelScope.launch {
            repository.deletePerson(person)
        }
    }

    suspend fun getPersonById(id: Int): Person? = repository.getPersonById(id)

    fun savePerson(person: Person) {
        viewModelScope.launch {
            if (person.id == 0) {
                repository.insertPerson(person)
            } else {
                repository.updatePerson(person)
            }
        }
    }
}
