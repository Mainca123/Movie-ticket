package com.example.myapplication.ui.admin.invoice

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.model.Invoice
import com.example.myapplication.data.repository.BookingRepository
import com.example.myapplication.ui.base.Event
import kotlinx.coroutines.launch

class InvoiceManagerViewModel(private val bookingRepository: BookingRepository) : ViewModel() {

    private var allInvoices: List<Invoice> = emptyList()
    private var currentQuery: String = ""

    private val _invoices = MutableLiveData<List<Invoice>>()
    val invoices: LiveData<List<Invoice>> = _invoices

    private val _operationMessage = MutableLiveData<Event<Pair<Boolean, String>>>()
    val operationMessage: LiveData<Event<Pair<Boolean, String>>> = _operationMessage

    fun loadInvoices() {
        viewModelScope.launch {
            allInvoices = bookingRepository.getAllInvoices()
            applySearch()
        }
    }

    fun setSearchQuery(query: String) {
        currentQuery = query.trim()
        applySearch()
    }

    private fun applySearch() {
        _invoices.value = if (currentQuery.isEmpty()) {
            allInvoices
        } else {
            allInvoices.filter {
                it.id.contains(currentQuery, ignoreCase = true) ||
                    it.customerName.contains(currentQuery, ignoreCase = true)
            }
        }
    }

    fun updateInvoiceStatus(invoiceId: String, newStatus: String) {
        viewModelScope.launch {
            val success = bookingRepository.updateInvoiceStatus(invoiceId, newStatus)
            if (success) {
                loadInvoices()
                _operationMessage.value = Event(true to "Đã cập nhật!")
            } else {
                _operationMessage.value = Event(false to "Lỗi cập nhật!")
            }
        }
    }

    fun deleteInvoice(invoiceId: String) {
        viewModelScope.launch {
            val success = bookingRepository.deleteInvoice(invoiceId)
            if (success) {
                loadInvoices()
                _operationMessage.value = Event(true to "Đã xóa hóa đơn!")
            } else {
                _operationMessage.value = Event(false to "Lỗi khi xóa!")
            }
        }
    }
}
