package com.abhi.bdaywishing.ui.screens.signature

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abhi.bdaywishing.data.local.entity.Signature
import com.abhi.bdaywishing.data.repository.AppRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SignatureViewModel @Inject constructor(
    private val repository: AppRepository
) : ViewModel() {

    val allSignatures: StateFlow<List<Signature>> = repository.allSignatures
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun deleteSignature(signature: Signature) {
        viewModelScope.launch {
            repository.deleteSignature(signature)
        }
    }

    suspend fun getSignatureById(id: Int): Signature? = repository.getSignatureById(id)

    fun saveSignature(signature: Signature) {
        viewModelScope.launch {
            if (signature.id == 0) {
                repository.insertSignature(signature)
            } else {
                repository.updateSignature(signature)
            }
        }
    }

    fun setDefault(id: Int) {
        viewModelScope.launch {
            repository.setDefaultSignature(id)
        }
    }
}
