package com.example.myapplication.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "TaiKhoan")
data class AccountEntity(
    @PrimaryKey
    val id: String,
    val username: String,
    val email: String?,
    val phone: String?,
    val password: String,
    val role: String = "user",
    val name: String?,
    val sex: String?,
    val dob: String?,
    val trangThai: String = "Đang hoạt động",
    val diemThuong: Int = 0,
    val createdAt: String? = null
)