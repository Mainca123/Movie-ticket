package com.example.myapplication.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "Voucher")
data class VoucherEntity(
    @PrimaryKey
    @ColumnInfo(name = "MaVoucher")
    val maVoucher: String,
    @ColumnInfo(name = "NoiDung")
    val noiDung: String,
    @ColumnInfo(name = "GiaTri")
    val giaTri: Double,
    @ColumnInfo(name = "HSD")
    val hsd: String,
    @ColumnInfo(name = "TrangThai")
    val trangThai: String = "Chưa dùng"
)
