package com.example.myapplication.ui.admin.combo

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.model.ComboItem
import com.example.myapplication.data.repository.ComboRepository
import com.example.myapplication.ui.base.Event
import kotlinx.coroutines.launch

class ComboManagerViewModel(private val comboRepository: ComboRepository) : ViewModel() {

    private var allCombos: List<ComboItem> = emptyList()
    private var currentQuery: String = ""

    private val _combos = MutableLiveData<List<ComboItem>>()
    val combos: LiveData<List<ComboItem>> = _combos

    private val _operationMessage = MutableLiveData<Event<Pair<Boolean, String>>>()
    val operationMessage: LiveData<Event<Pair<Boolean, String>>> = _operationMessage

    fun loadCombos() {
        viewModelScope.launch {
            allCombos = comboRepository.getAllCombos()
            applySearch()
        }
    }

    fun setSearchQuery(query: String) {
        currentQuery = query.trim().lowercase()
        applySearch()
    }

    private fun applySearch() {
        _combos.value = if (currentQuery.isEmpty()) {
            allCombos
        } else {
            allCombos.filter {
                it.name.lowercase().contains(currentQuery) || it.id.lowercase().contains(currentQuery)
            }
        }
    }

    fun addCombo(combo: ComboItem) {
        viewModelScope.launch {
            val success = comboRepository.addCombo(combo)
            if (success) {
                loadCombos()
                _operationMessage.value = Event(true to "Thêm bỏng nước thành công!")
            } else {
                _operationMessage.value = Event(false to "Mã combo đã tồn tại!")
            }
        }
    }

    fun updateCombo(combo: ComboItem) {
        viewModelScope.launch {
            val success = comboRepository.updateCombo(combo)
            if (success) {
                loadCombos()
                _operationMessage.value = Event(true to "Đã cập nhật bỏng nước!")
            } else {
                _operationMessage.value = Event(false to "Cập nhật thất bại!")
            }
        }
    }

    fun deleteCombo(id: String) {
        viewModelScope.launch {
            val success = comboRepository.deleteCombo(id)
            loadCombos()
            if (success) {
                _operationMessage.value = Event(true to "Đã xóa combo!")
            } else {
                _operationMessage.value = Event(false to "Xóa thất bại!")
            }
        }
    }
}
