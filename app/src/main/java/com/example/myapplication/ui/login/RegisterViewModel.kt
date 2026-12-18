package com.example.myapplication.ui.login

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.local.entities.AccountEntity
import com.example.myapplication.data.repository.AccountRepository
import kotlinx.coroutines.launch

class RegisterViewModel(private val repository: AccountRepository) : ViewModel() {

    private val _registerResult = MutableLiveData<RegisterResult>()
    val registerResult: LiveData<RegisterResult> = _registerResult

    fun register(account: AccountEntity) {
        viewModelScope.launch {
            val success = repository.registerUser(account)
            if (success) {
                _registerResult.value = RegisterResult.Success
            } else {
                _registerResult.value = RegisterResult.Error("Tên đăng nhập đã tồn tại!")
            }
        }
    }

    sealed class RegisterResult {
        object Success : RegisterResult()
        data class Error(val message: String) : RegisterResult()
    }
}