package com.example.myapplication.ui.login

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.local.entities.AccountEntity
import com.example.myapplication.data.repository.AccountRepository
import kotlinx.coroutines.launch

class LoginViewModel(private val repository: AccountRepository) : ViewModel() {

    private val _loginResult = MutableLiveData<LoginResult>()
    val loginResult: LiveData<LoginResult> = _loginResult

    fun login(username: String, pass: String) {
        viewModelScope.launch {
            val account = repository.checkLogin(username, pass)
            if (account != null) {
                if (account.trangThai == "Khóa" || account.trangThai == "Không hoạt động") {
                    _loginResult.value = LoginResult.Error("Tài khoản của bạn đã bị khóa!")
                } else {
                    _loginResult.value = LoginResult.Success(account)
                }
            } else {
                _loginResult.value = LoginResult.Error("Sai tên đăng nhập hoặc mật khẩu!")
            }
        }
    }

    sealed class LoginResult {
        data class Success(val account: AccountEntity) : LoginResult()
        data class Error(val message: String) : LoginResult()
    }
}