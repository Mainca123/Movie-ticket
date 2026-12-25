package com.example.myapplication.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.myapplication.data.local.entity.AccountEntity

@Dao
interface AccountDao {

    @Query("SELECT * FROM TaiKhoan WHERE (Username = :username OR Email = :username) AND Password = :password LIMIT 1")
    suspend fun checkLogin(username: String, password: String): AccountEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAccount(account: AccountEntity): Long

    @Query("SELECT * FROM TaiKhoan WHERE Id = :id LIMIT 1")
    suspend fun getAccountById(id: String): AccountEntity?

    @Query("SELECT * FROM TaiKhoan WHERE Email = :email LIMIT 1")
    suspend fun getAccountByEmail(email: String): AccountEntity?

    @Query("UPDATE TaiKhoan SET Name = :name, Email = :email, Phone = :phone, Sex = :sex, Dob = :dob WHERE Id = :id")
    suspend fun updateProfile(
        id: String,
        name: String,
        email: String,
        phone: String,
        sex: String,
        dob: String
    ): Int

    @Query("UPDATE TaiKhoan SET Password = :newPassword WHERE Id = :id")
    suspend fun changePassword(id: String, newPassword: String): Int

    @Query("UPDATE TaiKhoan SET Password = :newPassword WHERE Email = :email")
    suspend fun updatePasswordByEmail(email: String, newPassword: String): Int

    @Query("SELECT * FROM TaiKhoan")
    suspend fun getAllAccounts(): List<AccountEntity>

    @Query("SELECT * FROM TaiKhoan WHERE Role = 'user'")
    suspend fun getAllCustomers(): List<AccountEntity>

    @Query(
        """
        UPDATE TaiKhoan
        SET Name = :name, Email = :email, Phone = :phone, Password = :password,
            Role = :role, TrangThai = :trangThai, DiemThuong = :diemThuong
        WHERE Id = :id
        """
    )
    suspend fun updateAccountAdmin(
        id: String,
        name: String,
        email: String,
        phone: String,
        password: String,
        role: String,
        trangThai: String,
        diemThuong: Int
    ): Int

    @Query("DELETE FROM TaiKhoan WHERE Id = :id")
    suspend fun deleteAccountById(id: String): Int

    @Query("UPDATE TaiKhoan SET DiemThuong = DiemThuong + :points WHERE Id = :id")
    suspend fun addLoyaltyPoints(id: String, points: Int): Int

    @Query("SELECT COUNT(*) FROM TaiKhoan WHERE Role = 'user'")
    suspend fun countCustomers(): Int
}
