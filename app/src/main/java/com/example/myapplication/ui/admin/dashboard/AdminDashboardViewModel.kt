package com.example.myapplication.ui.admin.dashboard

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.model.DashboardStats
import com.example.myapplication.data.model.RoomInfo
import com.example.myapplication.data.repository.BookingRepository
import kotlinx.coroutines.launch

class AdminDashboardViewModel(private val bookingRepository: BookingRepository) : ViewModel() {

    private val _stats = MutableLiveData<DashboardStats>()
    val stats: LiveData<DashboardStats> = _stats

    private val _activeRevenue = MutableLiveData<Double>()
    val activeRevenue: LiveData<Double> = _activeRevenue

    private val _rooms = MutableLiveData<List<RoomInfo>>()
    val rooms: LiveData<List<RoomInfo>> = _rooms

    fun loadDashboardStats() {
        viewModelScope.launch {
            _stats.value = bookingRepository.getDashboardStats()
        }
    }

    fun loadActiveRevenue() {
        viewModelScope.launch {
            _activeRevenue.value = bookingRepository.getActiveRevenue()
        }
    }

    fun loadRooms() {
        viewModelScope.launch {
            _rooms.value = bookingRepository.getAllRooms()
        }
    }
}
