package com.example.myapplication.data.repository

import com.example.myapplication.data.local.dao.AccountDao
import com.example.myapplication.data.local.entities.AccountEntity
import kotlinx.coroutines.flow.Flow

class AccountRepository(private val accountDao: AccountDao) {

    fun getAllAccounts(): Flow<List<AccountEntity>> = accountDao.getAllAccounts()
    suspend fun checkLogin(username: String, pass: String): AccountEntity? {
        return accountDao.checkLogin(username, pass)
    }

    suspend fun registerUser(account: AccountEntity): Boolean {
        return accountDao.insertAccount(account) != -1L
    }

    suspend fun updateAccount(account: AccountEntity): Boolean {
        return accountDao.updateAccount(account) > 0
    }

    suspend fun deleteAccount(account: AccountEntity): Boolean {
        return accountDao.deleteAccount(account) > 0
    }

    suspend fun getAccountById(id: String): AccountEntity? {
        return accountDao.getAccountById(id)
    }
}