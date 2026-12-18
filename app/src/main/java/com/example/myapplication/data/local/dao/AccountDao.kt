package com.example.myapplication.data.local.dao

import androidx.room.*
import com.example.myapplication.data.local.entities.AccountEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AccountDao {
    @Query("SELECT * FROM TaiKhoan WHERE Username = :username AND Password = :password LIMIT 1")
    suspend fun checkLogin(username: String, password: String): AccountEntity?

    @Query("SELECT * FROM TaiKhoan")
    fun getAllAccounts(): Flow<List<AccountEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAccount(account: AccountEntity): Long

    @Update
    suspend fun updateAccount(account: AccountEntity): Int

    @Delete
    suspend fun deleteAccount(account: AccountEntity): Int

    @Query("SELECT * FROM TaiKhoan WHERE id = :id")
    suspend fun getAccountById(id: String): AccountEntity?
}