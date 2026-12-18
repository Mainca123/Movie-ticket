package com.example.myapplication.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "Phim")
data class MovieEntity(
    @PrimaryKey
    val maPhim: String,
    val tenPhim: String,
    val theLoai: String?,
    val thoiLuong: Int?,
    val ngayKhoiChieu: String?,
    val hinhAnh: String?,
    val daoDien: String?,
    val dienVien: String?,
    val moTa: String?
)