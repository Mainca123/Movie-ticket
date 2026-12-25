package com.example.myapplication.ui.auth

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.model.Account
import com.example.myapplication.data.repository.AccountRepository
import com.example.myapplication.ui.base.Event
import kotlinx.coroutines.launch

class RegisterViewModel(private val accountRepository: AccountRepository) : ViewModel() {

    private val _registerResult = MutableLiveData<Event<RegisterResult>>()
    val registerResult: LiveData<Event<RegisterResult>> = _registerResult

    fun register(
        username: String,
        email: String,
        phone: String,
        fullName: String,
        password: String,
        confirmPassword: String,
        gender: String
    ) {
        if (username.isEmpty() || email.isEmpty() || phone.isEmpty() ||
            fullName.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()
        ) {
            _registerResult.value = Event(RegisterResult.Error("Vui lòng nhập đầy đủ thông tin!"))
            return
        }

        val emailPattern = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}\$"
        if (!email.matches(emailPattern.toRegex())) {
            _registerResult.value = Event(RegisterResult.Error("Định dạng Email không hợp lệ!"))
            return
        }

        val phonePattern = "^(03|05|07|08|09|01[2|6|8|9])([0-9]{8})\$"
        if (!phone.matches(phonePattern.toRegex())) {
            _registerResult.value = Event(
                RegisterResult.Error("Số điện thoại không hợp lệ (phải 10 số, bắt đầu bằng 03, 05, 07, 08, 09)!")
            )
            return
        }

        if (password.length < 6) {
            _registerResult.value = Event(RegisterResult.Error("Mật khẩu phải từ 6 ký tự trở lên!"))
            return
        }

        if (password != confirmPassword) {
            _registerResult.value = Event(RegisterResult.Error("Mật khẩu nhập lại không khớp!"))
            return
        }

        val newAccount = Account(
            id = "KH" + (100000..999999).random(),
            username = username,
            email = email,
            phone = phone,
            password = password,
            role = "user",
            name = fullName,
            sex = gender,
            trangThai = "Đang hoạt động"
        )

        viewModelScope.launch {
            val isSuccess = accountRepository.registerUser(newAccount)
            if (isSuccess) {
                _registerResult.value = Event(RegisterResult.Success)
            } else {
                _registerResult.value = Event(RegisterResult.Error("Tên đăng nhập đã tồn tại!"))
            }
        }
    }

    sealed class RegisterResult {
        data object Success : RegisterResult()
        data class Error(val message: String) : RegisterResult()
    }
}
