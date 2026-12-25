package com.example.myapplication.data.repository

import com.example.myapplication.data.local.dao.AccountDao
import com.example.myapplication.data.local.dao.BookingDao
import com.example.myapplication.data.local.entity.AccountEntity
import com.example.myapplication.data.model.Account
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AccountRepository(
    private val accountDao: AccountDao,
    private val bookingDao: BookingDao
) {

    private fun nowTimestamp(): String =
        SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())

    suspend fun checkLogin(username: String, password: String): Account? = withContext(Dispatchers.IO) {
        accountDao.checkLogin(username, password)?.toModel()
    }

    suspend fun registerUser(account: Account): Boolean = withContext(Dispatchers.IO) {
        accountDao.insertAccount(AccountEntity.fromModel(account, nowTimestamp())) != -1L
    }

    suspend fun getAccountById(id: String): Account? = withContext(Dispatchers.IO) {
        accountDao.getAccountById(id)?.toModel()
    }

    suspend fun getAccountByEmail(email: String): Account? = withContext(Dispatchers.IO) {
        accountDao.getAccountByEmail(email)?.toModel()
    }

    suspend fun updatePasswordByEmail(email: String, newPassword: String): Boolean = withContext(Dispatchers.IO) {
        accountDao.updatePasswordByEmail(email, newPassword) > 0
    }

    suspend fun updateProfile(
        id: String,
        name: String,
        email: String,
        phone: String,
        sex: String,
        dob: String
    ): Boolean = withContext(Dispatchers.IO) {
        accountDao.updateProfile(id, name, email, phone, sex, dob) > 0
    }

    suspend fun changePassword(id: String, newPassword: String): Boolean = withContext(Dispatchers.IO) {
        accountDao.changePassword(id, newPassword) > 0
    }

    suspend fun getAllAccounts(): List<Account> = withContext(Dispatchers.IO) {
        accountDao.getAllAccounts().map { it.toModel() }
    }

    suspend fun getAllCustomers(): List<Account> = withContext(Dispatchers.IO) {
        accountDao.getAllCustomers().map { it.toModel() }
    }

    suspend fun updateAccountAdmin(account: Account): Boolean = withContext(Dispatchers.IO) {
        accountDao.updateAccountAdmin(
            id = account.id,
            name = account.name,
            email = account.email,
            phone = account.phone,
            password = account.password,
            role = account.role,
            trangThai = account.trangThai,
            diemThuong = account.diemThuong
        ) > 0
    }

    suspend fun deleteAccount(id: String): Pair<Boolean, String> = withContext(Dispatchers.IO) {
        if (bookingDao.countTicketsByAccountId(id) > 0 || bookingDao.countInvoicesByAccountId(id) > 0) {
            return@withContext false to "Không thể xóa vì tài khoản đã có lịch sử đặt vé"
        }
        (accountDao.deleteAccountById(id) > 0) to "Xóa thành công"
    }
}
