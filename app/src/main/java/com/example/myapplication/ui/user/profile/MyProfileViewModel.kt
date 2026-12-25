package com.example.myapplication.ui.user.profile

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.model.Account
import com.example.myapplication.data.repository.AccountRepository
import com.example.myapplication.ui.base.Event
import kotlinx.coroutines.launch

class MyProfileViewModel(private val accountRepository: AccountRepository) : ViewModel() {

    private val _account = MutableLiveData<Account?>()
    val account: LiveData<Account?> = _account

    private val _actionResult = MutableLiveData<Event<Pair<Boolean, String>>>()
    val actionResult: LiveData<Event<Pair<Boolean, String>>> = _actionResult

    fun loadProfile(userId: String) {
        viewModelScope.launch {
            _account.value = accountRepository.getAccountById(userId)
        }
    }

    fun updateProfile(
        userId: String,
        name: String,
        email: String,
        phone: String,
        sex: String,
        dob: String
    ) {
        viewModelScope.launch {
            val success = accountRepository.updateProfile(userId, name, email, phone, sex, dob)
            if (success) {
                loadProfile(userId)
                _actionResult.value = Event(true to "Đã cập nhật")
            } else {
                _actionResult.value = Event(false to "Cập nhật thất bại")
            }
        }
    }

    fun changePassword(userId: String, newPassword: String) {
        viewModelScope.launch {
            val success = accountRepository.changePassword(userId, newPassword)
            if (success) {
                loadProfile(userId)
                _actionResult.value = Event(true to "Đổi mật khẩu thành công")
            } else {
                _actionResult.value = Event(false to "Có lỗi xảy ra, vui lòng thử lại")
            }
        }
    }
}
