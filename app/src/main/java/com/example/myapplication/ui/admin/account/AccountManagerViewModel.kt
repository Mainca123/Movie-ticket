package com.example.myapplication.ui.admin.account

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.model.Account
import com.example.myapplication.data.repository.AccountRepository
import com.example.myapplication.ui.base.Event
import kotlinx.coroutines.launch

class AccountManagerViewModel(private val accountRepository: AccountRepository) : ViewModel() {

    private var allAccounts: List<Account> = emptyList()
    private var allCustomers: List<Account> = emptyList()
    private var accountQuery: String = ""
    private var customerQuery: String = ""

    private val _accounts = MutableLiveData<List<Account>>()
    val accounts: LiveData<List<Account>> = _accounts

    private val _customers = MutableLiveData<List<Account>>()
    val customers: LiveData<List<Account>> = _customers

    private val _operationMessage = MutableLiveData<Event<Pair<Boolean, String>>>()
    val operationMessage: LiveData<Event<Pair<Boolean, String>>> = _operationMessage

    fun loadAllAccounts() {
        viewModelScope.launch {
            allAccounts = accountRepository.getAllAccounts()
            applyAccountSearch()
        }
    }

    fun setAccountSearchQuery(query: String) {
        accountQuery = query.trim().lowercase()
        applyAccountSearch()
    }

    private fun applyAccountSearch() {
        _accounts.value = if (accountQuery.isEmpty()) {
            allAccounts
        } else {
            allAccounts.filter {
                it.name.lowercase().contains(accountQuery) ||
                    it.username.lowercase().contains(accountQuery) ||
                    it.id.lowercase().contains(accountQuery)
            }
        }
    }

    fun loadAllCustomers() {
        viewModelScope.launch {
            allCustomers = accountRepository.getAllCustomers()
            applyCustomerSearch()
        }
    }

    fun setCustomerSearchQuery(query: String) {
        customerQuery = query.trim()
        applyCustomerSearch()
    }

    private fun applyCustomerSearch() {
        _customers.value = if (customerQuery.isEmpty()) {
            allCustomers
        } else {
            allCustomers.filter {
                it.name.contains(customerQuery, ignoreCase = true) ||
                    it.phone.contains(customerQuery, ignoreCase = true) ||
                    it.id.contains(customerQuery, ignoreCase = true)
            }
        }
    }

    fun addAccount(account: Account) {
        viewModelScope.launch {
            val success = accountRepository.registerUser(account)
            if (success) {
                loadAllAccounts()
                _operationMessage.value = Event(true to "Thêm thành công!")
            } else {
                _operationMessage.value = Event(false to "Username này đã tồn tại!")
            }
        }
    }

    fun updateAccount(account: Account, isCustomerScreen: Boolean = false) {
        viewModelScope.launch {
            val success = accountRepository.updateAccountAdmin(account)
            if (success) {
                if (isCustomerScreen) loadAllCustomers() else loadAllAccounts()
                val msg = if (isCustomerScreen) "Đã cập nhật thông tin khách!" else "Đã cập nhật!"
                _operationMessage.value = Event(true to msg)
            } else {
                _operationMessage.value = Event(false to "Lỗi khi cập nhật!")
            }
        }
    }

    fun deleteAccount(accountId: String, isCustomerScreen: Boolean = false) {
        viewModelScope.launch {
            val result = accountRepository.deleteAccount(accountId)
            if (isCustomerScreen) loadAllCustomers() else loadAllAccounts()
            if (result.first) {
                val msg = if (isCustomerScreen) "Đã xóa khách hàng!" else "Đã xóa thành công!"
                _operationMessage.value = Event(true to msg)
            } else {
                _operationMessage.value = Event(false to result.second)
            }
        }
    }
}
