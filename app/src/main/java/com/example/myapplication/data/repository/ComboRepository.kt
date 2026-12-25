package com.example.myapplication.data.repository

import com.example.myapplication.data.local.dao.ComboDao
import com.example.myapplication.data.local.entity.ComboEntity
import com.example.myapplication.data.model.ComboItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ComboRepository(private val comboDao: ComboDao) {

    suspend fun getAllCombos(): List<ComboItem> = withContext(Dispatchers.IO) {
        comboDao.getAllCombos().map { it.toModel() }
    }

    suspend fun addCombo(combo: ComboItem): Boolean = withContext(Dispatchers.IO) {
        comboDao.insertCombo(ComboEntity.fromModel(combo)) != -1L
    }

    suspend fun updateCombo(combo: ComboItem): Boolean = withContext(Dispatchers.IO) {
        comboDao.updateCombo(ComboEntity.fromModel(combo)) > 0
    }

    suspend fun deleteCombo(id: String): Boolean = withContext(Dispatchers.IO) {
        comboDao.deleteComboById(id) > 0
    }
}
