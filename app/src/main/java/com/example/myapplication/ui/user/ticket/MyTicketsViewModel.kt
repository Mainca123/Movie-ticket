package com.example.myapplication.ui.user.ticket

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.model.Ticket
import com.example.myapplication.data.repository.BookingRepository
import kotlinx.coroutines.launch

class MyTicketsViewModel(private val bookingRepository: BookingRepository) : ViewModel() {

    private val _tickets = MutableLiveData<List<Ticket>>()
    val tickets: LiveData<List<Ticket>> = _tickets

    fun loadUserTickets(userId: String) {
        viewModelScope.launch {
            _tickets.value = bookingRepository.getTicketsByUserId(userId)
        }
    }
}
