package com.abhi.bdaywishing.ui.screens.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abhi.bdaywishing.data.local.entity.AppUser
import com.abhi.bdaywishing.data.local.entity.GreetingMessage
import com.abhi.bdaywishing.data.local.entity.Signature
import com.abhi.bdaywishing.data.repository.AppRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val repository: AppRepository
) : ViewModel() {

    private val _loginState = MutableStateFlow<LoginState>(LoginState.Idle)
    val loginState: StateFlow<LoginState> = _loginState

    init {
        seedDefaultData()
    }

    private fun seedDefaultData() {
        viewModelScope.launch {
            repository.insertUser(AppUser(username = "admin", password = "zaghrgdj"))
            
            // Seed a default message if none exists
            if (repository.getDefaultMessage() == null) {
                repository.insertMessage(
                    GreetingMessage(
                        title = "Default Birthday Wish",
                        messageBody = "Wishing you a very Happy Birthday! May this special day bring you lots of joy and happiness.",
                        isDefault = true
                    )
                )
            }
            
            // Seed a default signature if none exists
            if (repository.getDefaultSignature() == null) {
                repository.insertSignature(
                    Signature(
                        signatureText = "With love, Raj",
                        isDefault = true
                    )
                )
            }
        }
    }

    fun login(username: String, password: String) {
        viewModelScope.launch {
            _loginState.value = LoginState.Loading
            val user = repository.getUserByUsername(username)
            if (user != null && user.password == password) {
                _loginState.value = LoginState.Success
            } else {
                _loginState.value = LoginState.Error("Invalid credentials")
            }
        }
    }
}

sealed class LoginState {
    object Idle : LoginState()
    object Loading : LoginState()
    object Success : LoginState()
    data class Error(val message: String) : LoginState()
}
