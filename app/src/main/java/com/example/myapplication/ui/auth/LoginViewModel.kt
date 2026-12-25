package com.example.myapplication.ui.auth

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.model.Account
import com.example.myapplication.data.repository.AccountRepository
import com.example.myapplication.ui.base.Event
import kotlinx.coroutines.launch

class LoginViewModel(private val accountRepository: AccountRepository) : ViewModel() {

    private val _loginResult = MutableLiveData<Event<LoginResult>>()
    val loginResult: LiveData<Event<LoginResult>> = _loginResult

    private val _emailVerifyResult = MutableLiveData<Event<EmailVerifyResult>>()
    val emailVerifyResult: LiveData<Event<EmailVerifyResult>> = _emailVerifyResult

    private val _passwordResetResult = MutableLiveData<Event<PasswordResetResult>>()
    val passwordResetResult: LiveData<Event<PasswordResetResult>> = _passwordResetResult

    fun login(username: String, password: String) {
        if (username.isBlank() || password.isBlank()) {
            _loginResult.value = Event(LoginResult.Error("Vui lòng nhập đầy đủ tài khoản và mật khẩu!"))
            return
        }

        viewModelScope.launch {
            val account = accountRepository.checkLogin(username, password)
            if (account != null) {
                if (account.trangThai == "Khóa" || account.trangThai == "Không hoạt động") {
                    _loginResult.value = Event(LoginResult.Error("Tài khoản của bạn đã bị khóa!"))
                } else {
                    _loginResult.value = Event(LoginResult.Success(account))
                }
            } else {
                _loginResult.value = Event(LoginResult.Error("Sai tên đăng nhập hoặc mật khẩu!"))
            }
        }
    }

    fun verifyEmailForReset(email: String) {
        viewModelScope.launch {
            val account = accountRepository.getAccountByEmail(email)
            if (account != null) {
                _emailVerifyResult.value = Event(EmailVerifyResult.Found(email))
            } else {
                _emailVerifyResult.value = Event(EmailVerifyResult.NotFound("Email này không tồn tại trong hệ thống!"))
            }
        }
    }

    fun resetPassword(email: String, newPassword: String) {
        viewModelScope.launch {
            val updated = accountRepository.updatePasswordByEmail(email, newPassword)
            if (updated) {
                _passwordResetResult.value = Event(PasswordResetResult.Success("Đổi mật khẩu thành công! Hãy đăng nhập lại."))
            } else {
                _passwordResetResult.value = Event(PasswordResetResult.Error("Có lỗi xảy ra, vui lòng thử lại."))
            }
        }
    }

    sealed class LoginResult {
        data class Success(val account: Account) : LoginResult()
        data class Error(val message: String) : LoginResult()
    }

    sealed class EmailVerifyResult {
        data class Found(val email: String) : EmailVerifyResult()
        data class NotFound(val message: String) : EmailVerifyResult()
    }

    sealed class PasswordResetResult {
        data class Success(val message: String) : PasswordResetResult()
        data class Error(val message: String) : PasswordResetResult()
    }
}
