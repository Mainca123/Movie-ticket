package com.example.myapplication.ui.admin.ticket

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.model.Ticket
import com.example.myapplication.data.repository.BookingRepository
import com.example.myapplication.ui.base.Event
import kotlinx.coroutines.launch

class TicketManagerViewModel(private val bookingRepository: BookingRepository) : ViewModel() {

    private var allTickets: List<Ticket> = emptyList()
    private var currentQuery: String = ""

    private val _tickets = MutableLiveData<List<Ticket>>()
    val tickets: LiveData<List<Ticket>> = _tickets

    private val _operationMessage = MutableLiveData<Event<Pair<Boolean, String>>>()
    val operationMessage: LiveData<Event<Pair<Boolean, String>>> = _operationMessage

    fun loadTickets() {
        viewModelScope.launch {
            allTickets = bookingRepository.getAllTickets()
            applySearch()
        }
    }

    fun setSearchQuery(query: String) {
        currentQuery = query.trim()
        applySearch()
    }

    private fun applySearch() {
        _tickets.value = if (currentQuery.isEmpty()) {
            allTickets
        } else {
            allTickets.filter {
                it.id.contains(currentQuery, ignoreCase = true) ||
                    it.customerName.contains(currentQuery, ignoreCase = true) ||
                    it.movieName.contains(currentQuery, ignoreCase = true)
            }
        }
    }

    fun updateTicketStatus(ticketId: String, newStatus: String) {
        viewModelScope.launch {
            val success = bookingRepository.updateTicketStatus(ticketId, newStatus)
            if (success) {
                loadTickets()
                _operationMessage.value = Event(true to "Đã cập nhật vé!")
            } else {
                _operationMessage.value = Event(false to "Lỗi cập nhật!")
            }
        }
    }

    fun deleteTicket(ticketId: String) {
        viewModelScope.launch {
            val success = bookingRepository.deleteTicket(ticketId)
            if (success) {
                loadTickets()
                _operationMessage.value = Event(true to "Đã xóa vé!")
            } else {
                _operationMessage.value = Event(false to "Lỗi khi xóa vé!")
            }
        }
    }
}
