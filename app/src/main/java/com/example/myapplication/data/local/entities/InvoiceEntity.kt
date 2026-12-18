package com.example.myapplication.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ForeignKey

@Entity(
    tableName = "HoaDon",
    foreignKeys = [
        ForeignKey(entity = AccountEntity::class, parentColumns = ["id"], childColumns = ["idTaiKhoan"])
    ]
)
data class InvoiceEntity(
    @PrimaryKey
    val maHD: String,
    val idTaiKhoan: String,
    val ngayLap: String?,
    val tongTien: Double?,
    val ghiChu: String?,
    val trangThai: String? = "Đã thanh toán"
)