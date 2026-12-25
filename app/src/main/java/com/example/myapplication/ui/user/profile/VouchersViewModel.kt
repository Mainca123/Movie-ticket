package com.example.myapplication.ui.user.profile

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.repository.BookingRepository
import kotlinx.coroutines.launch

class VouchersViewModel(private val bookingRepository: BookingRepository) : ViewModel() {

    private val _vouchers = MutableLiveData<List<Pair<String, String>>>()
    val vouchers: LiveData<List<Pair<String, String>>> = _vouchers

    fun loadVouchers() {
        viewModelScope.launch {
            _vouchers.value = bookingRepository.getAvailableVouchers()
        }
    }
}
